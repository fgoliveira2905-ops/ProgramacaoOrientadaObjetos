import java.time.LocalDate;
import java.util.Optional;
import javafx.application.Platform;
import javafx.beans.property.SimpleObjectProperty;
import javafx.beans.property.SimpleStringProperty;
import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.collections.transformation.FilteredList;
import javafx.fxml.FXML;
import javafx.scene.control.*;

public class PrincipalController {

    @FXML private TableView<cromo> tabelaCromos;
    @FXML private TableColumn<cromo, Integer> colNumero;
    @FXML private TableColumn<cromo, String> colNome;
    @FXML private TableColumn<cromo, String> colCategoria;
    @FXML private TableColumn<cromo, String> colLocalizacao;
    @FXML private TableColumn<cromo, LocalDate> colData;
    @FXML private TableColumn<cromo, String> colConservacao;
    @FXML private TableColumn<cromo, String> colSituacao;

    @FXML private TextField campoPesquisa;
    @FXML private Label lblEstatisticas;

    private GestorCromos gestor = Persistencia.carregar();
    private ObservableList<cromo> listaParaTabela = FXCollections.observableArrayList();
    private FilteredList<cromo> listaFiltrada;

    @FXML
    public void initialize() {
        colNumero.setCellValueFactory(cell -> new SimpleObjectProperty<>(cell.getValue().getNumero()));
        colNome.setCellValueFactory(cell -> new SimpleStringProperty(cell.getValue().getNome()));
        colCategoria.setCellValueFactory(cell -> new SimpleStringProperty(cell.getValue().getCategoria()));
        colLocalizacao.setCellValueFactory(cell -> new SimpleStringProperty(cell.getValue().getLocalizacao()));
        colData.setCellValueFactory(cell -> new SimpleObjectProperty<>(cell.getValue().getDataAquisicao()));
        colConservacao.setCellValueFactory(cell -> new SimpleStringProperty(cell.getValue().getEstadoConservacao()));
        colSituacao.setCellValueFactory(cell -> new SimpleStringProperty(verificarEstado(cell.getValue())));

        listaFiltrada = new FilteredList<>(listaParaTabela, c -> true);
        tabelaCromos.setItems(listaFiltrada);

        campoPesquisa.textProperty().addListener((obs, antigo, novo) -> aplicarFiltro(novo));

        atualizarTabela();
    }

    private void aplicarFiltro(String termo) {
        String filtro = (termo == null) ? "" : termo.trim().toLowerCase();
        listaFiltrada.setPredicate(c -> {
            if (filtro.isEmpty()) {
                return true;
            }
            return String.valueOf(c.getNumero()).contains(filtro)
                    || c.getNome().toLowerCase().contains(filtro)
                    || c.getCategoria().toLowerCase().contains(filtro)
                    || c.getLocalizacao().toLowerCase().contains(filtro);
        });
    }

    private String verificarEstado(cromo c) {
        if (c.isDesaparecido()) {
            return "Desaparecido";
        }
        if (c.isEmprestado()) {
            for (Emprestimo e : gestor.getListaEmprestimos()) {
                if (e.getCromo().getNumero() == c.getNumero()) {
                    return "Emprestado a " + e.getNomeAmigo() + " (até " + e.getDataDevolucaoPrevista() + ")";
                }
            }
            return "Emprestado";
        }
        return "Disponível";
    }

    private void atualizarTabela() {
        listaParaTabela.setAll(gestor.getListaCromos());
        tabelaCromos.refresh();
        atualizarEstatisticas();
    }

    private void atualizarEstatisticas() {
        int total = gestor.getListaCromos().size();
        int emprestados = 0;
        int desaparecidos = 0;

        for (cromo c : gestor.getListaCromos()) {
            if (c.isDesaparecido()) {
                desaparecidos++;
            } else if (c.isEmprestado()) {
                emprestados++;
            }
        }
        int disponiveis = total - emprestados - desaparecidos;

        lblEstatisticas.setText(
            "Total: " + total + "  •  Disponíveis: " + disponiveis +
            "  •  Emprestados: " + emprestados + "  •  Desaparecidos: " + desaparecidos
        );
    }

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

