package controller;

import java.sql.Connection;
import java.sql.SQLException;
import java.time.LocalDate;

import DAO.ConexaoBD;
import DAO.ProcessoDAO;
import javafx.event.ActionEvent;
import javafx.fxml.FXML;
import javafx.fxml.FXMLLoader;
import javafx.scene.Node;
import javafx.scene.Parent;
import javafx.scene.Scene;
import javafx.scene.control.Button;
import javafx.scene.control.TextArea;
import javafx.stage.Stage;
import model.Processo;
import model.Enums.Status;
import model.Util.MensagemUtil;

public class TelaSolicitacaoProcesso {

    @FXML
    private Button botaoEnviar;

    @FXML
    private Button botaoLimpar;

    @FXML
    private Button botaoVoltar;

    @FXML
    private TextArea textAreaDescricao;

    private int idClienteLogado;
    private String nomeClienteLogado;

    public void setDadosClienteLogado(int idCliente, String nomeCliente){
        this.idClienteLogado = idCliente;
        this.nomeClienteLogado = nomeCliente;
    }

    @FXML
    void enviarProcesso(ActionEvent event) {
        String descricao = textAreaDescricao.getText();

        if(descricao.isEmpty() || descricao.trim().isEmpty()){
            MensagemUtil.exibirAviso("Por favor, digite a descricao do processo.");
            return;
        }

        Connection conn = null;
        try {
            conn = ConexaoBD.conectar();
            if(conn == null){
                MensagemUtil.exibirErro("Não foi possível conectar ao banco de dados.");
                return;
            }

            ProcessoDAO processoDAO = new ProcessoDAO(conn);

            Processo novoProcesso = new Processo(idClienteLogado, null, nomeClienteLogado, null, Status.Solicitado, descricao, LocalDate.now(), null);
            
            int processoId = processoDAO.inserirProcesso(novoProcesso);

            if (processoId != -1) {
                MensagemUtil.exibirSucesso("Solicitação de processo enviada com sucesso! ID: " + processoId);
                limparProcesso(event);
            }else{
                MensagemUtil.exibirErro("Falha ao enviar a solicitação do processo.");
            }
        
        } catch (SQLException e) {
            System.err.println("Erro SQL ao enviar processo: " + e.getMessage());
            e.printStackTrace();
            MensagemUtil.exibirErro("Ocorreu um erro ao enviar a solicitacao");
        } catch (Exception e){
            System.err.println("Erro inesperado ao enviar processo: " + e.getMessage());
            e.printStackTrace();
            MensagemUtil.exibirErro("Ocorreu um erro inesperado ao enviar a solicitação.");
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
    void limparProcesso(ActionEvent event) {
        textAreaDescricao.clear();
    }

    @FXML
    void voltarTela(ActionEvent event) {
        try {
            FXMLLoader loader = new FXMLLoader(getClass().getResource("/view/TelaFuncionalidadeCliente.fxml"));
            Parent root = loader.load();

            TelaFuncionalidadeCliente controller = loader.getController();
            if(controller != null){
                controller.setUsuarioLogado(this.idClienteLogado, this.nomeClienteLogado);
            }

            Stage stage = (Stage) ((Node) event.getSource()).getScene().getWindow();
            stage.setScene(new Scene(root));
            stage.setResizable(false);
            stage.show();
        } catch (Exception e) {
            e.printStackTrace();
            MensagemUtil.exibirErro("Nao foi possivel voltar a tela anterior");
        }
    }

}

