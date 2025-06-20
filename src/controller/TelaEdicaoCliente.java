package controller;

import java.sql.Connection;
import java.sql.SQLException;

import DAO.ConexaoBD;
import DAO.UsuarioDAO;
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
import model.Usuario;
import model.Util.MensagemUtil;

public class TelaEdicaoCliente {

    @FXML
    private Button botaoLimpar;

    @FXML
    private Button botaoSalvar;

    @FXML
    private Button botaoVoltar;

    @FXML
    private PasswordField campoConfirmarSenha;

    @FXML
    private TextField campoEndereco;

    @FXML
    private TextField campoIdade;

    @FXML
    private TextField campoNome;

    @FXML
    private PasswordField campoNovaSenha;

    @FXML
    private TextField campoTelefone;

    private int idUsuarioLogado;
    private Usuario usuarioLogado;

    public void setUsuarioLogado(int idUsuario){
        this.idUsuarioLogado = idUsuario;
        carregarDadosUsuario();
    }

    private void carregarDadosUsuario(){
        Connection conn = null;
        try {
            conn = ConexaoBD.conectar();
            if(conn == null){
                MensagemUtil.exibirErro("Não foi possível conectar ao banco de dados para carregar dados do perfil.");
                return;
            }

            UsuarioDAO usuarioDAO = new UsuarioDAO(conn);
            usuarioLogado = usuarioDAO.buscarUsuarioPorId(idUsuarioLogado);

            if(usuarioLogado != null){
                campoNome.setText(usuarioLogado.getNome());
                campoIdade.setText(String.valueOf(usuarioLogado.getIdade()));
                campoEndereco.setText(usuarioLogado.getEndereco());
                campoTelefone.setText(usuarioLogado.getTelefone());
            }else{
                MensagemUtil.exibirErro("Nao foi possivel encontrar os dados do usuario logado");
            }
        }catch (SQLException e) {
            System.err.println("Erro SQL ao carregar dados do perfil: " + e.getMessage());
            e.printStackTrace();
            MensagemUtil.exibirErro("Ocorreu um erro ao carregar os dados do perfil.");
        }catch (Exception e) {
            System.err.println("Erro inesperado ao carregar dados do perfil: " + e.getMessage());
            e.printStackTrace();
            MensagemUtil.exibirErro("Ocorreu um erro inesperado ao carregar o perfil.");
        }finally{
            try {
                if(conn != null) conn.close();
            } catch (SQLException closeEx) {
                System.err.println("Erro ao fechar conexão: " + closeEx.getMessage());
                closeEx.printStackTrace();
            }
        }
    }

    @FXML
    void limparEdicao(ActionEvent event) {
        campoNome.clear();
        campoIdade.clear();
        campoEndereco.clear();
        campoTelefone.clear();
        campoNovaSenha.clear();
        campoConfirmarSenha.clear();
    }

    @FXML
    void salvarEdicao(ActionEvent event) {
        String nome = campoNome.getText();
        String idadeTexto = campoIdade.getText();
        String endereco = campoEndereco.getText();
        String telefone = campoTelefone.getText();
        String novaSenha = campoNovaSenha.getText();
        String confirmarSenha = campoConfirmarSenha.getText();

        if(nome.isEmpty() || idadeTexto.isEmpty() || endereco.isEmpty() || telefone.isEmpty()){
            MensagemUtil.exibirAviso("Por favor, preencha todos os campos do perfil.");
            return;
        }

        int idade;
        try {
            idade = Integer.parseInt(idadeTexto);
            if(idade <= 0){
                MensagemUtil.exibirAviso("A idade deve ser um número positivo.");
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
                MensagemUtil.exibirErro("Não foi possível conectar ao banco de dados para salvar alterações.");
                return;
            }

            UsuarioDAO usuarioDAO = new UsuarioDAO(conn);

            usuarioLogado.setNome(nome);
            usuarioLogado.setIdade(idade);
            usuarioLogado.setEndereco(endereco);
            usuarioLogado.setTelefone(telefone);

            boolean usuarioAtualizado = usuarioDAO.atualizarUsuario(usuarioLogado);

            boolean senhaAtualizada = true;

            if(!novaSenha.isEmpty() || !confirmarSenha.isEmpty()){
                if(!novaSenha.equals(confirmarSenha)){
                    MensagemUtil.exibirAviso("A nova senha e a confirmação não correspondem.");
                    return;
                }
                senhaAtualizada = usuarioDAO.atualizarSenha(idUsuarioLogado, novaSenha);
            }

            if(usuarioAtualizado && senhaAtualizada){
                MensagemUtil.exibirInfo("Perfil atualizado com sucesso!");
                campoNovaSenha.clear();
                campoConfirmarSenha.clear();
            }else{
                MensagemUtil.exibirErro("Falha ao atualizar perfil ou senha.");
            }
        } catch (SQLException e) {
            System.err.println("Erro SQL ao salvar perfil: " + e.getMessage());
            e.printStackTrace();
            MensagemUtil.exibirErro("Ocorreu um erro ao salvar o perfil.");
        }catch(Exception e){
            System.err.println("Erro inesperado ao salvar perfil: " + e.getMessage());
            e.printStackTrace();
            MensagemUtil.exibirErro("Ocorreu um erro inesperado ao salvar o perfil.");
        }finally{
            try {
                if(conn != null) conn.close();
            } catch (SQLException closeEx) {
                System.err.println("Erro ao fechar conexao: " + closeEx.getMessage());
                closeEx.printStackTrace();
            }
        }
    }

    @FXML
    void voltarTela(ActionEvent event) {
        try {
            FXMLLoader loader = new FXMLLoader(getClass().getResource("/view/TelaFuncionalidadeCliente.fxml"));
            Parent root = loader.load();

            TelaFuncionalidadeCliente controller = loader.getController();
            if(controller != null){
                controller.setUsuarioLogado(this.idUsuarioLogado, this.usuarioLogado.getNome());
            }

            Stage stage = (Stage) ((Node) event.getSource()).getScene().getWindow();
            stage.setScene(new Scene(root));
            stage.setResizable(false);
            stage.show();
        } catch (Exception e) {
            e.printStackTrace();
            MensagemUtil.exibirErro("Não foi possível voltar à tela de funcionalidades.");

        }
    }

}

