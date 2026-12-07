import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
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
 */
public class Persistencia {

    private static final Path FICHEIRO = Paths.get("cromos.txt");
    private static final String SEP = "\t";

    // Guarda todos os cromos e empréstimos ativos do gestor
    public static boolean guardar(GestorCromos gestor) {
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

        try {
            Files.write(FICHEIRO, linhas, StandardCharsets.UTF_8);
            return true;
        } catch (IOException ex) {
            System.err.println("Erro ao guardar dados: " + ex.getMessage());
            return false;
        }
    }

    // Carrega o gestor do ficheiro e garante que é guardado automaticamente ao fechar
    // a aplicação. Basta o controlador fazer: gestor = Persistencia.carregar();
    public static GestorCromos carregar() {
        GestorCromos gestor = carregarFicheiro();
        registarGuardarAoFechar(gestor);
        return gestor;
    }

    private static boolean hookRegistado = false;

    private static void registarGuardarAoFechar(GestorCromos gestor) {
        if (hookRegistado) return;
        hookRegistado = true;
        Runtime.getRuntime().addShutdownHook(new Thread(() -> guardar(gestor)));
    }

    // Lê o ficheiro, se não existir ou der erro, devolve um gestor vazio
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

            // 2.º passo: empréstimos (têm de ser feitos antes de marcar desaparecidos,
            // porque o gestor não empresta cromos desaparecidos)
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
            return new GestorCromos();
        }

        return gestor;
    }

    // Evita que TABs ou quebras de linha estraguem o formato do ficheiro
    private static String limpar(String texto) {
        return texto == null ? "" : texto.replaceAll("[\\t\\r\\n]+", " ");
    }
}