    @FXML
    private void onEditarNome() {
        cromo selecionado = tabelaCromos.getSelectionModel().getSelectedItem();
        if (selecionado == null) {
            mostrarAviso("Seleciona primeiro um cromo na tabela.");
            return;
        }

        TextInputDialog dialog = new TextInputDialog(selecionado.getNome());
        dialog.setTitle("Editar Nome");
        dialog.setHeaderText("Editar nome do Cromo #" + selecionado.getNumero());
        dialog.setContentText("Novo nome:");

        dialog.showAndWait().ifPresent(novoNome -> {
            if (!novoNome.isBlank()) {
                selecionado.setNome(novoNome.trim());
                atualizarTabela();
            } else {
                mostrarAviso("O nome não pode ficar vazio.");
            }
        });
    }

    @FXML
    private void onEditarCategoria() {
        cromo selecionado = tabelaCromos.getSelectionModel().getSelectedItem();
        if (selecionado == null) {
            mostrarAviso("Seleciona primeiro um cromo na tabela.");
            return;
        }

        TextInputDialog dialog = new TextInputDialog(selecionado.getCategoria());
        dialog.setTitle("Editar Categoria");
        dialog.setHeaderText("Editar categoria do Cromo #" + selecionado.getNumero() + " (" + selecionado.getNome() + ")");
        dialog.setContentText("Nova categoria:");

        dialog.showAndWait().ifPresent(novaCat -> {
            if (!novaCat.isBlank()) {
                selecionado.setCategoria(novaCat.trim());
                atualizarTabela();
            } else {
                mostrarAviso("A categoria não pode ficar vazia.");
            }
        });
    }

    @FXML
    private void onEditarLocalizacao() {
        cromo selecionado = tabelaCromos.getSelectionModel().getSelectedItem();
        if (selecionado == null) {
            mostrarAviso("Seleciona primeiro um cromo na tabela.");
            return;
        }

        TextInputDialog dialog = new TextInputDialog(selecionado.getLocalizacao());
        dialog.setTitle("Editar Localização");
        dialog.setHeaderText("Editar localização do Cromo #" + selecionado.getNumero() + " (" + selecionado.getNome() + ")");
        dialog.setContentText("Nova localização:");

        dialog.showAndWait().ifPresent(novaLoc -> {
            if (!novaLoc.isBlank()) {
                selecionado.setLocalizacao(novaLoc.trim());
                atualizarTabela();
            } else {
                mostrarAviso("A localização não pode ficar vazia.");
            }
        });
    }

    @FXML
    private void onEditarConservacao() {
        cromo selecionado = tabelaCromos.getSelectionModel().getSelectedItem();
        if (selecionado == null) {
            mostrarAviso("Seleciona primeiro um cromo na tabela.");
            return;
        }

        TextInputDialog dialog = new TextInputDialog(selecionado.getEstadoConservacao());
        dialog.setTitle("Editar Conservação");
        dialog.setHeaderText("Editar estado de conservação do Cromo #" + selecionado.getNumero() + " (" + selecionado.getNome() + ")");
        dialog.setContentText("Novo estado (ex: Novo, Bom, Gasto):");

        dialog.showAndWait().ifPresent(novoEstado -> {
            if (!novoEstado.isBlank()) {
                selecionado.setEstadoConservacao(novoEstado.trim());
                atualizarTabela();
            } else {
                mostrarAviso("O estado de conservação não pode ficar vazio.");
            }
        });
    }

    @FXML
    private void onRemoverCromo() {
        cromo selecionado = tabelaCromos.getSelectionModel().getSelectedItem();
        if (selecionado == null) {
            mostrarAviso("Seleciona primeiro um cromo na tabela.");
            return;
        }

        Alert confirmacao = new Alert(Alert.AlertType.CONFIRMATION);
        confirmacao.setTitle("Remover Cromo");
        confirmacao.setHeaderText("Tens a certeza que queres remover o Cromo #" + selecionado.getNumero() + " (" + selecionado.getNome() + ")?");
        confirmacao.setContentText("Esta ação não pode ser anulada.");

        Optional<ButtonType> resultado = confirmacao.showAndWait();
        if (resultado.isPresent() && resultado.get() == ButtonType.OK) {
            if (gestor.removerCromo(selecionado.getNumero())) {
                atualizarTabela();
            } else {
                mostrarAviso("Não foi possível remover o cromo.");
            }
        }
    }

