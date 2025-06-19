package controller;

import javafx.event.ActionEvent;
import javafx.fxml.FXML;
import javafx.scene.control.Button;
import javafx.scene.control.DatePicker;
import javafx.scene.control.TableColumn;
import javafx.scene.control.TableView;
import javafx.scene.control.TextField;

public class TelaProcessoAnalise {

    @FXML
    private Button botaoBuscar;

    @FXML
    private Button botaoLimpar;

    @FXML
    private TextField campoId;

    @FXML
    private TextField campoNome;

    @FXML
    private TableColumn<?, ?> colunaCliente;

    @FXML
    private TableColumn<?, ?> colunaDataSolicitacao;

    @FXML
    private TableColumn<?, ?> colunaDescricao;

    @FXML
    private TableColumn<?, ?> colunaId;

    @FXML
    private DatePicker dataPickerSolicitacao;

    @FXML
    private TableView<?> tabelaProcessoAnalise;

    @FXML
    void buscarProcesso(ActionEvent event) {

    }

    @FXML
    void limparFiltro(ActionEvent event) {

    }

}

