package controller;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;

import DAO.ConexaoBD;
import javafx.event.ActionEvent;
import javafx.fxml.FXML;
import javafx.scene.control.Button;
import javafx.scene.control.PasswordField;
import javafx.scene.control.TextField;

public class TelaLoginCliente {

    @FXML
    private Button botaoCadastrarCliente;

    @FXML
    private Button botaoLimparCliente;

    @FXML
    private Button botaoLogarCliente;

    @FXML
    private Button botaoVoltarCliente;

    @FXML
    private PasswordField campoSenhaCliente;

    @FXML
    private TextField campoUsuarioCliente;

    @FXML
    void chamarTelaCadastrarCliente(ActionEvent event) {
        try {
            javafx.scene.Parent root = javafx.fxml.FXMLLoader.load(getClass().getResource("/view/TelaCadastroCliente.fxml"));
            javafx.stage.Stage stage = (javafx.stage.Stage) ((javafx.scene.Node) event.getSource()).getScene().getWindow();
            stage.setScene(new javafx.scene.Scene(root));
            stage.show();
        } catch (Exception e) {
            e.printStackTrace();
        }
    }

    @FXML
    void limparCliente(ActionEvent event) {
        campoSenhaCliente.clear();
        campoUsuarioCliente.clear();
    }

    @FXML
    void logarCliente(ActionEvent event) {
        String usuario = campoUsuarioCliente.getText();
        String senha = campoSenhaCliente.getText();

        try {
            Connection conn = ConexaoBD.conectar();
            String sql = "SELECT * FROM usuarios WHERE nome_usuario = ? AND senha = ? AND tipo = 'cliente'";

            PreparedStatement stmt = conn.prepareStatement(sql);
            stmt.setString(1, usuario);
            stmt.setString(2, senha);

            ResultSet rs = stmt.executeQuery();

            if(rs.next()){
                System.out.println("Login de cliente realizado com sucesso!");
                // Aqui você pode abrir a tela de administração
            }else{
                System.out.println("Usuário ou senha incorretos ou não é um cliente.");
            }

            rs.close();
            stmt.close();
            conn.close();
        } catch (Exception e) {
            e.printStackTrace();
            System.out.println("Erro ao tentar logar");
        }
    }

    @FXML
    void voltarCliente(ActionEvent event) {
        try {
            javafx.scene.Parent root = javafx.fxml.FXMLLoader.load(getClass().getResource("/view/TipoUsuario.fxml"));
            javafx.stage.Stage stage = (javafx.stage.Stage)((javafx.scene.Node) event.getSource()).getScene().getWindow();
            stage.setScene(new javafx.scene.Scene(root));
        } catch (Exception e) {
            e.printStackTrace();
        }
    }



}
