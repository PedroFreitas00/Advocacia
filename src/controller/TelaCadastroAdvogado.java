package controller;

import javafx.event.ActionEvent;
import javafx.fxml.FXML;
import javafx.scene.control.Button;
import javafx.scene.control.PasswordField;
import javafx.scene.control.TextField;

public class TelaCadastroAdvogado {

    @FXML
    private Button botaoCadastrar;

    @FXML
    private Button botaoVoltar;

    @FXML
    private TextField campoEndereco;

    @FXML
    private TextField campoEspecialização;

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
    private Button limparCadastro;

    @FXML
    void cadastrarAdvogado(ActionEvent event) {

    }

    @FXML
    void limparCadastroAdvogado(ActionEvent event) {
        campoEndereco.clear();
        campoEspecialização.clear();
        campoIdade.clear();
        campoNomeAdvogado.clear();
        campoNomeUsuario.clear();
        campoSenha.clear();
        campoTelefone.clear();
    }

    @FXML
    void voltarTela(ActionEvent event) {

        try {
            javafx.scene.Parent root = javafx.fxml.FXMLLoader.load(getClass().getResource("/view/TelaAdministracao.fxml"));
            javafx.stage.Stage stage = (javafx.stage.Stage) ((javafx.scene.Node) event.getSource()).getScene().getWindow();
            stage.setScene(new javafx.scene.Scene(root));
        } catch (Exception e) {
            e.printStackTrace();
        }
    }

}
