package model;

import java.time.LocalDate;

import model.Enums.Status;

public class Processo {
    private int id;
    private Integer clienteId;
    private Integer advogadoId;
    private String nomeClienteHistorico;
    private String nomeAdvogadoHistorico;
    private Status status; // Status do processo (ex: solicitado, aceito, pendente)
    private String descricao;
    private LocalDate dataSolicitacao;
    private LocalDate dataEncerramento;
    
    // Construtores com e sem id para manipulação flexível
    public Processo(Integer clienteId, Integer advogadoId, String nomeClienteHistorico, String nomeAdvogadoHistorico,
        Status status, String descricao, LocalDate dataSolicitacao, LocalDate dataEncerramento) {
        this.clienteId = clienteId;
        this.advogadoId = advogadoId;
        this.nomeClienteHistorico = nomeClienteHistorico;
        this.nomeAdvogadoHistorico = nomeAdvogadoHistorico;
        this.status = status;
        this.descricao = descricao;
        this.dataSolicitacao = dataSolicitacao;
        this.dataEncerramento = dataEncerramento;
    }

    public Processo(int id, Integer clienteId, Integer advogadoId, String nomeClienteHistorico,
            String nomeAdvogadoHistorico, Status status, String descricao, LocalDate dataSolicitacao,
            LocalDate dataEncerramento) {
        this.id = id;
        this.clienteId = clienteId;
        this.advogadoId = advogadoId;
        this.nomeClienteHistorico = nomeClienteHistorico;
        this.nomeAdvogadoHistorico = nomeAdvogadoHistorico;
        this.status = status;
        this.descricao = descricao;
        this.dataSolicitacao = dataSolicitacao;
        this.dataEncerramento = dataEncerramento;
    }

    public int getId() {
        return id;
    }

    public void setId(int id) {
        this.id = id;
    }
    
    public Integer getClienteId() {
        return clienteId;
    }

    public void setClienteId(Integer clienteId) {
        this.clienteId = clienteId;
    }

    public Integer getAdvogadoId() {
        return advogadoId;
    }

    public void setAdvogadoId(Integer advogadoId) {
        this.advogadoId = advogadoId;
    }

    public String getNomeClienteHistorico() {
        return nomeClienteHistorico;
    }

    public void setNomeClienteHistorico(String nomeClienteHistorico) {
        this.nomeClienteHistorico = nomeClienteHistorico;
    }

    public String getNomeAdvogadoHistorico() {
        return nomeAdvogadoHistorico;
    }

    public void setNomeAdvogadoHistorico(String nomeAdvogadoHistorico) {
        this.nomeAdvogadoHistorico = nomeAdvogadoHistorico;
    }

    public Status getStatus() {
        return status;
    }

    public void setStatus(Status status) {
        this.status = status;
    }

    public String getDescricao() {
        return descricao;
    }

    public void setDescricao(String descricao) {
        this.descricao = descricao;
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
