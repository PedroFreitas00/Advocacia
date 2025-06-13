package controller;

import java.lang.classfile.instruction.SwitchCase;
import java.sql.SQLException;

import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.event.ActionEvent;
import javafx.fxml.FXML;
import javafx.scene.control.Alert;
import javafx.scene.control.Button;
import javafx.scene.control.ComboBox;
import javafx.scene.control.PasswordField;
import javafx.scene.control.TextField;

import model.Especializacao;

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

    public void initialize() throws SQLException {
        ObservableList<String> especializacoesFormatadas = FXCollections.observableArrayList();

        for (Especializacao esp : Especializacao.values()) {
            String nomeFormatado = formatarExibicaoEspecializacao(esp.name());
            especializacoesFormatadas.addAll(nomeFormatado);
        }

        comboEspecializacao.setItems(especializacoesFormatadas);
        comboEspecializacao.setPromptText("Selecione uma especialização");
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
                String formatted = nomeEnum.replaceAll("([A-Z])", " $1").trim(); // Adiciona espaço antes das letras
                                                                                 // maiúsculas
                return formatted.substring(0, 1).toUpperCase() + formatted.substring(1);
        }
    }

    @FXML
    void cadastrarAdvogado(ActionEvent event) {
        String nome = campoNomeAdvogado.getText();
        String idadeTexto = campoIdade.getText();
        String telefone = campoTelefone.getText();
        String endereco = campoEndereco.getText();
        String senha = campoSenha.getText();
        String nomeUsuario = campoNomeUsuario.getText();
        String esp = comboEspecializacao.getValue();

        int idade;

        try {
            idade = Integer.parseInt(idadeTexto);
        } catch (NumberFormatException e) {
            showAlert(Alert.AlertType.ERROR, "Erro de Validação", "A idade deve ser um número válido");
            return;
        }
        
    }

    @FXML
    void limparCadastroAdvogado(ActionEvent event) {
        campoEndereco.clear();
        campoIdade.clear();
        campoNomeAdvogado.clear();
        campoSenha.clear();
        comboEspecializacao.setValue(null);
    }

    @FXML
    void voltarTela(ActionEvent event) {
        try {
            javafx.scene.Parent root = javafx.fxml.FXMLLoader
                    .load(getClass().getResource("/view/TelaAdministracao.fxml"));
            javafx.stage.Stage stage = (javafx.stage.Stage) ((javafx.scene.Node) event.getSource()).getScene()
                    .getWindow();
            stage.setScene(new javafx.scene.Scene(root));
        } catch (Exception e) {
            e.printStackTrace();
        }
    }

    private void showAlert(Alert.AlertType alertType, String title, String message) {
        Alert alert = new Alert(alertType);
        alert.setTitle(title);
        alert.setHeaderText(null);
        alert.setContentText(message);
        alert.showAndWait();
    }
}
