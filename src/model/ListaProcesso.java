package model;

import java.time.LocalDate;

// Classe auxiliar para listar processos de forma geral
public class ListaProcesso {
    private int id;
    private String nomeClienteHistorico;
    private String nomeAdvogadoHistorico;
    private String status;
    private String descricao;
    private LocalDate dataSolicitacao;
    private LocalDate dataEncerramento;
    

    public ListaProcesso(int id, String nomeClienteHistorico, String nomeAdvogadoHistorico, String status,
            String descricao, LocalDate dataSolicitacao, LocalDate dataEncerramento) {
        this.id = id;
        this.nomeClienteHistorico = nomeClienteHistorico;
        this.nomeAdvogadoHistorico = nomeAdvogadoHistorico;
        this.status = status;
        this.descricao = descricao;
        this.dataSolicitacao = dataSolicitacao;
        this.dataEncerramento = dataEncerramento;
    }

    public String getNomeAdvogadoHistorico() {
        return nomeAdvogadoHistorico;
    }

    public LocalDate getDataEncerramento() {
        return dataEncerramento;
    }

    public int getId() {
        return id;
    }

    public String getNomeClienteHistorico() {
        return nomeClienteHistorico;
    }

    public String getStatus() {
        return status;
    }

    public String getDescricao() {
        return descricao;
    }

    public LocalDate getDataSolicitacao() {
        return dataSolicitacao;
    }

}
