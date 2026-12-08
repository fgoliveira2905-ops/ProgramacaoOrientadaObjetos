import java.io.IOException;
import java.nio.ByteBuffer;
import java.nio.channels.FileChannel;
import java.nio.charset.StandardCharsets;
import java.nio.file.AtomicMoveNotSupportedException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.nio.file.StandardCopyOption;
import java.nio.file.StandardOpenOption;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Set;

/**
 * Guarda e carrega o GestorCromos num ficheiro de texto (cromos.txt).
 * Usa apenas os métodos públicos das outras classes.
 *
 * Formato (campos separados por TAB, uma linha por registo):
 *   C  numero  nome  categoria  localizacao  dataAquisicao  estado  desaparecido
 *   E  numeroCromo  nomeAmigo  dataDevolucaoPrevista
 *
 * Autosave: depois de carregar(), uma thread vigia o gestor e grava o ficheiro
 * sempre que detetar uma alteração (adicionar, emprestar, devolver, desaparecido).
 */
public class Persistencia {

    private static final Path FICHEIRO = Paths.get("cromos.txt");
    private static final String SEP = "\t";
    private static final long INTERVALO_MS = 500;

    // Último conteúdo gravado no ficheiro (para detetar alterações)
    private static List<String> ultimoGuardado = new ArrayList<>();
    private static boolean vigilanciaAtiva = false;

    // Carrega o gestor, ativa o autosave e o guardar ao fechar.
    // Basta o controlador fazer: gestor = Persistencia.carregar();
    public static synchronized GestorCromos carregar() {
        GestorCromos gestor = carregarFicheiro();
        ultimoGuardado = gerarLinhas(gestor);
        iniciarVigilancia(gestor);
        return gestor;
    }

    // Guarda o gestor no ficheiro (só escreve se houver alterações)
    public static synchronized boolean guardar(GestorCromos gestor) {
        List<String> linhas = gerarLinhas(gestor);
        if (linhas.equals(ultimoGuardado) && Files.exists(FICHEIRO)) {
            return true;
        }
        try {
            escreverSeguro(linhas);
            ultimoGuardado = linhas;
            return true;
        } catch (IOException ex) {
            System.err.println("Erro ao guardar dados: " + ex.getMessage());
            return false;
        }
    }

    // Escrita à prova de falhas (bateria, crash): escreve para um ficheiro temporário,
    // força a gravação no disco e só depois substitui o ficheiro verdadeiro de uma só vez.
    // Assim o cromos.txt nunca fica a meio: ou é o antigo completo ou o novo completo.
    private static void escreverSeguro(List<String> linhas) throws IOException {
        Path temporario = Paths.get(FICHEIRO.toString() + ".tmp");
        String texto = linhas.isEmpty() ? "" : String.join("\n", linhas) + "\n";
        byte[] dados = texto.getBytes(StandardCharsets.UTF_8);

        try (FileChannel canal = FileChannel.open(temporario,
                StandardOpenOption.CREATE, StandardOpenOption.WRITE,
                StandardOpenOption.TRUNCATE_EXISTING)) {
            canal.write(ByteBuffer.wrap(dados));
            canal.force(true); // obriga o sistema a escrever mesmo no disco
        }

        try {
            Files.move(temporario, FICHEIRO,
                    StandardCopyOption.REPLACE_EXISTING, StandardCopyOption.ATOMIC_MOVE);
        } catch (AtomicMoveNotSupportedException e) {
            Files.move(temporario, FICHEIRO, StandardCopyOption.REPLACE_EXISTING);
        }
    }

