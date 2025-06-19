package controller;

import java.sql.Connection;
import java.sql.SQLException;
import java.time.LocalDate;
import java.util.List;

import DAO.ConexaoBD;
import DAO.ProcessoDAO;
import Util.MensagemUtil;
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

public class TelaListaProcessoAdvogado {

    @FXML
    private Button botaoAceitar;

    @FXML
    private Button botaoBuscar;

    @FXML
    private Button botaoLimpar;

    @FXML
    private Button botaoNegar;

    @FXML
    private Button botaoVoltar;

    @FXML
    private TextField campoId;

    @FXML
    private TextField campoNome;

    @FXML
    private TableColumn<ListaProcessoAdvogado, LocalDate> colunaDataSolicitacao;

    @FXML
    private TableColumn<ListaProcessoAdvogado, String> colunaDescricao;

    @FXML
    private TableColumn<ListaProcessoAdvogado, Integer> colunaIdProcesso;

    @FXML
    private TableColumn<ListaProcessoAdvogado, String> colunaNomeCliente;

    @FXML
    private TableColumn<ListaProcessoAdvogado, String> colunaStatus;

    @FXML
    private DatePicker dataPickerSolicitacao;

    @FXML
    private TableView<ListaProcessoAdvogado> tabelaPedidosProcessos;

    private ObservableList<ListaProcessoAdvogado> listaPedidos = FXCollections.observableArrayList();
    private int idAdvogadoLogado;
    private String nomeAdvogadoLogado;

    public void setDadosAdvogadoLogado(int idAdvogado, String nomeAdvogado) {
        this.idAdvogadoLogado = idAdvogado;
        this.nomeAdvogadoLogado = nomeAdvogado;
        carregarPedidosProcessos(null, null, null);
    }

    @FXML
    public void initialize() {
        colunaIdProcesso.setCellValueFactory(new PropertyValueFactory<>("id"));
        colunaNomeCliente.setCellValueFactory(new PropertyValueFactory<>("nomeClienteHistorico"));
        colunaStatus.setCellValueFactory(new PropertyValueFactory<>("status"));
        colunaDescricao.setCellValueFactory(new PropertyValueFactory<>("descricao"));
        colunaDataSolicitacao.setCellValueFactory(new PropertyValueFactory<>("dataSolicitacao"));

        tabelaPedidosProcessos.setItems(listaPedidos);
    }

    private void carregarPedidosProcessos(Integer idFiltro, String nomeFiltro, LocalDate dataSolicitacaoFiltro) {
        Connection conn = null;
        try {
            conn = ConexaoBD.conectar();
            if (conn == null) {
                MensagemUtil.exibirErro("Não foi possível conectar ao banco de dados para listar pedidos de processo.");
                return;
            }

            ProcessoDAO processoDAO = new ProcessoDAO(conn);
            List<ListaProcessoAdvogado> resultados = processoDAO.listarPedidosProcessos(idAdvogadoLogado, idFiltro, nomeFiltro, dataSolicitacaoFiltro);
            listaPedidos.setAll(resultados);

        } catch (SQLException e) {
            System.out.println("Erro SQL ao carregar pedidos de processo: " + e.getMessage());
            e.printStackTrace();
            MensagemUtil.exibirErro("Ocorreu um erro ao carregar os pedidos de processo.");
        } catch (Exception e) {
            System.err.println("Erro inesperado ao carregar pedidos de processo: " + e.getMessage());
            e.printStackTrace();
            MensagemUtil.exibirErro("Ocorreu um erro inesperado ao carregar os pedidos de processo.");
        } finally {
            try {
                if (conn != null)
                    conn.close();
            } catch (SQLException closeEx) {
                System.err.println("Erro ao fechar conexao: " + closeEx.getMessage());
                closeEx.printStackTrace();
            }
        }
    }

    @FXML
    void buscarProcesso(ActionEvent event) {
        Integer idFiltro = null;
        String nomeFiltro = campoNome.getText();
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
        carregarPedidosProcessos(idFiltro, nomeFiltro, dataSolicitacaoFiltro);
    }

    @FXML
    void limparFiltro(ActionEvent event) {
        campoId.clear();
        campoNome.clear();
        dataPickerSolicitacao.setValue(null);
        carregarPedidosProcessos(null, null, null);
    }

