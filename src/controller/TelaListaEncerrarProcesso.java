package controller;

import java.sql.Connection;
import java.sql.SQLException;
import java.time.LocalDate;
import java.util.List;

import DAO.ConexaoBD;
import DAO.NotificacaoDAO;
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
import javafx.scene.control.DatePicker;
import javafx.scene.control.TableColumn;
import javafx.scene.control.TableView;
import javafx.scene.control.TextField;
import javafx.scene.control.cell.PropertyValueFactory;
import javafx.stage.Stage;
import model.ListaProcessoCliente;
import model.Processo;
import model.Enums.Status;
import model.Util.MensagemUtil;

public class TelaListaEncerrarProcesso {

    @FXML
    private Button botaoBuscar;

    @FXML
    private Button botaoEncerrar;

    @FXML
    private Button botaoLimpar;

    @FXML
    private Button botaoVoltar;

    @FXML
    private TextField campoId;

    @FXML
    private TextField campoStatus;

    @FXML
    private TableColumn<ListaProcessoCliente, LocalDate> colunaDataSolicitacao;

    @FXML
    private TableColumn<ListaProcessoCliente, String> colunaDescricao;

    @FXML
    private TableColumn<ListaProcessoCliente, Integer> colunaId;

    @FXML
    private TableColumn<ListaProcessoCliente, String> colunaNome;

    @FXML
    private TableColumn<ListaProcessoCliente, String> colunaStatus;

    @FXML
    private DatePicker dataPickerSolicitacao;

    @FXML
    private TableView<ListaProcessoCliente> tabelaMeusProcessos;

    ObservableList<ListaProcessoCliente> listaProcesso = FXCollections.observableArrayList();

    private int idClienteLogado;
    private String nomeClienteLogado; 


    public void setDadosClienteLogado(int id, String nome) {
        this.idClienteLogado = id;
        this.nomeClienteLogado = nome;
        carregarProcessos(null, null, null, null);
    }

    @FXML
    void initialize(){
        colunaId.setCellValueFactory(new PropertyValueFactory<>("id"));
        colunaNome.setCellValueFactory(new PropertyValueFactory<>("nomeAdvogado"));
        colunaDescricao.setCellValueFactory(new PropertyValueFactory<>("descricao"));
        colunaStatus.setCellValueFactory(new PropertyValueFactory<>("status"));
        colunaDataSolicitacao.setCellValueFactory(new PropertyValueFactory<>("dataSolicitacao"));
    
        tabelaMeusProcessos.setItems(listaProcesso);
    }

    private void carregarProcessos(Integer idFiltro, String nomeAdvogadoFiltro, Status statusFiltro, LocalDate dataSolicitacaoFiltro){
        Connection conn = null;

        try {
            conn = ConexaoBD.conectar();
            if(conn == null){
                MensagemUtil.exibirErro("Não foi possível conectar ao banco de dados.");
                return;
            }

            ProcessoDAO processoDAO = new ProcessoDAO(conn);

            List<ListaProcessoCliente> resultados = processoDAO.listarProcessosCliente(idClienteLogado, idFiltro, nomeAdvogadoFiltro, statusFiltro, dataSolicitacaoFiltro);
        
            resultados.removeIf(p -> !(p.getStatus() == Status.Solicitado || p.getStatus() == Status.Pendente));

            listaProcesso.setAll(resultados);
        } catch (SQLException e) {
            e.printStackTrace();
            MensagemUtil.exibirErro("Erro ao carregar processos");
        }finally{
            try {
                if(conn != null) conn.close();
            } catch (SQLException e) {
                e.printStackTrace();
            }
        }
    }

    @FXML
    void buscarFiltro(ActionEvent event) {
        Integer idFiltro = null;
        Status statusFiltro = null;

        String idTexto = campoId.getText().trim();
        if(!idTexto.isEmpty()){
            try {
                idFiltro = Integer.parseInt(idTexto);
            } catch (NumberFormatException e) {
                MensagemUtil.exibirErro("Id inválido");
                return;
            }
        }

        String statusTexto = campoStatus.getText().trim();
        if(!statusTexto.isEmpty()){
            try {
                statusFiltro = Status.valueOf(capitalizeFirstLetter(statusTexto));
            } catch (IllegalArgumentException e) {
                MensagemUtil.exibirErro("Status inválido. Use: Solicitado, Pendente");
                return;
            }
        }

        LocalDate dataFiltro = dataPickerSolicitacao.getValue();
        carregarProcessos(idFiltro, null, statusFiltro, dataFiltro);
    }

    @FXML
    void encerrarProcesso(ActionEvent event) {
        ListaProcessoCliente processoSelecionado = tabelaMeusProcessos.getSelectionModel().getSelectedItem();

        if(processoSelecionado == null){
            MensagemUtil.exibirInfo("Selecione um processo para encerrar");
            return;
        }

        Connection conn = null;
        try {
            conn = ConexaoBD.conectar();
            if(conn == null){
                MensagemUtil.exibirErro("Não foi possivel conectar ao banco de dados");
                return;
            }

            ProcessoDAO processoDAO = new ProcessoDAO(conn);
            NotificacaoDAO notificacaoDAO = new NotificacaoDAO(conn);

            Processo processo = processoDAO.buscarProcessoPorId(processoSelecionado.getId());
            if(processo == null){
                MensagemUtil.exibirErro("Processo não Encontrado");
                return;
            }

            if(!processo.getStatus().equals(Status.Pendente) && !processo.getStatus().equals(Status.Solicitado)){
                MensagemUtil.exibirAviso("Somente processos com status 'Solicitado' ou 'Pendente' podem ser encerrados.");
                return;
            }
            
            processo.setStatus(Status.Encerrado);
            processo.setDataEncerramento(LocalDate.now());

            boolean atualizado = processoDAO.atualizarProcesso(processo);
            if(atualizado){

                if(processo.getAdvogadoId() != null){
                    notificacaoDAO.inserirNotificacao(
                        processo.getId(),
                        processo.getAdvogadoId(),
                        "O cliente " + nomeClienteLogado + " encerrou o processo ID " + processo.getId() + "."
                        );
                }
                MensagemUtil.exibirInfo("Processo encerrado com sucesso");
                carregarProcessos(null, null, null, null);
            }else{
                MensagemUtil.exibirErro("Falha ao encerrar o processo");
            }
        } catch (SQLException e) {
            e.printStackTrace();
            MensagemUtil.exibirErro("Erro ao encerrar o processo.");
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
    void limparFiltro(ActionEvent event) {
        campoId.clear();
        campoStatus.clear();
        dataPickerSolicitacao.setValue(null);
        carregarProcessos(null, null, null, null);
    }

    @FXML
    void voltarTela(ActionEvent event) {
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

    private String capitalizeFirstLetter(String s) {
        if (s == null || s.isEmpty())
            return s;
        return s.substring(0, 1).toUpperCase() + s.substring(1).toLowerCase();
    }
}
