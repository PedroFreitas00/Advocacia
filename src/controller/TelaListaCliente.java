package controller;

import java.sql.Connection;
import java.sql.SQLException;
import java.util.List;

import DAO.ClienteDAO;
import DAO.ConexaoBD;
import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.event.ActionEvent;
import javafx.fxml.FXML;
import javafx.fxml.FXMLLoader;
import javafx.scene.Node;
import javafx.scene.Parent;
import javafx.scene.Scene;
import javafx.scene.control.Button;
import javafx.scene.control.TableColumn;
import javafx.scene.control.TableView;
import javafx.scene.control.TextField;
import javafx.scene.control.cell.PropertyValueFactory;
import javafx.stage.Stage;
import model.ListaCliente;
import model.Util.MensagemUtil;

public class TelaListaCliente {

    @FXML
    private Button botaoBuscar;

    @FXML
    private Button botaoResetar;

    @FXML
    private Button botaoVoltar;

    @FXML
    private TextField campoId;

    @FXML
    private TextField campoIdade;

    @FXML
    private TextField campoNome;

    @FXML
    private TableColumn<ListaCliente, Integer> colunaId;

    @FXML
    private TableColumn<ListaCliente, Integer> colunaIdade;

    @FXML
    private TableColumn<ListaCliente, String> colunaNome;

    @FXML
    private TableView<ListaCliente> tabelaClientes;

    private ObservableList<ListaCliente> listaClientes = FXCollections.observableArrayList();

    @FXML
    public void initialize() {
        colunaId.setCellValueFactory(new PropertyValueFactory<>("id"));
        colunaNome.setCellValueFactory(new PropertyValueFactory<>("nome"));
        colunaIdade.setCellValueFactory(new PropertyValueFactory<>("idade"));

        tabelaClientes.setItems(listaClientes);
        carregarClientesTabela(null, null, null);
    }

    private void carregarClientesTabela(Integer idFiltro, String nomeFiltro, Integer idadeFiltro) {
        Connection conn = null;
        try {
            conn = ConexaoBD.conectar();
            if (conn == null) {
                MensagemUtil.exibirErro("Não foi possível conectar ao banco de dados para listar clientes.");
                return;
            }

            ClienteDAO clienteDAO = new ClienteDAO(conn);

            List<ListaCliente> resultadoBusca = clienteDAO.listarClientes(idFiltro, nomeFiltro, idadeFiltro);

            listaClientes.setAll(resultadoBusca);
        } catch (SQLException e) {
            System.err.println("Erro de banco de dados ao carregar clientes: " + e.getMessage());
            e.printStackTrace();
            MensagemUtil.exibirErro("Ocorreu um erro ao carregar a lista de clientes.");
        } catch (Exception e) {
            System.err.println("Erro inesperado ao carregar clientes: " + e.getMessage());
            e.printStackTrace();
            MensagemUtil.exibirErro("Ocorreu um erro inesperado ao carregar a lista.");
        } finally {
            try {
                if (conn != null) {
                    conn.close();
                }
            } catch (SQLException closeEx) {
                System.out.println("Erro ao fechar conexao: " + closeEx.getMessage());
                closeEx.printStackTrace();
            }
        }
    }

    @FXML
    void buscarCliente(ActionEvent event) {
        Integer id = null;
        String nome = campoNome.getText();
        Integer idade = null;

        if (!campoId.getText().isEmpty()) {
            try {
                id = Integer.parseInt(campoId.getText());
                if (id <= 0) {
                    MensagemUtil.exibirAviso("O ID deve ser um número positivo.");
                    return;
                }
            } catch (NumberFormatException e) {
                MensagemUtil.exibirAviso("Por favor, insira um número válido para o ID.");
                return;
            }
        }

        if (!campoIdade.getText().isEmpty()) {
            try {
                idade = Integer.parseInt(campoIdade.getText());
                if (idade <= 0) {
                    MensagemUtil.exibirAviso("A idade deve ser um número positivo.");
                    return;
                }
            } catch (NumberFormatException e) {
                MensagemUtil.exibirAviso("Por favor, insira um número válido para a idade.");
                return;
            }
        }

        carregarClientesTabela(id, nome, idade);
    }

    @FXML
    void resetarTabela(ActionEvent event) {
        campoId.clear();
        campoNome.clear();
        campoIdade.clear();
        carregarClientesTabela(null, null, null);
    }

    @FXML
    void voltarTela(ActionEvent event) {
        try {
            Parent root = FXMLLoader.load(getClass().getResource("/view/TelaAdministracao.fxml"));
            Stage stage = (Stage) ((Node) event.getSource()).getScene().getWindow();
            stage.setScene(new Scene(root));
            stage.setResizable(false);
            stage.show();
        } catch (Exception e) {
            e.printStackTrace();
            MensagemUtil.exibirErro("Não foi possível voltar para a tela de administração.");
        }
    }

}