    @FXML
    void aceitarProcesso(ActionEvent event) {
        ListaProcessoAdvogado processoSelecionado = tabelaPedidosProcessos.getSelectionModel().getSelectedItem();

        if (processoSelecionado == null) {
            MensagemUtil.exibirAviso("Por favor, selecione um processo para aceitar.");
            return;
        }

        if (!processoSelecionado.getStatus().equals("solicitado")
                && !processoSelecionado.getStatus().equals("em analise")) {
            MensagemUtil.exibirAviso("Somente processos com status 'solicitado' ou 'em analise' podem ser aceitos.");
            return;
        }

        Connection conn = null;

            try {
                conn = ConexaoBD.conectar();
                if (conn == null) {
                    MensagemUtil.exibirErro("Não foi possível conectar ao banco de dados para aceitar o processo.");
                    return;
                }

                ProcessoDAO processoDAO = new ProcessoDAO(conn);

                Processo processoAtualizar = processoDAO.buscarProcessoPorId(processoSelecionado.getId());

                if (processoAtualizar != null) {
                    processoAtualizar.setStatus("aceito");
                    processoAtualizar.setAdvogadoId(idAdvogadoLogado);
                    processoAtualizar.setNomeAdvogadoHistorico(nomeAdvogadoLogado);

                    boolean atualizado = processoDAO.atualizarProcesso(processoAtualizar);

                    if (atualizado) {
                        MensagemUtil.exibirSucesso("Processo ID " + processoSelecionado.getId() + " foi aceito com sucesso!");
                        carregarPedidosProcessos(null, null, null);
                    }else{
                        MensagemUtil.exibirErro("Falha ao aceitar o processo. Tente novamente.");
                    }
                }else {
                    MensagemUtil.exibirErro("Processo selecionado não encontrado no banco de dados.");
                }
            } catch (SQLException e) {
                System.err.println("Erro SQL ao aceitar processo: " + e.getMessage());
                e.printStackTrace();
                MensagemUtil.exibirErro("Ocorreu um erro ao aceitar o processo.");
            }catch (Exception e) {
                System.err.println("Erro inesperado ao aceitar processo: " + e.getMessage());
                e.printStackTrace();
                MensagemUtil.exibirErro("Ocorreu um erro inesperado ao aceitar o processo.");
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
    void negarProcesso(ActionEvent event) {
        ListaProcessoAdvogado processoSelecionado = tabelaPedidosProcessos.getSelectionModel().getSelectedItem();
    
        if(processoSelecionado == null){
            MensagemUtil.exibirAviso("Por favor, selecione um processo para negar.");
            return;
        }

        if(!processoSelecionado.getStatus().equals("solicitado") && !processoSelecionado.getStatus().equals("em analise")){
            MensagemUtil.exibirAviso("Somente processos ativos podem ser negados/cancelados.");
            return;
        }

        Connection conn = null;
        try {
            conn = ConexaoBD.conectar();
            if (conn == null) {
                MensagemUtil.exibirErro("Não foi possível conectar ao banco de dados para negar o processo.");
                return;
            }

            ProcessoDAO processoDAO = new ProcessoDAO(conn);

            boolean rejeitado = processoDAO.rejeitarProcessoAdvogado(processoSelecionado.getId(), idAdvogadoLogado);

            if(rejeitado){
                MensagemUtil.exibirSucesso("Processo ID " + processoSelecionado.getId() + " foi rejeitado e não aparecerá mais para você");
                carregarPedidosProcessos(null, null, null);
            }else{
                MensagemUtil.exibirErro("Falha ao registrar a rejeição do processo. Tente novamente.");
            } 
        }catch (SQLException e) {
            System.err.println("Erro SQL ao negar processo: " + e.getMessage());
            e.printStackTrace();
            MensagemUtil.exibirErro("Ocorreu um erro ao negar o processo.");
        }catch (Exception e) {
            System.err.println("Erro inesperado ao negar processo: " + e.getMessage());
            e.printStackTrace();
            MensagemUtil.exibirErro("Ocorreu um erro inesperado ao negar o processo.");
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
    void voltarTela(ActionEvent event) {
        try {
            FXMLLoader loader = new FXMLLoader(getClass().getResource("/view/TelaFuncionalidadeAdvogado.fxml"));
            Parent root = loader.load();
        
            TelaFuncionalidadeAdvogado controller = loader.getController();
            if(controller != null){
                controller.setUsuarioLogado(this.idAdvogadoLogado, this.nomeAdvogadoLogado);
            }

            Stage stage = (Stage) ((Node) event.getSource()).getScene().getWindow();
            stage.setScene(new Scene(root));
            stage.show();
        } catch (Exception e) {
            e.printStackTrace();
            MensagemUtil.exibirErro("Não foi possível voltar à tela de funcionalidades.");
        }
        
    }

}
