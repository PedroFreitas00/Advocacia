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
import javafx.stage.Stage;
import model.ListaHistoricoProcesso;
import model.Util.MensagemUtil;

public class TelaHistoricoProcesso {

    @FXML
    private Button botaoFiltro;

    @FXML
    private Button botaoVoltar;

    @FXML
    private TableColumn<ListaHistoricoProcesso, LocalDate> colunaDataEncerramento;

    @FXML
    private TableColumn<ListaHistoricoProcesso, LocalDate> colunaDataSolicitacao;

    @FXML
    private TableColumn<ListaHistoricoProcesso, String> colunaDescricao;

    @FXML
    private TableColumn<ListaHistoricoProcesso, Integer> colunaId;

    @FXML
    private TableColumn<ListaHistoricoProcesso, String> colunaNomeAdvogado;

    @FXML
    private TableColumn<ListaHistoricoProcesso, String> colunaNomeCliente;

    @FXML
    private TableColumn<ListaHistoricoProcesso, String> colunaStatus;

    @FXML
    private TableView<ListaHistoricoProcesso> tabelaHistoricoProcesso;

    private ObservableList<ListaHistoricoProcesso> listaProcessos = FXCollections.observableArrayList();
    
    @FXML
    void initialize(){
        colunaId.setCellValueFactory(new PropertyValueFactory<>("id"));
        colunaNomeAdvogado.setCellValueFactory(new PropertyValueFactory<>("nomeAdvogado"));
        colunaNomeCliente.setCellValueFactory(new PropertyValueFactory<>("nomeCliente"));
        colunaDescricao.setCellValueFactory(new PropertyValueFactory<>("descricao"));
        colunaStatus.setCellValueFactory(new PropertyValueFactory<>("status"));
        colunaDataSolicitacao.setCellValueFactory(new PropertyValueFactory<>("dataSolicitacao"));
        colunaDataEncerramento.setCellValueFactory(new PropertyValueFactory<>("dataEncerramento"));
    
        tabelaHistoricoProcesso.setItems(listaProcessos);

        carregarHistorico(null, null, null, null, null, null);
    }
    
    public void carregarHistorico(Integer id, String nomeAdvogado, String nomeCliente, String status,
                                LocalDate dataSolicitacao, LocalDate dataEncerramento){

        Connection conn = null;

        try {
            conn = ConexaoBD.conectar();
            ProcessoDAO processoDAO = new ProcessoDAO(conn);

            List<ListaHistoricoProcesso> lista = processoDAO.listarHistoricoProcesso(id, nomeAdvogado, nomeCliente, status, dataSolicitacao, dataEncerramento);
            
            listaProcessos.setAll(lista);
        } catch (SQLException e) {
            e.printStackTrace();
            MensagemUtil.exibirErro("Erro ao carregar histórico de processos.");
        }finally{
            try {
                if(conn != null)
                conn.close();
            } catch (SQLException e) {
                e.printStackTrace();
            }
        }
    }

    @FXML
    void abrirFiltro(ActionEvent event) {
        try {
            FXMLLoader loader = new FXMLLoader(getClass().getResource("/view/TelaFiltroHistoricoProcesso.fxml"));
            Parent root = loader.load();

            TelaFiltroHistoricoProcesso controller = loader.getController();
            controller.setTelaHistoricoController(this);

            Stage stage = new Stage();
            stage.setScene(new Scene(root));
            stage.setTitle("Filtro de Processos");
            stage.setResizable(false);
            stage.initModality(null);
            stage.show();
        } catch (Exception e) {
            e.printStackTrace();
            MensagemUtil.exibirErro("Erro ao abrir a tela de filtro");
        }    
    }

    @FXML
    void voltarTela(ActionEvent event) {
        try {
            FXMLLoader loader = new FXMLLoader(getClass().getResource("/view/TelaAdministracao.fxml"));
            Parent root = loader.load();

            Stage stage = (Stage) ((Node) event.getSource()).getScene().getWindow();
            stage.setScene(new Scene(root));
            stage.setResizable(false);
            stage.show();
        } catch (Exception e) {
            e.printStackTrace();
            MensagemUtil.exibirErro("Erro ao voltar para a tela anterior");
        }
    }

}

