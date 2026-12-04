import java.time.LocalDate;
import javafx.beans.property.SimpleObjectProperty;
import javafx.beans.property.SimpleStringProperty;
import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.fxml.FXML;
import javafx.scene.control.*;

public class PrincipalController {

    // Ligação aos elementos desenhados no Scene Builder (têm o mesmo fx:id)
    @FXML private TableView<cromo> tabelaCromos;
    @FXML private TableColumn<cromo, Integer> colNumero;
    @FXML private TableColumn<cromo, String> colNome;
    @FXML private TableColumn<cromo, String> colCategoria;
    @FXML private TableColumn<cromo, String> colLocalizacao;
    @FXML private TableColumn<cromo, LocalDate> colData;
    @FXML private TableColumn<cromo, String> colConservacao;
    @FXML private TableColumn<cromo, String> colSituacao;

    // Instância da tua classe de lógica
    private GestorCromos gestor = new GestorCromos();
    private ObservableList<cromo> listaParaTabela = FXCollections.observableArrayList();

    // Este método corre automaticamente assim que a janela abre
    @FXML
    public void initialize() {
        // Diz a cada coluna qual o getter da classe 'cromo' que deve mostrar
        colNumero.setCellValueFactory(cell -> new SimpleObjectProperty<>(cell.getValue().getNumero()));
        colNome.setCellValueFactory(cell -> new SimpleStringProperty(cell.getValue().getNome()));
        colCategoria.setCellValueFactory(cell -> new SimpleStringProperty(cell.getValue().getCategoria()));
        colLocalizacao.setCellValueFactory(cell -> new SimpleStringProperty(cell.getValue().getLocalizacao()));
        colData.setCellValueFactory(cell -> new SimpleObjectProperty<>(cell.getValue().getDataAquisicao()));
        colConservacao.setCellValueFactory(cell -> new SimpleStringProperty(cell.getValue().getEstadoConservacao()));
        colSituacao.setCellValueFactory(cell -> new SimpleStringProperty(verificarEstado(cell.getValue())));

        tabelaCromos.setItems(listaParaTabela);
    }

    // Método simples para mostrar texto na última coluna da tabela
    private String verificarEstado(cromo c) {
        if (c.isDesaparecido()) {
            return "Desaparecido";
        }
        if (c.isEmprestado()) {
            return "Emprestado";
        }
        return "Disponível";
    }

    // Atualiza a tabela com os cromos que estão no GestorCromos
    private void atualizarTabela() {
        listaParaTabela.setAll(gestor.getListaCromos());
        tabelaCromos.refresh();
    }

    // Botão Adicionar Cromo
    @FXML
    private void onAdicionarCromo() {
        TextInputDialog dialog = new TextInputDialog();
        dialog.setTitle("Adicionar Cromo");
        dialog.setHeaderText("Introduz os dados separados por vírgula:\nnumero, nome, categoria, localizacao, estado");
        dialog.setContentText("Exemplo: 10, Ronaldo, Selecao, Caderneta, Novo");

        dialog.showAndWait().ifPresent(texto -> {
            try {
                String[] partes = texto.split(",");
                int numero = Integer.parseInt(partes[0].trim());
                String nome = partes[1].trim();
                String categoria = partes[2].trim();
                String localizacao = partes[3].trim();
                String estado = partes[4].trim();

                cromo novo = new cromo(numero, nome, categoria, localizacao, LocalDate.now(), estado);
                if (gestor.adicionarCromo(novo)) {
                    atualizarTabela();
                } else {
                    mostrarAviso("Já existe um cromo com esse número!");
                }
            } catch (Exception e) {
                mostrarAviso("Dados inválidos! Verifica o formato.");
            }
        });
    }

    // Botão Emprestar Cromo
    @FXML
    private void onEmprestarCromo() {
        cromo selecionado = tabelaCromos.getSelectionModel().getSelectedItem();
        if (selecionado == null) {
            mostrarAviso("Seleciona primeiro um cromo na tabela.");
            return;
        }

        TextInputDialog dialog = new TextInputDialog();
        dialog.setTitle("Emprestar Cromo");
        dialog.setHeaderText("Emprestar Cromo #" + selecionado.getNumero());
        dialog.setContentText("Nome do amigo:");

        dialog.showAndWait().ifPresent(nomeAmigo -> {
            try {
                // Chama diretamente o teu método do GestorCromos (devolução prevista a 7 dias)
                boolean sucesso = gestor.emprestarCromo(selecionado.getNumero(), nomeAmigo, LocalDate.now().plusDays(7));
                if (sucesso) {
                    atualizarTabela();
                } else {
                    mostrarAviso("Não foi possível emprestar (já emprestado ou desaparecido).");
                }
            } catch (IllegalArgumentException e) {
                mostrarAviso(e.getMessage());
            }
        });
    }

    // Botão Registar Devolução
    @FXML
    private void onDevolverCromo() {
        cromo selecionado = tabelaCromos.getSelectionModel().getSelectedItem();
        if (selecionado == null) {
            mostrarAviso("Seleciona primeiro um cromo na tabela.");
            return;
        }

        // Chama diretamente o teu método do GestorCromos
        if (gestor.registarDevolucao(selecionado.getNumero())) {
            atualizarTabela();
        } else {
            mostrarAviso("Esse cromo não está emprestado.");
        }
    }

    // Botão Marcar como Desaparecido
    @FXML
    private void onMarcarDesaparecido() {
        cromo selecionado = tabelaCromos.getSelectionModel().getSelectedItem();
        if (selecionado == null) {
            mostrarAviso("Seleciona primeiro um cromo na tabela.");
            return;
        }

        // Chama diretamente o teu método do GestorCromos
        if (gestor.marcarComoDesaparecido(selecionado.getNumero())) {
            atualizarTabela();
        }
    }

    private void mostrarAviso(String mensagem) {
        Alert alert = new Alert(Alert.AlertType.INFORMATION);
        alert.setTitle("Aviso");
        alert.setHeaderText(null);
        alert.setContentText(mensagem);
        alert.showAndWait();
    }
}