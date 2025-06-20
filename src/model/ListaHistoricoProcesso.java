package model;

import java.time.LocalDate;

// Classe auxiliar para listar histórico de processos, usada em telas de consulta
public class ListaHistoricoProcesso {
    private int id;
    private String nomeCliente;
    private String nomeAdvogado;
    private String descricao;
    private String status;
    private LocalDate dataSolicitacao;
    private LocalDate dataEncerramento;
    
    public ListaHistoricoProcesso(int id, String nomeCliente, String nomeAdvogado, String descricao, String status,
            LocalDate dataSolicitacao, LocalDate dataEncerramento) {
        this.id = id;
        this.nomeCliente = nomeCliente;
        this.nomeAdvogado = nomeAdvogado;
        this.descricao = descricao;
        this.status = status;
        this.dataSolicitacao = dataSolicitacao;
        this.dataEncerramento = dataEncerramento;
    }

    public int getId() {
        return id;
    }

    public void setId(int id) {
        this.id = id;
    }

    public String getNomeCliente() {
        return nomeCliente;
    }

    public void setNomeCliente(String nomeCliente) {
        this.nomeCliente = nomeCliente;
    }

    public String getNomeAdvogado() {
        return nomeAdvogado;
    }

    public void setNomeAdvogado(String nomeAdvogado) {
        this.nomeAdvogado = nomeAdvogado;
    }

    public String getDescricao() {
        return descricao;
    }

    public void setDescricao(String descricao) {
        this.descricao = descricao;
    }

    public String getStatus() {
        return status;
    }

    public void setStatus(String status) {
        this.status = status;
    }

    public LocalDate getDataSolicitacao() {
        return dataSolicitacao;
    }  

    public void setDataSolicitacao(LocalDate dataSolicitacao) {
        this.dataSolicitacao = dataSolicitacao;
    }

    public LocalDate getDataEncerramento() {
        return dataEncerramento;
    }
    
    public void setDataEncerramento(LocalDate dataEncerramento) {
        this.dataEncerramento = dataEncerramento;
    }

    
}
