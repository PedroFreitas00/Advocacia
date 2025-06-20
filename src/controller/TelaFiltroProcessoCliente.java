package controller;

import java.time.LocalDate;

import javafx.event.ActionEvent;
import javafx.fxml.FXML;
import javafx.scene.Node;
import javafx.scene.control.Button;
import javafx.scene.control.DatePicker;
import javafx.scene.control.TextField;
import javafx.stage.Stage;

import model.Enums.Status;
import model.Util.MensagemUtil;

public class TelaFiltroProcessoCliente {

    @FXML
    private Button botaoBuscar;

    @FXML
    private Button botaoFechar;

    @FXML
    private Button botaoLimpar;

    @FXML
    private TextField campoId;

    @FXML
    private TextField campoNome;

    @FXML
    private TextField campoStatus;

    @FXML
    private DatePicker dataPickerDataSolicitacao;

    private TelaListaProcessoCliente telaListaController;

    public void setTelaListaController(TelaListaProcessoCliente controller){
        this.telaListaController = controller;
    }

    @FXML
    void buscarProcesso(ActionEvent event) {
        Integer id = null;
        String nomeAdvogado = null;
        Status status = null;
        LocalDate dataSolicitacao = null;

        if(!campoId.getText().isEmpty()){
            try {
                id = Integer.parseInt(campoId.getText());
                if(id <= 0){
                    MensagemUtil.exibirAviso("O id deve ser um número positivo");
                    return;
                }
            } catch (NumberFormatException e) {
                MensagemUtil.exibirAviso("O id dever ser um número válido.");
                return;
            }
        }

        if(!campoNome.getText().isEmpty()){
            nomeAdvogado = campoNome.getText();
        }

        if (!campoStatus.getText().isEmpty()) {
            try {
                status = Status.valueOf(campoStatus.getText());
            } catch (IllegalArgumentException e) {
                MensagemUtil.exibirAviso("Status inválido. Use: SOLICITADO, PENDENTE ou ENCERRADO.");
                return;
            }
        }

        dataSolicitacao = dataPickerDataSolicitacao.getValue();

        telaListaController.carregarProcessos(id, nomeAdvogado, status, dataSolicitacao);
    }

    @FXML
    void fecharFiltro(ActionEvent event) {
        Stage stage = (Stage) ((Node) event.getSource()).getScene().getWindow();
        stage.close();
    }

    @FXML
    void limparFiltro(ActionEvent event) {
        campoId.clear();
        campoNome.clear();
        campoStatus.clear();
        dataPickerDataSolicitacao.setValue(null);
        telaListaController.carregarProcessos(null, null, null, null);
    }

}
