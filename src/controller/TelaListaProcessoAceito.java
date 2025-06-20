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
import model.ListaProcessoAdvogado;
import model.Processo;
import model.Enums.Status;
import model.Util.MensagemUtil;
import model.Util.NotificacaoUtil;

public class TelaListaProcessoAceito {

    @FXML
    private Button botaoBuscar;

    @FXML
    private Button botaoLimpar;

    @FXML
    private TextField campoId;

    @FXML
    private TextField campoNome;

    @FXML
    private TableColumn<ListaProcessoAdvogado, LocalDate> colunaDataSolicitacao;

    @FXML
    private TableColumn<ListaProcessoAdvogado, String> colunaDescricao;

    @FXML
    private TableColumn<ListaProcessoAdvogado, Integer> colunaId;

    @FXML
    private TableColumn<ListaProcessoAdvogado, String> colunaNomeCliente;

    @FXML
    private DatePicker dataPickerSolicitacao;

    @FXML
    private TableView<ListaProcessoAdvogado> tabelaProcessoAceito;

    private ObservableList<ListaProcessoAdvogado> listaProcessos = FXCollections.observableArrayList();
    private int idAdvogadoLogado;
    private String nomeAdvogadoLogado;

    public void setDadosAdvogadoLogado(int id, String nome){
        this.idAdvogadoLogado = id;
        this.nomeAdvogadoLogado = nome;
        
        Connection conn = ConexaoBD.conectar();
        if(conn != null){
            NotificacaoUtil.exibirNotificacoes(idAdvogadoLogado, conn);
            try{
                conn.close();
            }catch(SQLException e){
                e.printStackTrace();
            }
        }
        carregarProcessosAceitos(null, null, null);
    }
    
    @FXML
    public void initialize(){
        colunaId.setCellValueFactory(new PropertyValueFactory<>("id"));
        colunaNomeCliente.setCellValueFactory(new PropertyValueFactory<>("nomeClienteHistorico"));
        colunaDescricao.setCellValueFactory(new PropertyValueFactory<>("descricao"));
        colunaDataSolicitacao.setCellValueFactory(new PropertyValueFactory<>("dataSolicitacao"));

        tabelaProcessoAceito.setItems(listaProcessos);
    }

    private void carregarProcessosAceitos(Integer idFiltro, String nomeFiltro, LocalDate dataSolicitacaoFiltro){
        Connection conn = null;
        try {
            conn = ConexaoBD.conectar();
            if(conn == null){
                MensagemUtil.exibirErro("Não foi possível conectar ao banco de dados para listar os processos.");
                return;
            }

            ProcessoDAO processoDAO = new ProcessoDAO(conn);
            List<ListaProcessoAdvogado> resultados = processoDAO.listaProcessosAceito(idAdvogadoLogado, idFiltro, nomeFiltro, dataSolicitacaoFiltro);
            listaProcessos.setAll(resultados);
        
        } catch (SQLException e) {
            System.err.println("Erro SQL ao carregar pedidos de processo: " + e.getMessage());
            e.printStackTrace();
            MensagemUtil.exibirErro("Ocorreu um erro ao carregar os pedidos de processo.");
        }catch (Exception e){
            System.err.println("Erro inesperado ao carregar pedidos de processo: " + e.getMessage());
            e.printStackTrace();
            MensagemUtil.exibirErro("Ocorreu um erro inesperado ao carregar os pedidos de processo.");
        }finally{
            try {
                if(conn != null) conn.close();
            } catch (SQLException closeEx) {
                System.err.println("Erro ao fechar conexao: " + closeEx.getMessage());
                closeEx.printStackTrace();
            }
        }
    }

    @FXML
    void buscarProcesso(ActionEvent event) {
        Integer idFiltro = null;
        String nomeClienteFiltro = campoNome.getText();
        LocalDate dataSolicitacaoFiltro = dataPickerSolicitacao.getValue();

        if(!campoId.getText().isEmpty()){
            try {
                idFiltro = Integer.parseInt(campoId.getText());
                if(idFiltro <= 0){
                    MensagemUtil.exibirAviso("O ID deve ser um número positivo.");
                    return;
                }
            } catch (NumberFormatException e) {
                MensagemUtil.exibirAviso("Por favor, insira um número válido para o ID.");
                return;
            }
        }
        carregarProcessosAceitos(idFiltro, nomeClienteFiltro, dataSolicitacaoFiltro);
    }

    @FXML
    void encerrarProcesso(ActionEvent event){
        ListaProcessoAdvogado processoSelecionado = tabelaProcessoAceito.getSelectionModel().getSelectedItem();

        if(processoSelecionado == null){
            MensagemUtil.exibirAviso("Por favor, selecione um processo para cancelar");
            return;
        }

        Connection conn = null;
        try {
            conn = ConexaoBD.conectar();
            if(conn == null){
                MensagemUtil.exibirErro("Não foi possivel conectar ao banco de dados.");
                return;
            }

            ProcessoDAO processoDAO = new ProcessoDAO(conn);
            NotificacaoDAO notificacaoDAO = new NotificacaoDAO(conn);

            Processo processo = processoDAO.buscarProcessoPorId(processoSelecionado.getId());
        
            if(processo == null){
                MensagemUtil.exibirErro("Processo não encontrado");
                return;
            }

            if (!processo.getStatus().equals(Status.Pendente)) {
                MensagemUtil.exibirAviso("Somente processos com status 'Pendente' podem ser encerrados.");
                return;
            }

            processo.setStatus(Status.Encerrado);
            processo.setDataEncerramento(LocalDate.now());

            boolean atualizado = processoDAO.atualizarProcesso(processo);

            if(atualizado){

                if(processo.getClienteId() != null){
                    notificacaoDAO.inserirNotificacao(
                        processo.getId(),
                        processo.getClienteId(),
                        "O advogado " + nomeAdvogadoLogado + " encerrou o processo ID " + processo.getId() + "."
                    );
                }
                MensagemUtil.exibirSucesso("Processo encerrado com sucesso");
                carregarProcessosAceitos(null, null, null);
            }else{
                MensagemUtil.exibirErro("Falha ao encerrar o processo");
            }
        } catch (SQLException e) {
            System.err.println("Erro SQL ao encerrar processo: " + e.getMessage());
            e.printStackTrace();
            MensagemUtil.exibirErro("Erro ao encerrar o processo.");
        } catch (Exception e){
            System.err.println("Erro inesperado: " + e.getMessage());
            e.printStackTrace();
            MensagemUtil.exibirErro("Erro inesperado ao encerrar o processo.");
        }finally{
            try {
                if(conn != null) conn.close();
            } catch (SQLException e) {
                System.err.println("Erro ao fechar conexão: " + e.getMessage());
            }
        }
    }
    @FXML
    void limparFiltro(ActionEvent event) {
        campoId.clear();
        campoNome.clear();
        dataPickerSolicitacao.setValue(null);
        carregarProcessosAceitos(null, null, null);
    }

    @FXML
    void voltarTela(ActionEvent event){
        try {
            FXMLLoader loader = new FXMLLoader(getClass().getResource("/view/TelaFuncionalidadeAdvogado.fxml"));
            Parent root = loader.load();

            TelaFuncionalidadeAdvogado controller = loader.getController();
            if(controller != null){
                controller.setUsuarioLogado(this.idAdvogadoLogado, this.nomeAdvogadoLogado);
            }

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
