import java.io.Serializable;
import java.util.ArrayList;
import java.util.List;

/** Mantém e gere a lista de amigos disponíveis para empréstimos. */
public class GestorDeAmigos implements Serializable {
    private static final long serialVersionUID = 1L;

    private final List<Amigo> listaAmigos = new ArrayList<>();

    public boolean adicionarAmigo(Amigo amigo) {
        if (amigo == null || procurarPorNome(amigo.getNome()) != null) {
            return false;
        }
        listaAmigos.add(amigo);
        return true;
    }

    public boolean removerAmigo(String nome) {
        Amigo amigo = procurarPorNome(nome);
        return amigo != null && listaAmigos.remove(amigo);
    }

    public Amigo procurarPorNome(String nome) {
        if (nome == null) {
            return null;
        }
        for (Amigo amigo : listaAmigos) {
            if (amigo.getNome().equalsIgnoreCase(nome.trim())) {
                return amigo;
            }
        }
        return null;
    }

    /** Devolve uma cópia da lista para proteger a lista interna. */
    public List<Amigo> getListaAmigos() {
        return new ArrayList<>(listaAmigos);
    }
}
