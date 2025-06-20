package controller;

import javafx.event.ActionEvent;
import javafx.fxml.FXML;
import javafx.fxml.FXMLLoader;
import javafx.scene.Node;
import javafx.scene.Parent;
import javafx.scene.Scene;
import javafx.scene.control.Button;
import javafx.stage.Stage;
import model.Util.MensagemUtil;

public class TelaFuncionalidadeCliente {

    @FXML
    private Button botaoEncerrarProcesso;

    @FXML
    private Button botaoSolicitarProcesso;

    @FXML
    private Button botaoVisualizarProcesso;

    @FXML
    private Button botaoVoltar;

    private int idUsuarioLogado;
    private String nomeUsuarioLogado;

    public void setUsuarioLogado(int idUsuario, String nomeUsuario){
        this.idUsuarioLogado = idUsuario;
        this.nomeUsuarioLogado = nomeUsuario;
    }

    @FXML
    void encerrarProcesso(ActionEvent event) {
        try {
            FXMLLoader loader = new FXMLLoader(getClass().getResource("/view/TelaListaEncerrarProcesso.fxml"));
            Parent root = loader.load();

            TelaListaEncerrarProcesso controller = loader.getController();
            if(controller != null){
                controller.setDadosClienteLogado(this.idUsuarioLogado, this.nomeUsuarioLogado);
            }
            Stage stage = (Stage) ((Node) event.getSource()).getScene().getWindow();
            stage.setScene(new Scene(root));
            stage.setResizable(false);
            stage.show();
        } catch (Exception e) {
            e.printStackTrace();
            MensagemUtil.exibirErro("Nao foi possivel carregar a tela de solicitacao de processo");
        }
    }

    @FXML
    void solicitarProcesso(ActionEvent event) {
        
        try {
            FXMLLoader loader = new FXMLLoader(getClass().getResource("/view/TelaSolicitacaoProcesso.fxml"));
            Parent root = loader.load();

            TelaSolicitacaoProcesso controller = loader.getController();
            if(controller != null){
                controller.setDadosClienteLogado(this.idUsuarioLogado, this.nomeUsuarioLogado);
            }
            Stage stage = (Stage) ((Node) event.getSource()).getScene().getWindow();
            stage.setScene(new Scene(root));
            stage.setResizable(false);
            stage.show();
        } catch (Exception e) {
            e.printStackTrace();
            MensagemUtil.exibirErro("Nao foi possivel carregar a tela de solicitacao de processo");
        }
    }

    @FXML
    void visualizarProcesso(ActionEvent event) {
        try {
            FXMLLoader loader = new FXMLLoader(getClass().getResource("/view/TelaListaProcessoCliente.fxml"));
            Parent root = loader.load();

            TelaListaProcessoCliente controller = loader.getController();
            if(controller != null){
                controller.setDadosClienteLogado(this.idUsuarioLogado, this.nomeUsuarioLogado);
            }
            Stage stage = (Stage) ((Node) event.getSource()).getScene().getWindow();
            stage.setScene(new Scene(root));
            stage.setResizable(false);
            stage.show();
        } catch (Exception e) {
            e.printStackTrace();
            MensagemUtil.exibirErro("Nao foi possivel carregar a tela de solicitacao de processo");
        }
    }

    @FXML
    void editarCadastro(ActionEvent event) {
        try {
            FXMLLoader loader = new FXMLLoader(getClass().getResource("/view/TelaEdicaoCliente.fxml"));
            Parent root = loader.load();
            
            TelaEdicaoCliente controller = loader.getController(); 
            if (controller != null) {
                controller.setUsuarioLogado(this.idUsuarioLogado);
            }

            Stage stage = (Stage) ((Node) event.getSource()).getScene().getWindow();
            stage.setScene(new Scene(root));
            stage.setResizable(false);
            stage.show();
        } catch (Exception e) {
            e.printStackTrace();
            MensagemUtil.exibirErro("Não foi possível carregar a tela de edição de perfil.");
        }
    }

    @FXML
    void voltarLoginCliente(ActionEvent event) {
        try {
            Parent root = FXMLLoader.load(getClass().getResource("/view/TelaLogin.fxml"));
            Stage stage = (Stage) ((Node) event.getSource()).getScene().getWindow();
            stage.setScene(new Scene(root));
            stage.setResizable(false);
            stage.show();
        } catch (Exception e) {
            e.printStackTrace();
            MensagemUtil.exibirErro("Não foi possível voltar à tela de login.");

        }
        
    }

}
