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
import javafx.scene.control.Button;
import javafx.scene.control.ComboBox;
import javafx.scene.control.PasswordField;
import javafx.scene.control.TextField;
import model.Advogado;

import model.Usuario;
import model.Enums.Especializacao;
import model.Util.MensagemUtil;

public class TelaCadastroAdvogado {

    @FXML
    private Button botaoCadastrar;

    @FXML
    private Button botaoVoltar;

    @FXML
    private TextField campoEndereco;

    @FXML
    private TextField campoIdade;

    @FXML
    private TextField campoNomeAdvogado;

    @FXML
    private TextField campoNomeUsuario;

    @FXML
    private PasswordField campoSenha;

    @FXML
    private TextField campoTelefone;

    @FXML
    private ComboBox<String> comboEspecializacao;

    @FXML
    private Button limparCadastro;

    public void initialize() {
        ObservableList<String> especializacoesFormatadas = FXCollections.observableArrayList();

        for (Especializacao esp : Especializacao.values()) {
            String nomeFormatado = formatarExibicaoEspecializacao(esp.name());
            especializacoesFormatadas.add(nomeFormatado);
        }

        comboEspecializacao.setItems(especializacoesFormatadas);
        comboEspecializacao.setPromptText("Selecione uma Opção");
    }

    private String formatarExibicaoEspecializacao(String nomeEnum) {
        switch (nomeEnum) {
            case "direitoCriminal":
                return "Direito Criminal";
            case "direitoCivil":
                return "Direito Civil";
            case "direitoDoTrabalho":
                return "Direito do Trabalho";
            case "direitoPrevidenciario":
                return "Direito Previdenciário";
            case "DireitoDoConsumidor":
                return "Direito do Consumidor";
            default:
                String formatted = nomeEnum.replaceAll("([A-Z])", " $1").trim(); 
                                                                                 
                if (formatted.length() > 0) {
                    return formatted.substring(0, 1).toUpperCase() + formatted.substring(1);
                } else {
                    return ""; 
                }
        }
    }

    @FXML
    void cadastrarAdvogado(ActionEvent event) {
        String nome = campoNomeAdvogado.getText();
        String telefone = campoTelefone.getText();
        String endereco = campoEndereco.getText();
        String senha = campoSenha.getText();
        String nomeUsuario = campoNomeUsuario.getText();
        String esp = comboEspecializacao.getValue();

        String idadeTexto = campoIdade.getText();
        int idade = 0;

        if (nome.trim().isEmpty() || telefone.isEmpty() || endereco.isEmpty() || 
                senha.isEmpty() || nomeUsuario.isEmpty() || idadeTexto.isEmpty() || esp.isEmpty() || esp == null) {

            MensagemUtil.exibirAviso("Por favor, preencha todos os campos");
            return;
        }

        String regexTelefone = "^\\(\\d{2}\\)\\d{9}$";
        if(telefone.trim().isEmpty()){
            MensagemUtil.exibirAviso("O telefone não pode estar vazio.");
            return;
        }
        if(!telefone.matches(regexTelefone)){
            MensagemUtil.exibirAviso("O telefone deve estar no formato (XX) XXXXXXXXX. Ex: (11) 987654321");
            return;
        }

        if (!idadeTexto.isEmpty()) {
            try {
                idade = Integer.parseInt(idadeTexto);
                if (idade < 0) {
                    MensagemUtil.exibirAviso("A idade deve ser um número positivo");
                    return;
                } else if (idade < 18) {
                    MensagemUtil.exibirAviso("Não é permitido o cadastro de menor de idade");
                    return;
                }
            } catch (NumberFormatException e) {
                MensagemUtil.exibirAviso("Por favor, insira um número válido para a idade.");
                return;
            }
        }
        Connection conn = null;
        try {
            conn = ConexaoBD.conectar();
            if (conn == null) {
                MensagemUtil.exibirErro("Não foi possivel conectar com o banco");
                return;
            }

            UsuarioDAO usuarioDAO = new UsuarioDAO(conn);
            AdvogadoDAO advogadoDAO = new AdvogadoDAO(conn);

            Usuario novoUsuario = new Usuario(nome, telefone, endereco, idade, nomeUsuario, senha, "advogado");
            
            int usuarioId = usuarioDAO.inserirUsuario(novoUsuario);

            if (usuarioId != -1) {

                Especializacao especializacaoEnum = null;

                try {

                    boolean foundEnum = false;
                    for (Especializacao espValue : Especializacao.values()) {
                       
                        if (formatarExibicaoEspecializacao(espValue.name()).equals(esp)) {
                            especializacaoEnum = espValue; 
                            foundEnum = true;
                            break; 
                        }
                    }
                    if (!foundEnum) {
                         
                         throw new IllegalArgumentException("Especialização selecionada não mapeada: " + esp);
                    }

                } catch (IllegalArgumentException e) {
                    MensagemUtil.exibirErro("Especialização selecionada inválida.");
                    return;
                }

                Advogado novoAdvogado = new Advogado(usuarioId, especializacaoEnum);

                boolean advoagadoInserido = advogadoDAO.inserirAdvogado(novoAdvogado);

                if (advoagadoInserido) {
                    MensagemUtil.exibirSucesso("Advogado cadastro com sucesso!");
                    limparCadastroAdvogado(event);
                } else {
                    MensagemUtil.exibirErro("Falha ao cadastrar advogado");
                }
            } else {
                MensagemUtil.exibirErro("Falha ao cadastrar usuario");
            }
        } catch (SQLException e) {
            System.err.println("Erro de banco de dados ao cadastrar advogado: " + e.getMessage());
            e.printStackTrace();
            MensagemUtil.exibirErro("Ocorreu um erro ao cadastrar. Tente novemente");
        } catch (Exception e) {
            System.err.println("Erro inesperado ao cadastrar advogado: " + e.getMessage());
            e.printStackTrace();
            MensagemUtil.exibirErro("Ocorreu um erro inesperado. Tente novamente");
        }

    }

    @FXML
    void limparCadastroAdvogado(ActionEvent event) {
        campoEndereco.clear();
        campoTelefone.clear();
        campoNomeAdvogado.clear();
        campoSenha.clear();
        comboEspecializacao.setValue(null);
        campoNomeUsuario.clear();
        campoIdade.clear();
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