    @FXML
    private void onEmprestarCromo() {
        cromo selecionado = tabelaCromos.getSelectionModel().getSelectedItem();
        if (selecionado == null) {
            mostrarAviso("Seleciona primeiro um cromo na tabela.");
            return;
        }

        TextInputDialog dialog = new TextInputDialog();
        dialog.setTitle("Emprestar Cromo");
        dialog.setHeaderText("Emprestar Cromo #" + selecionado.getNumero() + " (" + selecionado.getNome() + ")");
        dialog.setContentText("Nome do amigo, dias (ex: João, 7):");

        dialog.showAndWait().ifPresent(entrada -> {
            try {
                String[] partes = entrada.split(",");
                String nomeAmigo = partes[0].trim();
                int dias = (partes.length > 1) ? Integer.parseInt(partes[1].trim()) : 7;

                if (dias < 0) {
                    mostrarAviso("O número de dias não pode ser negativo.");
                    return;
                }

                boolean sucesso = gestor.emprestarCromo(selecionado.getNumero(), nomeAmigo, LocalDate.now().plusDays(dias));
                if (sucesso) {
                    atualizarTabela();
                } else {
                    mostrarAviso("Não foi possível emprestar (já emprestado ou desaparecido).");
                }
            } catch (NumberFormatException e) {
                mostrarAviso("Número de dias inválido! Usa o formato: João, 7");
            } catch (IllegalArgumentException e) {
                mostrarAviso(e.getMessage());
            }
        });
    }

    @FXML
    private void onDevolverCromo() {
        cromo selecionado = tabelaCromos.getSelectionModel().getSelectedItem();
        if (selecionado == null) {
            mostrarAviso("Seleciona primeiro um cromo na tabela.");
            return;
        }

        if (gestor.registarDevolucao(selecionado.getNumero())) {
            atualizarTabela();
            mostrarAviso("Devolução registada! O cromo #" + selecionado.getNumero() + " voltou a ficar disponível.");
        } else {
            mostrarAviso("Esse cromo não está emprestado.");
        }
    }

    @FXML
    private void onVerEmprestimos() {
        if (gestor.getListaEmprestimos().isEmpty()) {
            mostrarAviso("Não tens nenhum cromo emprestado neste momento.");
            return;
        }

        StringBuilder sb = new StringBuilder();
        for (Emprestimo e : gestor.getListaEmprestimos()) {
            sb.append("• Cromo #").append(e.getCromo().getNumero())
              .append(" - ").append(e.getCromo().getNome())
              .append("\n   Amigo: ").append(e.getNomeAmigo())
              .append(" | Devolução prevista: ").append(e.getDataDevolucaoPrevista())
              .append("\n\n");
        }

        Alert alert = new Alert(Alert.AlertType.INFORMATION);
        alert.setTitle("Cromos Emprestados");
        alert.setHeaderText("Lista de Empréstimos Ativos (" + gestor.getListaEmprestimos().size() + ")");
        alert.setContentText(sb.toString());
        alert.showAndWait();
    }

    @FXML
    private void onMarcarDesaparecido() {
        cromo selecionado = tabelaCromos.getSelectionModel().getSelectedItem();
        if (selecionado == null) {
            mostrarAviso("Seleciona primeiro um cromo na tabela.");
            return;
        }

        if (gestor.marcarComoDesaparecido(selecionado.getNumero())) {
            atualizarTabela();
        }
    }

    @FXML
    private void onGuardar() {
        if (Persistencia.guardar(gestor)) {
            mostrarAviso("Dados guardados com sucesso em cromos.txt!");
        } else {
            mostrarAviso("Erro ao guardar os dados.");
        }
    }

    @FXML
    private void onSair() {
        Persistencia.guardar(gestor);
        Platform.exit();
    }

    private void mostrarAviso(String mensagem) {
        Alert alert = new Alert(Alert.AlertType.INFORMATION);
        alert.setTitle("Aviso");
        alert.setHeaderText(null);
        alert.setContentText(mensagem);
        alert.showAndWait();
    }
}