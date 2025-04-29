package controller;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import DAO.ConexaoBD;
import javafx.event.ActionEvent;
import javafx.fxml.FXML;
import javafx.scene.control.Alert;
import javafx.scene.control.Alert.AlertType;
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
        String usuario = campoNomeUsuario.getText();
        String nome_usuario = campoNomeCliente.getText();
        String idadeTexto = campoIdade.getText();
        String endereco = campoEndereco.getText();
        String telefone = campoTelefone.getText();
        String senha = campoSenha.getText();

        if (usuario.isEmpty() || nome_usuario.isEmpty() || idadeTexto.isEmpty() ||
        endereco.isEmpty() || telefone.isEmpty() || senha.isEmpty()) {

        Alert alert = new Alert(AlertType.WARNING);
        alert.setTitle("Campos obrigatórios");
        alert.setHeaderText(null);
        alert.setContentText("Por favor, preencha todos os campos.");
        alert.showAndWait();

        return;

        }

        try {
            int idade = Integer.parseInt(idadeTexto);

            Connection conn = ConexaoBD.conectar();

            //Tabela de usuarios 
            String sqlUsuario = "Insert Into usuarios (nome_usuario, senha, tipo) VALUES (?, ?, 'cliente')";
            PreparedStatement stmtUsuario = conn.prepareStatement(sqlUsuario, PreparedStatement.RETURN_GENERATED_KEYS);

            stmtUsuario.setString(1, usuario);
            stmtUsuario.setString(2, senha);
            stmtUsuario.executeUpdate();

            ResultSet generatedKeys = stmtUsuario.getGeneratedKeys();
            int usuarioId = -1;
            if(generatedKeys.next()){
                usuarioId = generatedKeys.getInt(1);
            }

            //tabela de clientes
            String sqlCliente = "INSERT INTO clientes (id, nome, endereco, idade, telefone) VALUES (?, ?, ?, ?, ?)";

            PreparedStatement stmtCliente = conn.prepareStatement(sqlCliente);
            stmtCliente.setInt(1, usuarioId);
            stmtCliente.setString(2, nome_usuario);
            stmtCliente.setString(3, endereco);
            stmtCliente.setString(4, idadeTexto);
            stmtCliente.setString(5, telefone);
            stmtCliente.executeUpdate();

            campoEndereco.clear();
            campoIdade.clear();
            campoTelefone.clear();
            campoNomeCliente.clear();
            campoNomeUsuario.clear();
            campoSenha.clear();

            Alert sucesso = new Alert(AlertType.INFORMATION);
            sucesso.setTitle("Cadastro realizado");
            sucesso.setHeaderText(null);
            sucesso.setContentText("Cliente cadastrado com sucesso!");
            sucesso.showAndWait();

            stmtUsuario.close();
            stmtCliente.close();
            conn.close();

            System.out.println("Cliente cadastrado com sucesso!");

        } catch (Exception e) {
            e.printStackTrace();
            System.out.println("Erro ao cadastrar cliente");
        }
    }

    @FXML
    void limparCadastro(ActionEvent event){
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

}
