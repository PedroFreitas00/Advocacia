package controller;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;

import DAO.ClienteDAO;
import DAO.ConexaoBD;
import DAO.UsuarioDAO;
import javafx.event.ActionEvent;
import javafx.fxml.FXML;
import javafx.scene.control.Alert;
import javafx.scene.control.Alert.AlertType;
import model.Cliente;
import model.Usuario;
import javafx.scene.control.Button;
import javafx.scene.control.PasswordField;
import javafx.scene.control.TextField;

public class TelaCadastroCliente {

    @FXML
    private Button botaoCadastrar;

    @FXML
    private Button botaoLimpar;

    @FXML
    private Button botaoVoltar;

    @FXML
    private TextField campoEndereco;

    @FXML
    private TextField campoIdade;

    @FXML
    private TextField campoNomeCliente;

    @FXML
    private PasswordField campoSenha;

    @FXML
    private TextField campoNomeUsuario;

    @FXML
    private TextField campoTelefone;

    @FXML
    void cadastrarCliente(ActionEvent event) {
        String nome = campoNomeCliente.getText();
        String idadeTexto = campoIdade.getText();
        String endereco = campoEndereco.getText();
        String telefone = campoTelefone.getText();
        String nomeUsuario = campoNomeUsuario.getText();
        String senha = campoSenha.getText();
        
        

        if (nomeUsuario.isEmpty() || nome.isEmpty() || idadeTexto.isEmpty() ||
                endereco.isEmpty() || telefone.isEmpty() || senha.isEmpty()) {

            Alert alert = new Alert(AlertType.WARNING);
            alert.setTitle("Campos obrigatórios");
            alert.setHeaderText(null);
            alert.setContentText("Por favor, preencha todos os campos.");
            alert.showAndWait();
            return;
        }

        int idade;
        try {
            idade = Integer.parseInt(idadeTexto);
            if (idade <= 0) {
                showAlert(AlertType.WARNING, "Idade Inválida", "A idade deve ser um número positivo.");
                return;
            }
            if (idade < 18) {
                showAlert(AlertType.WARNING, "Menor de Idade", "Você deve ter mais de 18 anos");
                return;
            }
        } catch (NumberFormatException e) {
            showAlert(AlertType.WARNING, "Idade Inválida", "Por favor, insira um número válido para a idade.");
            return;
        }

        Connection conn = null;

        try {

            conn = ConexaoBD.conectar();

            if(conn == null){
                showAlert(AlertType.ERROR, "Erro de conexao", "Não foi possível conectar ao banco de dados.");
                return;
            }

            UsuarioDAO usuarioDAO = new UsuarioDAO(conn);
            ClienteDAO clienteDAO = new ClienteDAO(conn);

            Usuario novoUsuario = new Usuario(idade, nome, endereco, telefone, idade, nomeUsuario, senha, "cliente");

            int usuarioId = usuarioDAO.inserirUsuario(novoUsuario);

            if(usuarioId != -1){
                Cliente novoCliente = new Cliente(usuarioId);
                boolean clienteInserido = clienteDAO.inserirCliente(novoCliente);
            
                if(clienteInserido){
                    showAlert(AlertType.INFORMATION, "Sucesso", "Cadastro realizado com sucesso!");
                    limparCadastro(event);
                }else{
                    showAlert(AlertType.ERROR, "Erro no Cadastro", "Falha no cadastro");
                }
            }else{
                showAlert(AlertType.ERROR, "Erro no Cadastro", "Falha no cadastro, usuario já existe");
            }

        } catch (SQLException e) {
            System.err.println("Erro de banco de dados ao cadastrar cliente: " + e.getMessage());
            e.printStackTrace();
            showAlert(AlertType.ERROR, "Erro de Banco de Dados", "Ocorreu um erro ao cadastrar. Tente novamente.");
        }catch(Exception e){
            System.err.println("Erro inesperado ao cadastrar cliente: " + e.getMessage());
            e.printStackTrace();
            showAlert(AlertType.ERROR, "Erro Inesperado", "Ocorreu um erro inesperado");
        }
    }

    @FXML
    void limparCadastro(ActionEvent event) {
        campoNomeUsuario.clear();
        campoNomeCliente.clear();
        campoIdade.clear();
        campoEndereco.clear();
        campoTelefone.clear();
        campoSenha.clear();
    }

    @FXML
    void voltarTela(ActionEvent event) {

        try {
            javafx.scene.Parent root = javafx.fxml.FXMLLoader.load(getClass().getResource("/view/TelaLoginCliente.fxml"));
            javafx.stage.Stage stage = (javafx.stage.Stage) ((javafx.scene.Node) event.getSource()).getScene().getWindow();
            stage.setScene(new javafx.scene.Scene(root));
        } catch (Exception e) {
            e.printStackTrace();
        }
    }

    private void showAlert(AlertType type, String title, String message) {
        Alert alert = new Alert(type);
        alert.setTitle(title);
        alert.setHeaderText(null);
        alert.setContentText(message);
        alert.showAndWait();
    }
}
