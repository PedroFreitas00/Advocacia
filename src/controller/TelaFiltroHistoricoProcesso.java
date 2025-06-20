package controller;

import java.time.LocalDate;

import javafx.event.ActionEvent;
import javafx.fxml.FXML;
import javafx.scene.control.Button;
import javafx.scene.control.DatePicker;
import javafx.scene.control.TextField;
import javafx.stage.Stage;

public class TelaFiltroHistoricoProcesso {

    @FXML
    private Button botaoBuscar;

    @FXML
    private Button botaoFechar;

    @FXML
    private Button botaoLimpar;

    @FXML
    private TextField campoId;

    @FXML
    private TextField campoNomeAdvogado;

    @FXML
    private TextField campoNomeCliente;

    @FXML
    private TextField campoStatus;

    @FXML
    private DatePicker dataPickerDataEncerramento;

    @FXML
    private DatePicker dataPickerDataSolicitacao;

    private TelaHistoricoProcesso telaHistoricoController;

    public void setTelaHistoricoController(TelaHistoricoProcesso controller){
        this.telaHistoricoController = controller;
    }

    @FXML
    void buscarProcesso(ActionEvent event) {
        Integer id = campoId.getText().isEmpty() ? null : Integer.parseInt(campoId.getText());
        String nomeAdvogado = campoNomeAdvogado.getText();
        String nomeCliente = campoNomeCliente.getText();
        String status = campoStatus.getText();
        LocalDate dataSolicitacao = dataPickerDataSolicitacao.getValue();
        LocalDate dataEncerramento = dataPickerDataEncerramento.getValue();

        telaHistoricoController.carregarHistorico(id, nomeAdvogado, nomeCliente, status, dataSolicitacao, dataEncerramento);
    }

    @FXML
    void fecharFiltro(ActionEvent event) {
        Stage stage = (Stage) campoId.getScene().getWindow();
        stage.close();
    }

    @FXML
    void limparFiltro(ActionEvent event) {
        campoId.clear();
        campoNomeAdvogado.clear();
        campoNomeCliente.clear();
        campoStatus.clear();
        dataPickerDataSolicitacao.setValue(null);
        dataPickerDataEncerramento.setValue(null);
        telaHistoricoController.carregarHistorico(null, null, null, null, null, null);
    }

}