    // Thread em segundo plano que guarda sempre que algo muda
    private static void iniciarVigilancia(GestorCromos gestor) {
        if (vigilanciaAtiva) return;
        vigilanciaAtiva = true;

        Thread vigia = new Thread(() -> {
            while (true) {
                try {
                    Thread.sleep(INTERVALO_MS);
                    guardar(gestor);
                } catch (InterruptedException e) {
                    return;
                } catch (RuntimeException e) {
                    // alteração a meio da leitura: tenta outra vez no próximo ciclo
                }
            }
        });
        vigia.setDaemon(true); // não impede a aplicação de fechar
        vigia.start();

        // Última gravação ao fechar
        Runtime.getRuntime().addShutdownHook(new Thread(() -> {
            try {
                guardar(gestor);
            } catch (RuntimeException ignorado) {
            }
        }));
    }

    // Converte o estado do gestor em linhas de texto
    private static List<String> gerarLinhas(GestorCromos gestor) {
        List<String> linhas = new ArrayList<>();

        for (cromo c : gestor.getListaCromos()) {
            linhas.add(String.join(SEP,
                    "C",
                    String.valueOf(c.getNumero()),
                    limpar(c.getNome()),
                    limpar(c.getCategoria()),
                    limpar(c.getLocalizacao()),
                    String.valueOf(c.getDataAquisicao()),
                    limpar(c.getEstadoConservacao()),
                    String.valueOf(c.isDesaparecido())));
        }

        for (Emprestimo e : gestor.getListaEmprestimos()) {
            linhas.add(String.join(SEP,
                    "E",
                    String.valueOf(e.getCromo().getNumero()),
                    limpar(e.getNomeAmigo()),
                    String.valueOf(e.getDataDevolucaoPrevista())));
        }

        return linhas;
    }

    // Lê o ficheiro; se não existir ou der erro, devolve um gestor vazio
    private static GestorCromos carregarFicheiro() {
        GestorCromos gestor = new GestorCromos();

        if (!Files.exists(FICHEIRO)) {
            return gestor;
        }

        try {
            List<String> linhas = Files.readAllLines(FICHEIRO, StandardCharsets.UTF_8);
            Set<Integer> desaparecidos = new HashSet<>();
            List<String[]> emprestimos = new ArrayList<>();

            // 1.º passo: cromos
            for (String linha : linhas) {
                if (linha.isBlank()) continue;
                String[] p = linha.split(SEP, -1);

                if (p[0].equals("C")) {
                    int numero = Integer.parseInt(p[1]);
                    cromo c = new cromo(numero, p[2], p[3], p[4],
                            LocalDate.parse(p[5]), p[6]);
                    gestor.adicionarCromo(c);
                    if (Boolean.parseBoolean(p[7])) {
                        desaparecidos.add(numero);
                    }
                } else if (p[0].equals("E")) {
                    emprestimos.add(p);
                }
            }

            // 2.º passo: empréstimos (antes dos desaparecidos, porque o gestor
            // não empresta cromos desaparecidos)
            for (String[] p : emprestimos) {
                LocalDate devolucao = LocalDate.parse(p[3]);
                // O Emprestimo não aceita devolução anterior a hoje
                if (devolucao.isBefore(LocalDate.now())) {
                    devolucao = LocalDate.now();
                }
                gestor.emprestarCromo(Integer.parseInt(p[1]), p[2], devolucao);
            }

            // 3.º passo: desaparecidos
            for (int numero : desaparecidos) {
                gestor.marcarComoDesaparecido(numero);
            }

        } catch (IOException | RuntimeException ex) {
            System.err.println("Erro ao carregar dados: " + ex.getMessage());
            // Põe o ficheiro problemático de lado para o autosave não o apagar
            try {
                Files.move(FICHEIRO, Paths.get(FICHEIRO.toString() + ".corrupto"),
                        StandardCopyOption.REPLACE_EXISTING);
            } catch (IOException ignorado) {
            }
            return new GestorCromos();
        }

        return gestor;
    }

    // Evita que TABs ou quebras de linha estraguem o formato do ficheiro
    private static String limpar(String texto) {
        return texto == null ? "" : texto.replaceAll("[\\t\\r\\n]+", " ");
    }
}
