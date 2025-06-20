package controller;

import java.sql.Connection;
import java.sql.SQLException;
import java.time.LocalDate;
import java.util.List;

import DAO.ConexaoBD;
import DAO.ProcessoDAO;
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
import javafx.scene.control.cell.PropertyValueFactory;
import javafx.stage.Modality;
import javafx.stage.Stage;
import model.ListaProcessoCliente;
import model.Enums.Status;
import model.Util.MensagemUtil;
import model.Util.NotificacaoUtil;

public class TelaListaProcessoCliente {

    @FXML
    private Button botaoFiltro;

    @FXML
    private Button botaoVoltar;

    @FXML
    private TableColumn<ListaProcessoCliente, String> colunaDataSolicitacao;

    @FXML
    private TableColumn<ListaProcessoCliente, String> colunaDescricao;

    @FXML
    private TableColumn<ListaProcessoCliente, String> colunaEspecializacao;

    @FXML
    private TableColumn<ListaProcessoCliente, Integer> colunaId;

    @FXML
    private TableColumn<ListaProcessoCliente, String> colunaNome;

    @FXML
    private TableColumn<ListaProcessoCliente, String> colunaStatus;

    @FXML
    private TableView<ListaProcessoCliente> tabelaMeusProcessos;

    private ObservableList<ListaProcessoCliente> listaProcessos = FXCollections.observableArrayList();
    private int idClienteLogado;
    private String nomeClienteLogado;

    public void setDadosClienteLogado(int id, String nome) {
        this.idClienteLogado = id;
        this.nomeClienteLogado = nome;
        
        Connection conn = ConexaoBD.conectar();
        if(conn != null){
            NotificacaoUtil.exibirNotificacoes(idClienteLogado, conn);
            try {
                conn.close();
            } catch (SQLException e) {
                e.printStackTrace();
            }
        }
        
        carregarProcessos(null, null, null, null);
    }

    @FXML
    private void initialize() {
        colunaId.setCellValueFactory(new PropertyValueFactory<>("id"));
        colunaNome.setCellValueFactory(new PropertyValueFactory<>("nomeAdvogado"));
        colunaEspecializacao.setCellValueFactory(new PropertyValueFactory<>("especializacaoAdvogado"));
        colunaDescricao.setCellValueFactory(new PropertyValueFactory<>("descricao"));
        colunaStatus.setCellValueFactory(new PropertyValueFactory<>("status"));
        colunaDataSolicitacao.setCellValueFactory(new PropertyValueFactory<>("dataSolicitacao"));

        tabelaMeusProcessos.setItems(listaProcessos);
    }

    public void carregarProcessos(Integer idFiltro, String nomeAdvogadoFiltro, Status statusFiltro, LocalDate dataSolicitacaoFiltro) {
        Connection conn = null;
        try {
            conn = ConexaoBD.conectar();
            if (conn == null) {
                MensagemUtil.exibirErro("Não foi possível conectar ao banco de dados.");
                return;
            }

            ProcessoDAO processoDAO = new ProcessoDAO(conn);

            List<ListaProcessoCliente> resultados = processoDAO.listarProcessosCliente(idClienteLogado, idFiltro,
                    nomeAdvogadoFiltro, statusFiltro, dataSolicitacaoFiltro);

            listaProcessos.setAll(resultados);

        } catch (SQLException e) {
            System.out.println("Erro SQL: " + e.getMessage());
            e.printStackTrace();
            MensagemUtil.exibirErro("Erro ao carregar processos.");
        } catch (Exception e) {
            System.err.println("Erro: " + e.getMessage());
            e.printStackTrace();
            MensagemUtil.exibirErro("Erro inesperado ao carregar processos.");
        } finally {
            try {
                if (conn != null)
                    conn.close();
            } catch (SQLException e) {
                e.printStackTrace();
            }
        }
    }

    @FXML
    void abrirFiltro(ActionEvent event) {

        try {
            FXMLLoader loader = new FXMLLoader(getClass().getResource("/view/TelaFiltroProcessoCliente.fxml"));
            Parent root = loader.load();

            TelaFiltroProcessoCliente controller = loader.getController();
            controller.setTelaListaController(this);

            Stage stage = new Stage();
            stage.setScene(new Scene(root));
            stage.setTitle("Filtro de Processos");
            stage.setResizable(false);
            stage.initModality(Modality.NONE);
            stage.show();
        } catch (Exception e) {
            e.printStackTrace();
            MensagemUtil.exibirErro("Erro ao abrir a tela de filtro");
        }
    }

    @FXML
    void voltarTela(ActionEvent event){
        try {
            FXMLLoader loader = new FXMLLoader(getClass().getResource("/view/TelaFuncionalidadeCliente.fxml"));
            Parent root = loader.load();

            TelaFuncionalidadeCliente controller = loader.getController();
            controller.setUsuarioLogado(idClienteLogado, nomeClienteLogado);

            Stage stage = (Stage) ((Node) event.getSource()).getScene().getWindow();
            stage.setScene(new Scene(root));
            stage.setResizable(false);
            stage.show();

        } catch (Exception e) {
            e.printStackTrace();
            MensagemUtil.exibirErro("Não foi possível voltar à tela de funcionalidades.");
        }
    }
}
