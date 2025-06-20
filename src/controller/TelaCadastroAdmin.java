package controller;

import java.sql.Connection;
import java.sql.SQLException;

import DAO.ConexaoBD;
import DAO.UsuarioDAO;
import javafx.event.ActionEvent;
import javafx.fxml.FXML;
import model.Usuario;
import model.Util.MensagemUtil;
import javafx.scene.control.Button;
import javafx.scene.control.PasswordField;
import javafx.scene.control.TextField;

public class TelaCadastroAdmin {

    @FXML
    private Button boataoCadastrar;

    @FXML
    private Button botaoLimpar;

    @FXML
    private Button botaoVoltar;

    @FXML
    private TextField campoEndereco;

    @FXML
    private TextField campoIdade;

    @FXML
    private TextField campoNome;

    @FXML
    private TextField campoNomeUsuario;

    @FXML
    private PasswordField campoSenha;

    @FXML
    private TextField campoTelefone;

    @FXML
    void cadastrarAdmin(ActionEvent event) {
        String nome = campoNome.getText();
        String idadeTexto = campoIdade.getText();
        String endereco = campoEndereco.getText();
        String telefone = campoTelefone.getText();
        String nomeUsuario = campoNomeUsuario.getText();
        String senha = campoSenha.getText();

        if (nome.isEmpty() || idadeTexto.isEmpty() || endereco.isEmpty() ||
                telefone.isEmpty() || nomeUsuario.isEmpty() || senha.isEmpty()) {

            MensagemUtil.exibirAviso("Por favor, preencha todos os campos");
            return;
        }

        int idade;

        try {
            idade = Integer.parseInt(idadeTexto);
            if (idade <= 0) {
                MensagemUtil.exibirAviso("A idade deve ser um número positivo.");
                return;
            }
            if (idade < 18) {
                MensagemUtil.exibirAviso("Administradores devem ter mais de 18 anos.");
                return;
            }
        } catch (NumberFormatException e) {
            MensagemUtil.exibirAviso("Por favor, insira um número válido para a idade.");
            return;
        }

        Connection conn = null;
        try {
            conn = ConexaoBD.conectar();
            if (conn == null) {
                MensagemUtil.exibirErro("Não foi possível conectar ao banco de dados.");
                return;
            }

            UsuarioDAO usuarioDAO = new UsuarioDAO(conn);
            Usuario novoAdmin = new Usuario(nome, telefone, endereco, idade, nomeUsuario, senha, "admin");

            int usuarioId = usuarioDAO.inserirUsuario(novoAdmin);
            if (usuarioId != -1) {
                MensagemUtil.exibirInfo("Administrador cadastrado com sucesso!");
                limparCadastro(event);
            } else {
                MensagemUtil.exibirErro("Falha ao cadastrar administrador. O nome de usuário pode já existir.");
            }

        } catch (SQLException e) {
            System.err.println("Erro de banco de dados ao cadastrar administrador: " + e.getMessage());
            e.printStackTrace();
            MensagemUtil.exibirErro("Ocorreu um erro ao cadastrar. Tente novamente.");
        }catch(Exception e){
            System.err.println("Erro inesperado ao cadastrar administrador: " + e.getMessage());
            e.printStackTrace();
            MensagemUtil.exibirErro("Ocorreu um erro inesperado. Tente novamente.");
        } finally {
            try {
                if (conn != null) {
                    conn.close();
                }
            } catch (SQLException closeEx) {
                System.err.println("Erro ao fechar conexão: " + closeEx.getMessage());
                closeEx.printStackTrace();
            }
    }

    }

    @FXML
    void limparCadastro(ActionEvent event) {
        campoNomeUsuario.clear();
        campoNome.clear();
        campoIdade.clear();
        campoEndereco.clear();
        campoTelefone.clear();
        campoSenha.clear();
    }

    @FXML
    void voltarTela(ActionEvent event) {
        try {
            javafx.scene.Parent root = javafx.fxml.FXMLLoader.load(getClass().getResource("/view/TelaAdministracao.fxml"));
            javafx.stage.Stage stage = (javafx.stage.Stage) ((javafx.scene.Node) event.getSource()).getScene().getWindow();
            stage.setScene(new javafx.scene.Scene(root));
            stage.setResizable(false);
        } catch (Exception e) {
            e.printStackTrace();
        }
    }

}
