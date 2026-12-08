import java.time.LocalDate;
import javafx.beans.property.SimpleStringProperty;
import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.fxml.FXML;
import javafx.scene.control.*;
import javafx.stage.Stage;

public class EmprestarController {

    @FXML private Label lblTituloCromo;
    @FXML private TableView<Amigo> tabelaAmigos;
    @FXML private TableColumn<Amigo, String> colNomeAmigo;
    @FXML private TableColumn<Amigo, String> colContactoAmigo;
    @FXML private TextField campoDias;

    private GestorCromos gestor;
    private GestorDeAmigos gestorAmigos;
    private cromo cromoSelecionado;
    private Runnable aoConcluir;
    private ObservableList<Amigo> listaAmigosObs = FXCollections.observableArrayList();

    @FXML
    public void initialize() {
        colNomeAmigo.setCellValueFactory(cell -> new SimpleStringProperty(cell.getValue().getNome()));
        colContactoAmigo.setCellValueFactory(cell -> new SimpleStringProperty(cell.getValue().getContacto()));
        tabelaAmigos.setItems(listaAmigosObs);
    }

    public void configurar(GestorCromos gestor, GestorDeAmigos gestorAmigos, cromo cromoSelecionado, Runnable aoConcluir) {
        this.gestor = gestor;
        this.gestorAmigos = gestorAmigos;
        this.cromoSelecionado = cromoSelecionado;
        this.aoConcluir = aoConcluir;

        lblTituloCromo.setText("Emprestar Cromo #" + cromoSelecionado.getNumero() + " — " + cromoSelecionado.getNome());
        atualizarLista();
    }

    private void atualizarLista() {
        listaAmigosObs.setAll(gestorAmigos.getListaAmigos());
        tabelaAmigos.refresh();
    }

    @FXML
    private void onAdicionarAmigo() {
        TextInputDialog dialog = new TextInputDialog();
        dialog.setTitle("Adicionar Amigo");
        dialog.setHeaderText("Introduz o nome e o contacto separados por vírgula:");
        dialog.setContentText("Exemplo: João Silva, 912345678");

        dialog.showAndWait().ifPresent(entrada -> {
            try {
                String[] partes = entrada.split(",", 2);
                String nome = partes[0].trim();
                String contacto = (partes.length > 1) ? partes[1].trim() : "";

                Amigo novo = new Amigo(nome, contacto);
                if (gestorAmigos.adicionarAmigo(novo)) {
                    atualizarLista();
                } else {
                    mostrarAviso("Já existe um amigo com esse nome.");
                }
            } catch (IllegalArgumentException e) {
                mostrarAviso(e.getMessage());
            }
        });
    }

    @FXML
    private void onRemoverAmigo() {
        Amigo selecionado = tabelaAmigos.getSelectionModel().getSelectedItem();
        if (selecionado == null) {
            mostrarAviso("Seleciona primeiro um amigo na lista.");
            return;
        }
        gestorAmigos.removerAmigo(selecionado.getNome());
        atualizarLista();
    }

    @FXML
    private void onConfirmarEmprestimo() {
        Amigo amigo = tabelaAmigos.getSelectionModel().getSelectedItem();
        if (amigo == null) {
            mostrarAviso("Seleciona um amigo da lista para emprestar o cromo.");
            return;
        }

        try {
            int dias = Integer.parseInt(campoDias.getText().trim());
            if (dias < 0) {
                mostrarAviso("O número de dias não pode ser negativo.");
                return;
            }

            boolean sucesso = gestor.emprestarCromo(
                    cromoSelecionado.getNumero(),
                    amigo.getNome(),
                    LocalDate.now().plusDays(dias));

            if (sucesso) {
                if (aoConcluir != null) aoConcluir.run();
                fecharJanela();
            } else {
                mostrarAviso("Não foi possível emprestar (cromo já emprestado ou desaparecido).");
            }
        } catch (NumberFormatException e) {
            mostrarAviso("Indica um número de dias válido.");
        }
    }

    @FXML
    private void onCancelar() {
        fecharJanela();
    }

    private void fecharJanela() {
        Stage stage = (Stage) tabelaAmigos.getScene().getWindow();
        stage.close();
    }

    private void mostrarAviso(String msg) {
        Alert alert = new Alert(Alert.AlertType.INFORMATION);
        alert.setTitle("Aviso");
        alert.setHeaderText(null);
        alert.setContentText(msg);
        alert.showAndWait();
    }
}