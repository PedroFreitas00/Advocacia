package controller;

import Util.MensagemUtil;
import javafx.event.ActionEvent;
import javafx.fxml.FXML;
import javafx.fxml.FXMLLoader;
import javafx.scene.Node;
import javafx.scene.Parent;
import javafx.scene.Scene;
import javafx.scene.control.Button;
import javafx.stage.Stage;


public class TelaFuncionalidadeAdvogado {

    @FXML
    private Button botaoEditarCadastro;

    @FXML
    private Button botaoListaProcessos;

    @FXML
    private Button botaoPedidoProcessos;

    @FXML
    private Button botaoVoltar;

    private int idUsuarioLogado;
    private String nomeUsuarioLogado;

    public void setUsuarioLogado(int idUsuario, String nomeUsuario) {
        this.idUsuarioLogado = idUsuario;
        this.nomeUsuarioLogado = nomeUsuario;
    }

    @FXML
    void editarCadastro(ActionEvent event) {
        try {
            FXMLLoader loader = new FXMLLoader(getClass().getResource("/view/TelaEdicaoAdvogado.fxml"));
            Parent root = loader.load();

            TelaEdicaoAdvogado controller = loader.getController();
            if (controller != null) {
                controller.setUsuarioLogado(this.idUsuarioLogado);
            }

            Stage stage = (Stage) ((Node) event.getSource()).getScene().getWindow();
            stage.setScene(new Scene(root));
            stage.show();
        } catch (Exception e) {
            e.printStackTrace();
            MensagemUtil.exibirErro("Não foi possível carregar a tela de edição de perfil do advogado.");
        }
    }

    @FXML
    void verListaProcessos(ActionEvent event) {

    }

    @FXML
    void verPedidoProcessos(ActionEvent event) {
        try {
            FXMLLoader loader = new FXMLLoader(getClass().getResource("/view/TelaListaProcessoAdvogado.fxml"));
            Parent root = loader.load();
            
            TelaListaProcessoAdvogado controller = loader.getController();
            if (controller != null) {
                controller.setDadosAdvogadoLogado(this.idUsuarioLogado, this.nomeUsuarioLogado);
            }

            Stage stage = (Stage) ((Node) event.getSource()).getScene().getWindow();
            stage.setScene(new Scene(root));
            stage.show();
        } catch (Exception e) {
            e.printStackTrace();
            MensagemUtil.exibirErro("Não foi possível carregar a tela de pedidos de processos.");
        }
    }

    @FXML
    void voltarTela(ActionEvent event) {
        try {
            Parent root = FXMLLoader.load(getClass().getResource("/view/TelaLogin.fxml"));
            Stage stage = (Stage) ((Node) event.getSource()).getScene().getWindow();
            stage.setScene(new Scene(root));
            stage.show();
        } catch (Exception e) {
            e.printStackTrace();
            MensagemUtil.exibirErro("Não foi possível voltar à tela de login.");

        }
    }
}
