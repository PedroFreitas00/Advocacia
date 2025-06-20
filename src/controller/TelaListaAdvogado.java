package controller;

import java.sql.Connection;
import java.sql.SQLException;
import java.util.List;

import DAO.AdvogadoDAO;
import DAO.ConexaoBD;
import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.event.ActionEvent;
import javafx.fxml.FXML;
import javafx.scene.control.Button;
import javafx.scene.control.ComboBox;
import javafx.scene.control.TableColumn;
import javafx.scene.control.TableView;
import javafx.scene.control.TextField;
import javafx.scene.control.cell.PropertyValueFactory;
import model.ListaAdvogado;
import model.Enums.Especializacao;
import model.Util.EspecializacaoFormatter;
import model.Util.MensagemUtil;

public class TelaListaAdvogado {

    @FXML
    private Button botaoBuscar;

    @FXML
    private Button botaoResetar;

    @FXML
    private TextField campoNome;

    @FXML
    private TableColumn<ListaAdvogado, String> colunaEspecializacao;

    @FXML
    private TableColumn<ListaAdvogado, Integer> colunaId;

    @FXML
    private TableColumn<ListaAdvogado, String> colunaNome;

    @FXML
    private ComboBox<String> comboEspecializacao;

    @FXML
    private TableView<ListaAdvogado> tabelaAdvogados;

    private ObservableList<ListaAdvogado> listaAdvogado = FXCollections.observableArrayList();

    @FXML
    public void initialize() {
        colunaId.setCellValueFactory(new PropertyValueFactory<>("id"));
        colunaNome.setCellValueFactory(new PropertyValueFactory<>("nome"));

        colunaEspecializacao.setCellValueFactory(cellData -> {
            String especializacaoRaw = cellData.getValue().getEspecializacao();
            return new javafx.beans.property.SimpleStringProperty(EspecializacaoFormatter.formatarParaExibicao(especializacaoRaw));
        });

        ObservableList<String> especializacaoParaFiltro = FXCollections.observableArrayList();
        especializacaoParaFiltro.add("");
        for (Especializacao esp : Especializacao.values()) {
            especializacaoParaFiltro.add(EspecializacaoFormatter.formatarParaExibicao(esp.name()));
        }
        comboEspecializacao.setItems(especializacaoParaFiltro);
        comboEspecializacao.setPromptText("Todas");

        tabelaAdvogados.setItems(listaAdvogado);
        carregarAdvogadosTabela(null, null);
    }

    private void carregarAdvogadosTabela(String nomeFiltro, String especializacaoFiltroExibicao) {
        Connection conn = null;
        try {
            conn = ConexaoBD.conectar();
            if (conn == null) {
                MensagemUtil.exibirErro("Não foi possível conectar ao banco de dados para listar advogados.");
                return;
            }

            AdvogadoDAO advogadoDAO = new AdvogadoDAO(conn);

            String especializacaoEnumName = null;
            if (especializacaoFiltroExibicao != null && !especializacaoFiltroExibicao.isEmpty()) {
                try {
                    especializacaoEnumName = EspecializacaoFormatter.fromExibicaoToEnum(especializacaoFiltroExibicao)
                            .name();
                } catch (IllegalArgumentException e) {
                    MensagemUtil.exibirAviso("Especialização de filtro inválida. Exibindo todos.");
                    especializacaoEnumName = null;
                }

            }
            
            List<ListaAdvogado> resultadoBusca = advogadoDAO.listarAdvogados(nomeFiltro, especializacaoEnumName);
            
            listaAdvogado.setAll(resultadoBusca);
        } catch (SQLException e) {
            System.err.println("Erro de banco de dados ao carregar advogados: " + e.getMessage());
            e.printStackTrace();
            MensagemUtil.exibirErro("Ocorreu um erro ao carregar a lista de advogados.");
        }catch(Exception e){
            System.err.println("Erro inesperado ao carregar advogados: " + e.getMessage());
            e.printStackTrace();
            MensagemUtil.exibirErro("Ocorreu um erro inesperado ao carregar a lista.");
        }finally {
            try {
                if (conn != null) {
                    conn.close();
                }
            } catch (SQLException closeEx) {
                System.err.println("Erro ao fechar conexão: " + closeEx.getMessage());
                closeEx.printStackTrace();
            }
        }

    }

    @FXML
    void buscarAdvogado(ActionEvent event) {
        String nome = campoNome.getText();
        String especializacao = comboEspecializacao.getValue();
        carregarAdvogadosTabela(nome, especializacao);
    }

    @FXML
    void resetarTabela(ActionEvent event) {
        campoNome.clear();;
        comboEspecializacao.setValue(null);
        carregarAdvogadosTabela(null, null);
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
