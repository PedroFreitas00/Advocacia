package controller;

import java.sql.Connection;
import java.sql.SQLException;

import DAO.ClienteDAO;
import DAO.ConexaoBD;
import DAO.UsuarioDAO;
import javafx.event.ActionEvent;
import javafx.fxml.FXML;
import model.Cliente;
import model.Usuario;
import model.Util.MensagemUtil;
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
        
        

        if (nomeUsuario.trim().isEmpty() || nome.isEmpty() || idadeTexto.isEmpty() ||
                endereco.isEmpty() || telefone.isEmpty() || senha.isEmpty()) {

            MensagemUtil.exibirAviso("Por favor, preencha todos os campos.");
            return;
        }

        String regexTelefone = "^\\(\\d{2}\\)\\d{9}$";
        if(telefone.trim().isEmpty()){
            MensagemUtil.exibirAviso("O telefone não pode estar vazio.");
            return;
        }
        if(!telefone.matches(regexTelefone)){
            MensagemUtil.exibirAviso("O telefone deve estar no formato (XX)XXXXXXXXX. Ex: (11)987654321");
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
                MensagemUtil.exibirAviso("Você deve ter mais de 18 anos");
                return;
            }
        } catch (NumberFormatException e) {
            MensagemUtil.exibirAviso("Por favor, insira um número válido para a idade.");
            return;
        }

        Connection conn = null;

        try {

            conn = ConexaoBD.conectar();

            if(conn == null){
                MensagemUtil.exibirErro("Não foi possível conectar ao banco de dados.");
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
                    MensagemUtil.exibirSucesso("Cadastro realizado com sucesso!");
                    limparCadastro(event);
                }else{
                    MensagemUtil.exibirErro("Falha no cadastro");
                }
            }else{
                MensagemUtil.exibirErro("Falha no cadastro, usuario já existe");
            }

        } catch (SQLException e) {
            System.err.println("Erro de banco de dados ao cadastrar cliente: " + e.getMessage());
            e.printStackTrace();
            MensagemUtil.exibirErro("Ocorreu um erro ao cadastrar. Tente novamente.");
        }catch(Exception e){
            System.err.println("Erro inesperado ao cadastrar cliente: " + e.getMessage());
            e.printStackTrace();
            MensagemUtil.exibirErro("Ocorreu um erro inesperado");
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
            javafx.scene.Parent root = javafx.fxml.FXMLLoader.load(getClass().getResource("/view/TelaLogin.fxml"));
            javafx.stage.Stage stage = (javafx.stage.Stage) ((javafx.scene.Node) event.getSource()).getScene().getWindow();
            stage.setScene(new javafx.scene.Scene(root));
            stage.setResizable(false);
        } catch (Exception e) {
            e.printStackTrace();
        }
    }
}
