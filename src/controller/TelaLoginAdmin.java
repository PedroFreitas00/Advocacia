package controller;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;

import DAO.ConexaoBD;
import javafx.event.ActionEvent;
import javafx.fxml.FXML;
import javafx.fxml.FXMLLoader;
import javafx.scene.control.Button;
import javafx.scene.control.PasswordField;
import javafx.scene.control.TextField;

public class TelaLoginAdmin {

    @FXML
    private TextField campoUsuarioAdmin;

    @FXML
    private Button botaoLimparAdmin;

    @FXML
    private Button botaoLogarAdmin;

    @FXML
    private Button botaoVoltarAdmin;

    @FXML
    private PasswordField campoSenhaAdmin;

    @FXML
    void limparAdmin(ActionEvent event) {
        campoUsuarioAdmin.clear();
        campoSenhaAdmin.clear();
    }

    @FXML
    void logarAdmin(ActionEvent event) {

        String usuario = campoUsuarioAdmin.getText();
        String senha = campoSenhaAdmin.getText();

        try {
            Connection conn = ConexaoBD.conectar();
            String sql = "SELECT * FROM usuarios WHERE nome_usuario = ? AND senha = ? AND tipo = 'admin'";
            PreparedStatement stmt = conn.prepareStatement(sql);
            stmt.setString(1, usuario);
            stmt.setString(2, senha);

            ResultSet rs = stmt.executeQuery();

            if (rs.next()) {
                System.out.println("Login de administrador realizado com sucesso!");
                
                javafx.fxml.FXMLLoader loader = new javafx.fxml.FXMLLoader(getClass().getResource("/view/TelaAdministracao.fxml"));
                javafx.scene.Parent root = loader.load();

                javafx.stage.Stage stage = (javafx.stage.Stage) ((javafx.scene.Node) event.getSource()).getScene().getWindow();
                stage.setScene(new javafx.scene.Scene(root));
                stage.show();
                
            } else {
                System.out.println("Usuário ou senha incorretos ou não é um administrador.");
            }

            rs.close();
            stmt.close();
            conn.close();

        } catch (SQLException e) {
            e.printStackTrace();
            System.out.println("Erro ao tentar logar.");
        }catch (Exception e) {
            e.printStackTrace();
            System.out.println("Erro ao carregar a tela de administração.");
        }
    }

    @FXML
    void voltarAdmin(ActionEvent event) {
        try {
            javafx.scene.Parent root = javafx.fxml.FXMLLoader.load(getClass().getResource("/view/TipoUsuario.fxml"));
            javafx.stage.Stage stage = (javafx.stage.Stage)((javafx.scene.Node) event.getSource()).getScene().getWindow();
            stage.setScene(new javafx.scene.Scene(root));
        } catch (Exception e) {
            e.printStackTrace();
        }
    }

}
