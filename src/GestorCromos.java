import java.io.Serializable;
import java.util.ArrayList;
import java.util.List;
import java.time.LocalDate;

public class GestorCromos implements Serializable {
    private static final long serialVersionUID = 1L;

    // Lista com todos os cromos da coleção
    private List<cromo> listaCromos;

    // Lista com os empréstimos ativos
    private List<Emprestimo> listaEmprestimos;
    
    // Inicializa as listas vazias
    public GestorCromos() {
        this.listaCromos = new ArrayList<>();
        this.listaEmprestimos = new ArrayList<>();
    }

    // Adiciona um cromo, desde que não seja nulo nem tenha número repetido
    public boolean adicionarCromo(cromo c) {
        if (c == null) {
            return false;
        }

        // Verifica se já existe um cromo com o mesmo número
        for (cromo existente : listaCromos) {
            if (existente.getNumero() == c.getNumero()) {
                return false;
            }
        }

        listaCromos.add(c);
        return true;
    }

    // Devolve uma cópia da lista, para que não seja alterada diretamente
    public List<cromo> getListaCromos() {
        return new ArrayList<>(listaCromos);
    }

    // Procura cromos cuja categoria corresponde à indicada
    public List<cromo> pesquisarPorCategoria(String categoria) {
        List<cromo> resultado = new ArrayList<>();

        for (cromo c : listaCromos) {
            if (c.getCategoria().equalsIgnoreCase(categoria)) {
                resultado.add(c);
            }
        }

        return resultado;
    }

    // Procura cromos cuja localização corresponde à indicada
    public List<cromo> pesquisarPorLocalizacao(String localizacao) {
        List<cromo> resultado = new ArrayList<>();

        for (cromo c : listaCromos) {
            if (c.getLocalizacao().equalsIgnoreCase(localizacao)) {
                resultado.add(c);
            }
        }

        return resultado;
    }

    // Empresta um cromo se existir e não estiver emprestado ou desaparecido
    public boolean emprestarCromo(
            int numeroCromo,
            String nomeAmigo,
            LocalDate dataDevolucaoPrevista) {

        // Procura o cromo pelo número
        cromo c = procurarPorNumero(numeroCromo);

        // Não permite emprestar cromos inexistentes, já emprestados ou desaparecidos
        if (c == null || c.isEmprestado() || c.isDesaparecido()) {
            return false;
        }

        // Cria e guarda o empréstimo; o construtor define a data de hoje
        Emprestimo emprestimo =
                new Emprestimo(c, nomeAmigo, dataDevolucaoPrevista);

        listaEmprestimos.add(emprestimo);

        // Atualiza o estado do cromo
        c.setEmprestado(true);
        return true;
    }

    // Regista a devolução de um cromo emprestado
    public boolean registarDevolucao(int numeroCromo) {
        cromo c = procurarPorNumero(numeroCromo);

        // Só é possível registar a devolução de um cromo existente e emprestado
        if (c == null || !c.isEmprestado()) {
            return false;
        }

        // Atualiza o estado do cromo
        c.setEmprestado(false);

        // Remove da lista o empréstimo associado ao cromo devolvido
        listaEmprestimos.removeIf(
                emprestimo ->
                        emprestimo.getCromo().getNumero() == numeroCromo
        );

        return true;
    }

    // Marca um cromo existente como desaparecido
    public boolean marcarComoDesaparecido(int numeroCromo) {
        cromo c = procurarPorNumero(numeroCromo);

        if (c == null) {
            return false;
        }

        c.setDesaparecido(true);
        return true;
    }

    // Devolve uma cópia da lista de empréstimos
    public List<Emprestimo> getListaEmprestimos() {
        return new ArrayList<>(listaEmprestimos);
    }

    // Método auxiliar: procura um cromo pelo número
    private cromo procurarPorNumero(int numero) {
        for (cromo c : listaCromos) {
            if (c.getNumero() == numero) {
                return c;
            }
        }

        // Devolve null quando não encontra o cromo
        return null;
    }

    //Remover um cromo de uma lista recebendo o numero do cromo
    //devolve true se o cromo existe e ja foi removido da lista
    // devolve false se o cromo não esta na lista, ou esta emprestado ou desaparecido
    public boolean removerCromo(int numero) {
        cromo c = procurarPorNumero(numero);
        if (c == null || c.isEmprestado() || c.isDesaparecido()) { //o cromo não existe
            return false;
        }
        listaCromos.remove(c);
        return true;
    }

    @Override
    public String toString() {
        return "GestorCromos{" +
                "listaCromos=" + listaCromos +
                ", listaEmprestimos=" + listaEmprestimos +
                '}';
    }
}