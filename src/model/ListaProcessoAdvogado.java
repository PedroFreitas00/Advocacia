package model;

import java.time.LocalDate;

// Classe auxiliar para listar processos para advogados
public class ListaProcessoAdvogado {
    private int id;
    private String nomeClienteHistorico;
    private String status;
    private String descricao;
    private LocalDate dataSolicitacao;
    
    public ListaProcessoAdvogado(int id, String nomeClienteHistorico, String status, String descricao,
            LocalDate dataSolicitacao) {
        this.id = id;
        this.nomeClienteHistorico = nomeClienteHistorico;
        this.status = status;
        this.descricao = descricao;
        this.dataSolicitacao = dataSolicitacao;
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
