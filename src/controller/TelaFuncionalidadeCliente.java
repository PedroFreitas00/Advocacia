package controller;

import javafx.event.ActionEvent;
import javafx.fxml.FXML;
import javafx.scene.control.Button;

public class TelaFuncionalidadeCliente {

    @FXML
    private Button botaoEncerrarProcesso;

    @FXML
    private Button botaoSolicitarProcesso;

    @FXML
    private Button botaoVizualizarProcesso;

    @FXML
    private Button botaoVoltar;

    @FXML
    void encerrarProcesso(ActionEvent event) {

    }

    @FXML
    void solicitarProcesso(ActionEvent event) {

    }

    @FXML
    void vizualizarProcesso(ActionEvent event) {

    }

    @FXML
    void voltarLoginCliente(ActionEvent event) {
        try {
            javafx.scene.Parent root = javafx.fxml.FXMLLoader.load(getClass().getResource("/view/TelaLoginCliente.fxml"));
            javafx.stage.Stage stage = (javafx.stage.Stage) ((javafx.scene.Node) event.getSource()).getScene().getWindow();
            stage.setScene(new javafx.scene.Scene(root));
        } catch (Exception e) {
            e.printStackTrace();
        }
        
    }

}

