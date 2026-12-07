import java.io.Serializable;

/** Representa um amigo que pode receber cromos emprestados. */
public class Amigo implements Serializable {
    private static final long serialVersionUID = 1L;

    private String nome;
    private String contacto;

    public Amigo(String nome, String contacto) {
        setNome(nome);
        setContacto(contacto);
    }

    public String getNome() {
        return nome;
    }

    public void setNome(String nome) {
        if (nome == null || nome.isBlank()) {
            throw new IllegalArgumentException("O nome do amigo é obrigatório.");
        }
        this.nome = nome.trim();
    }

    public String getContacto() {
        return contacto;
    }

    public void setContacto(String contacto) {
        if (contacto == null || contacto.isBlank()) {
            throw new IllegalArgumentException("O contacto do amigo é obrigatório.");
        }
        this.contacto = contacto.trim();
    }

    @Override
    public String toString() {
        return nome;
    }
}
