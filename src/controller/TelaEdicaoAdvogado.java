package controller;

import java.sql.Connection;
import java.sql.SQLException;

import DAO.AdvogadoDAO;
import DAO.ConexaoBD;
import DAO.UsuarioDAO;
import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.event.ActionEvent;
import javafx.fxml.FXML;
import javafx.fxml.FXMLLoader;
import javafx.scene.Node;
import javafx.scene.Parent;
import javafx.scene.Scene;
import javafx.scene.control.Button;
import javafx.scene.control.ComboBox;
import javafx.scene.control.PasswordField;
import javafx.scene.control.TextField;
import javafx.stage.Stage;
import model.Advogado;
import model.Usuario;
import model.Enums.Especializacao;
import model.Util.EspecializacaoFormatter;
import model.Util.MensagemUtil;

public class TelaEdicaoAdvogado {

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

    @FXML
    private ComboBox<String> comboEspecializacao;

    private int idUsuarioLogado;
    private Usuario usuarioLogado;
    private Advogado advogadoLogado;

    @FXML
    public void initialize() {
        ObservableList<String> especializacoesFormatadas = FXCollections.observableArrayList();
        for (Especializacao esp : Especializacao.values()) {
            especializacoesFormatadas.add(EspecializacaoFormatter.formatarParaExibicao(esp.name()));
        }
        comboEspecializacao.setItems(especializacoesFormatadas);
        comboEspecializacao.setPromptText("Selecione uma Opção");
    }

    public void setUsuarioLogado(int idUsuario) {
        this.idUsuarioLogado = idUsuario;
        carregarDadosUsuarioAdvogado();
    }

    private void carregarDadosUsuarioAdvogado() {
        Connection conn = null;
        try {
            conn = ConexaoBD.conectar();
            if (conn == null) {
                MensagemUtil.exibirErro("Não foi possível conectar ao banco de dados para carregar.");
                return;
            }

            UsuarioDAO usuarioDAO = new UsuarioDAO(conn);
            AdvogadoDAO advogadoDAO = new AdvogadoDAO(conn);

            usuarioLogado = usuarioDAO.buscarUsuarioPorId(idUsuarioLogado);
            advogadoLogado = advogadoDAO.buscAdvogadoPorId(idUsuarioLogado);

            if (usuarioLogado != null && advogadoLogado != null) {
                campoNome.setText(usuarioLogado.getNome());
                campoIdade.setText(String.valueOf(usuarioLogado.getIdade()));
                campoEndereco.setText(usuarioLogado.getEndereco());
                campoTelefone.setText(usuarioLogado.getTelefone());

                comboEspecializacao
                        .setValue(EspecializacaoFormatter.formatarParaExibicao(advogadoLogado.getEsp().name()));
            } else {
                MensagemUtil.exibirErro("Erro ao Carregar Perfil");
            }
        } catch (SQLException e) {
            System.err.println("Erro SQL ao carregar dados do perfil: " + e.getMessage());
            e.printStackTrace();
            MensagemUtil.exibirErro("Ocorreu um erro ao carregar os dados do perfil.");
        } catch (Exception e) {
            System.err.println("Erro inesperado ao carregar dados do perfil: " + e.getMessage());
            e.printStackTrace();
            MensagemUtil.exibirErro("Ocorreu um erro inesperado ao carregar o perfil.");
        } finally {
            try {
                if (conn != null)
                    conn.close();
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
        comboEspecializacao.setValue(null);
    }

    @FXML
    void salvarEdicao(ActionEvent event) {
        String nome = campoNome.getText();
        String idadeTexto = campoIdade.getText();
        String endereco = campoEndereco.getText();
        String telefone = campoTelefone.getText();
        String especializacaoString = comboEspecializacao.getValue(); // Valor String do ComboBox
        String novaSenha = campoNovaSenha.getText();
        String confirmarSenha = campoConfirmarSenha.getText();
    
        if (nome.isEmpty() || idadeTexto.isEmpty() || endereco.isEmpty() || telefone.isEmpty() ||
            especializacaoString == null || especializacaoString.isEmpty()) {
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
            AdvogadoDAO advogadoDAO = new AdvogadoDAO(conn);

            usuarioLogado.setNome(nome);
            usuarioLogado.setIdade(idade);
            usuarioLogado.setEndereco(endereco);
            usuarioLogado.setTelefone(telefone);

            boolean usuarioAtualizado = usuarioDAO.atualizarUsuario(usuarioLogado);

            Especializacao especializacao = null;
            try {
                especializacao = EspecializacaoFormatter.fromExibicaoToEnum(especializacaoString);
            } catch (IllegalArgumentException e) {
                MensagemUtil.exibirErro("Especialização selecionada inválida.");
                return;
            }

            advogadoLogado.setEsp(especializacao);
            boolean advogadoAtualizado = advogadoDAO.atualizarAdvogado(advogadoLogado);
        
            boolean senhaAtualizada = true;
            if(!novaSenha.isEmpty() || !confirmarSenha.isEmpty()){
                if(!novaSenha.equals(confirmarSenha)){
                    MensagemUtil.exibirAviso("A nova senha e a confirmação não correspondem.");
                    return;
                }
                senhaAtualizada = usuarioDAO.atualizarSenha(idUsuarioLogado, novaSenha);
            }
        
            if(usuarioAtualizado && advogadoAtualizado && senhaAtualizada){
                MensagemUtil.exibirSucesso("Dados atualizados com sucesso!");
                campoNovaSenha.clear();
                campoConfirmarSenha.clear();
            }else{
                MensagemUtil.exibirErro("Falha ao atualizar perfil, especialização ou senha.");
            }
        } catch (SQLException e) {
            System.err.println("Erro SQL ao salvar perfil: " + e.getMessage());
            e.printStackTrace();
            MensagemUtil.exibirErro("Ocorreu um erro ao salvar o perfil.");
        }catch(Exception e){
            System.err.println("Erro inesperado ao alterar os dados: " + e.getMessage());
            e.printStackTrace();
            MensagemUtil.exibirErro("Ocorreu um erro inesperado ao salvar o perfil.");
        }finally{
            try {
                if (conn != null) conn.close();
            } catch (SQLException closeEx) {
                System.err.println("Erro ao fechar conexao: " + closeEx.getMessage());
                closeEx.printStackTrace();
            }
        }
    }

    @FXML
    void voltarTela(ActionEvent event) {
        try {  
            FXMLLoader loader = new FXMLLoader(getClass().getResource("/view/TelaFuncionalidadeAdvogado.fxml"));
            Parent root = loader.load();

            TelaFuncionalidadeAdvogado controller = loader.getController();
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
