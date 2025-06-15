package model;

public class ListaAdvogado {
    private int id;
    private String nome;
    private String especializacao;
    
    public ListaAdvogado(int id, String nome, String especializacao) {
        this.id = id;
        this.nome = nome;
        this.especializacao = especializacao;
    }

    public int getId() {
        return id;
    }

    public String getNome() {
        return nome;
    }

    public String getEspecializacao() {
        return especializacao;
    }
    
}
