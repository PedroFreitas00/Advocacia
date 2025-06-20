package model;

import java.time.LocalDate;

import model.Enums.Especializacao;
import model.Enums.Status;

// Classe auxiliar para listar processos relacionados a clientes na interface
public class ListaProcessoCliente {
    
    private Integer id;
    private String nomeAdvogado;
    private Especializacao especializacaoAdvogado;
    private String descricao;
    private Status status;
    private LocalDate dataSolicitacao;
    
    public ListaProcessoCliente(Integer id, String nomeAdvogado, Especializacao especializacaoAdvogado,
            String descricao, Status status, LocalDate dataSolicitacao) {
        this.id = id;
        this.nomeAdvogado = nomeAdvogado;
        this.especializacaoAdvogado = especializacaoAdvogado;
        this.descricao = descricao;
        this.status = status;
        this.dataSolicitacao = dataSolicitacao;
    }

    public Integer getId() {
        return id;
    }

    public void setId(Integer id) {
        this.id = id;
    }

    public String getNomeAdvogado() {
        return nomeAdvogado;
    }

    public void setNomeAdvogado(String nomeAdvogado) {
        this.nomeAdvogado = nomeAdvogado;
    }

    public Especializacao getEspecializacaoAdvogado() {
        return especializacaoAdvogado;
    }

    public void setEspecializacaoAdvogado(Especializacao especializacaoAdvogado) {
        this.especializacaoAdvogado = especializacaoAdvogado;
    }

    public String getDescricao() {
        return descricao;
    }

    public void setDescricao(String descricao) {
        this.descricao = descricao;
    }

    public Status getStatus() {
        return status;
    }

    public void setStatus(Status status) {
        this.status = status;
    }

    public LocalDate getDataSolicitacao() {
        return dataSolicitacao;
    }

    public void setDataSolicitacao(LocalDate dataSolicitacao) {
        this.dataSolicitacao = dataSolicitacao;
    }

    
}
