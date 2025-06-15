package controller;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;

import DAO.AdminDAO;
import DAO.ConexaoBD;
import Util.HashUtil;
import Util.MensagemUtil;
import javafx.application.Application;
import javafx.event.ActionEvent;
import javafx.fxml.FXML;
import javafx.fxml.FXMLLoader;
import javafx.scene.Node;
import javafx.scene.Parent;
import javafx.scene.Scene;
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
        AdminDAO.criarAdminPadrao();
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
            MensagemUtil.exibirAviso("Por favor, preencha todos os campos");
            return;
        }

        Connection conn = null;
        PreparedStatement stmt = null;
        ResultSet rs = null;

        try {
            conn = ConexaoBD.conectar();
            if (conn == null) {
                MensagemUtil.exibirErro("Nao foi possivel conectar ao banco de dados");
                return;
            }

            String senhaHashed = HashUtil.gerarMD5(senha);

            String sql = "SELECT id, nome, telefone, endereco, idade, nome_usuario, senha, tipo FROM usuarios WHERE nome_usuario = ? AND senha = ?";

            stmt = conn.prepareStatement(sql);
            stmt.setString(1, nomeUsuario);
            stmt.setString(2, senhaHashed);

            rs = stmt.executeQuery();

            if (rs.next()) {
                int idUsuarioLogado = rs.getInt("id");
                String tipoUsuario = rs.getString("tipo");
                System.out.println("Login realizado com sucesso! Tipo de usuario: " + tipoUsuario);

                String fxmlPath = "";
                FXMLLoader loader = null;
                switch ((tipoUsuario)) {
                    case "cliente":
                        fxmlPath = "/view/TelaFuncionalidadeCliente.fxml";
                        loader = new FXMLLoader(getClass().getResource(fxmlPath));
                        Parent rootCliente = loader.load();
                        TelaFuncionalidadeCliente clienteController = loader.getController();
                        if (clienteController != null) {
                            clienteController.setUsuarioLogado(idUsuarioLogado);
                        }
                        Stage stageCliente = (Stage) ((Node) event.getSource()).getScene().getWindow();
                        stageCliente.setScene(new Scene(rootCliente));
                        stageCliente.show();
                        break;
                    case "advogado":
                        fxmlPath = "/view/TelaFuncionalidadeAdvogado.fxml";
                        loader = new FXMLLoader(getClass().getResource(fxmlPath));
                        Parent rootAdvogado = loader.load();
                        TelaFuncionalidadeAdvogado advogadoController = loader.getController();
                        if (advogadoController != null) {
                            advogadoController.setUsuarioLogado(idUsuarioLogado);
                        }
                        Stage stageAdvogado = (Stage) ((Node) event.getSource()).getScene().getWindow();
                        stageAdvogado.setScene(new Scene(rootAdvogado));
                        stageAdvogado.show();
                        break;
                    case "admin":
                        fxmlPath = "/view/TelaAdministracao.fxml";
                        loader = new FXMLLoader(getClass().getResource(fxmlPath));
                        Parent rootAdmin = loader.load();
                        Stage stageAdmin = (Stage) ((Node) event.getSource()).getScene().getWindow();
                        stageAdmin.setScene(new Scene(rootAdmin));
                        stageAdmin.show();
                        break;
                    default:
                        MensagemUtil.exibirErro("Tipo de usuario desconhecido");
                        return;
                }
            } else {
                MensagemUtil.exibirErro("Usuario ou senha incorretos");
            }

        } catch (SQLException e) {
            System.err.println("Erro de banco ao tentar logar: " + e.getMessage());
            e.printStackTrace();
            MensagemUtil.exibirErro("Ocorreu um erro ao tentar logar. Tente novamente.");
        } catch (Exception e) {
            System.err.println("Erro inesperado ao carregar tela de funcionalidade: " + e.getMessage());
            e.printStackTrace();
            MensagemUtil.exibirErro("Não foi possível carregar a próxima tela.");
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

}
