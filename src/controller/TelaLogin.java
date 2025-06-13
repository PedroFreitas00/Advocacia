package controller;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;

import DAO.ConexaoBD;
import Util.HashUtil;
import javafx.application.Application;
import javafx.event.ActionEvent;
import javafx.fxml.FXML;
import javafx.fxml.FXMLLoader;
import javafx.scene.Node;
import javafx.scene.Parent;
import javafx.scene.Scene;
import javafx.scene.control.Alert;
import javafx.scene.control.Button;
import javafx.scene.control.PasswordField;
import javafx.scene.control.TextField;
import javafx.stage.Stage;

public class TelaLogin extends Application {

    @FXML
    private Button botaoCadastrar;

    @FXML
    private Button botaoLogar;

    @FXML
    private PasswordField campoSenha;

    @FXML
    private TextField campoUsuario;

    @Override
    public void start(Stage primaryStage) {
        try {
            FXMLLoader loader = new FXMLLoader(getClass().getResource("/view/TelaLogin.fxml"));
            Scene scene = new Scene(loader.load());
            primaryStage.setTitle("Sistema de Advocacia - Login");
            primaryStage.setScene(scene);
            primaryStage.show();
        } catch (Exception e) {
            e.printStackTrace();
            System.err.println("Erro ao iniciar a tela de login: " + e.getMessage());
        }
    }

    public static void main(String[] args) {
        criarAdminPadrao();
        launch(args);
    }

    @FXML
    void cadastrar(ActionEvent event) {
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
    void logar(ActionEvent event) {
        String nomeUsuario = campoUsuario.getText();
        String senha = campoSenha.getText();

        if (nomeUsuario.isEmpty() || senha.isEmpty()) {
            showAlert(Alert.AlertType.WARNING, "Campos Vazios", "Por favor, preencha todos os campos");
            return;
        }

        Connection conn = null;
        PreparedStatement stmt = null;
        ResultSet rs = null;

        try {
            conn = ConexaoBD.conectar();
            if (conn == null) {
                showAlert(Alert.AlertType.ERROR, "Erro de conexao", "Nao foi possivel conectar ao banco de dados");
                return;
            }

            String senhaMD5 = HashUtil.gerarMD5(senha);

            String sql = "SELECT id, nome, telefone, endereco, idade, nome_usuario, senha, tipo FROM usuarios WHERE nome_usuario = ? AND senha = ?";

            stmt = conn.prepareStatement(sql);
            stmt.setString(1, nomeUsuario);
            stmt.setString(2, senhaMD5);

            rs = stmt.executeQuery();

            if (rs.next()) {
                String tipoUsuario = rs.getString("tipo");
                System.out.println("Login realizado com sucesso! Tipo de usuario: " + tipoUsuario);

                String fxmlPath = "";
                switch ((tipoUsuario)) {
                    case "cliente":
                        fxmlPath = "/view/TelaFuncionalidadeCliente.fxml";
                        break;
                    case "advogado":
                        fxmlPath = "/view/TelaFuncionalidadeAdvogado.fxml";
                        break;
                    case "admin":
                        fxmlPath = "/view/TelaAdministracao.fxml";
                        break;
                    default:
                        showAlert(Alert.AlertType.ERROR, "Erro de Login", "Tipo de usuario desconhecido");
                        return;
                }
                Parent root = FXMLLoader.load(getClass().getResource(fxmlPath));
                Stage stage = (Stage) ((Node) event.getSource()).getScene().getWindow();
                stage.setScene(new Scene(root));
                stage.show();
            } else {
                showAlert(Alert.AlertType.ERROR, "Erro de Login", "Usuario ou senha incorretos");
            }

        } catch (SQLException e) {
            System.err.println("Erro de banco ao tentar logar: " + e.getMessage());
            e.printStackTrace();
            showAlert(Alert.AlertType.ERROR, "Erro de Banco de Dados",
                    "Ocorreu um erro ao tentar logar. Tente novamente.");
        } catch (Exception e) {
            System.err.println("Erro inesperado ao carregar tela de funcionalidade: " + e.getMessage());
            e.printStackTrace();
            showAlert(Alert.AlertType.ERROR, "Erro de Navegação", "Não foi possível carregar a próxima tela.");
        } finally {
            try {
                if (rs != null)
                    rs.close();
                if (stmt != null)
                    stmt.close();
                if (conn != null)
                    conn.close();
            } catch (SQLException e) {
                System.err.println("Erro ao fechar recursos do banco: " + e.getMessage());
                e.printStackTrace();
            }
        }
    }

    public static void criarAdminPadrao() {
        Connection conn = null;
        PreparedStatement checkStmt = null;
        ResultSet rs = null;
        PreparedStatement insertStmt = null;

        try {
            conn = ConexaoBD.conectar();
            if (conn == null) {
                System.err.println("Não foi possível conectar ao banco para criar admin padrão.");
                return;
            }

            String verificaSQL = "SELECT nome_usuario FROM usuarios WHERE nome_usuario = 'admin'";
            checkStmt = conn.prepareStatement(verificaSQL);
            rs = checkStmt.executeQuery();

            if (!rs.next()) { 
                String senhaAdmin = "admin123";
                String senhaMD5 = HashUtil.gerarMD5(senhaAdmin);

                
                String insertSQL = "INSERT INTO usuarios (nome, telefone, endereco, idade, nome_usuario, senha, tipo) VALUES (?, ?, ?, ?, ?, ?, ?)";
                insertStmt = conn.prepareStatement(insertSQL);
                
                insertStmt.setString(1, "Administrador Padrao");
                insertStmt.setString(2, "999999999");
                insertStmt.setString(3, "Rua do Admin, 123");
                insertStmt.setInt(4, 30);
                insertStmt.setString(5, "admin");
                insertStmt.setString(6, senhaMD5);
                insertStmt.setString(7, "admin");

                insertStmt.executeUpdate();
                System.out.println("Admin padrão criado com sucesso!");
            } else {
                System.out.println("Admin padrão já existe.");
            }

        } catch (SQLException e) {
            System.err.println("Erro de banco de dados ao criar admin padrão: " + e.getMessage());
            e.printStackTrace();
        } catch (Exception e) {
            System.err.println("Erro inesperado ao criar admin padrão: " + e.getMessage());
            e.printStackTrace();
        } finally {

            try {
                if (rs != null) rs.close();
                if (checkStmt != null) checkStmt.close();
                if (insertStmt != null) insertStmt.close();
                if (conn != null) conn.close(); 
            } catch (SQLException e) {
                System.err.println("Erro ao fechar recursos na criação do admin: " + e.getMessage());
                e.printStackTrace();
            }
        }
    }

    private void showAlert(Alert.AlertType type, String title, String message) {
        Alert alert = new Alert(type);
        alert.setTitle(title);
        alert.setHeaderText(null);
        alert.setContentText(message);
        alert.showAndWait();
    }
}
