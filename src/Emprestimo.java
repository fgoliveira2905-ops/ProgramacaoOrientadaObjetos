import java.time.LocalDate;

public class Emprestimo {
    private cromo cromo;
    private String nomeAmigo;
    private LocalDate dataEmprestimo;
    private LocalDate dataDevolucaoPrevista;
    // Construtores
    public Emprestimo(cromo cromo, String nomeAmigo, LocalDate dataEmprestimo, LocalDate dataDevolucaoPrevista) {
        setCromo(cromo);
        setNomeAmigo(nomeAmigo);
        setDataEmprestimo(dataEmprestimo);
        setDataDevolucaoPrevista(dataDevolucaoPrevista);

    }
    // Construtores secundário
    public Emprestimo(cromo cromo, String nomeAmigo, LocalDate dataDevolucaoPrevista) {
        this(cromo, nomeAmigo, LocalDate.now(), dataDevolucaoPrevista);
    }
    //Getters e Setters
    public cromo getCromo() {
        return cromo;
    }
    public void setCromo(cromo cromo) {
        if (cromo == null) {
            throw new IllegalArgumentException("O cromo não pode ser nulo.");
        }
        this.cromo = cromo;
    }
    public String getNomeAmigo() {
        return nomeAmigo;
    }
    public void setNomeAmigo(String nomeAmigo) {
        if (nomeAmigo == null || nomeAmigo.isBlank()) {
            throw new IllegalArgumentException("O nome do amigo é obrigatório.");
        }
        this.nomeAmigo = nomeAmigo.trim();
    }
    public LocalDate getDataEmprestimo() {
        return dataEmprestimo;
    }
    public void setDataEmprestimo(LocalDate dataEmprestimo) {
        if (dataEmprestimo == null) {
            throw new IllegalArgumentException("A data de empréstimo é obrigatória.");
        }
        if (this.dataDevolucaoPrevista != null && this.dataDevolucaoPrevista.isBefore(dataEmprestimo)) {
            throw new IllegalArgumentException("A data de devolução prevista não pode ser anterior à data de empréstimo.");
        }
        this.dataEmprestimo = dataEmprestimo;
    }

    public LocalDate getDataDevolucaoPrevista() {
        return dataDevolucaoPrevista;
    }
    public void setDataDevolucaoPrevista(LocalDate dataDevolucaoPrevista) {
        if (dataDevolucaoPrevista == null) {
            throw new IllegalArgumentException("A data de devolução prevista é obrigatória.");
        }
        if (dataEmprestimo != null && dataDevolucaoPrevista.isBefore(dataEmprestimo)) {
            throw new IllegalArgumentException("A data de devolução prevista não pode ser anterior à data de empréstimo.");
        }
        this.dataDevolucaoPrevista = dataDevolucaoPrevista;
    }
    //toString
    public String toString() {
        return "Emprestimo{" +
                "cromo=" + cromo +
                ", nomeAmigo='" + nomeAmigo + '\'' +
                ", dataEmprestimo=" + dataEmprestimo +
                ", dataDevolucaoPrevista=" + dataDevolucaoPrevista +
                '}';
    }

}