package model;
// Classe que representa um usuário do sistema, podendo ser cliente, advogado ou administrador
public class Usuario {
    private int id;
    private String nome;
    private int idade;        
    private String telefone;    
    private String endereco;    
    private String nomeUsuario; 
    private String senha;       
    private String tipo; // tipo do usuário (ex: cliente, advogado, admin)

    // Construtor completo com id
    public Usuario(int id, String nome, String endereco, String telefone, int idade, String nomeUsuario, String senha, String tipo){
        this.id = id;
        this.nome = nome;
        this.endereco = endereco;
        this.telefone = telefone;
        this.idade = idade;
        this.nomeUsuario = nomeUsuario;
        this.senha = senha;
        this.tipo = tipo;
    }
    
    // Construtor para criação sem id (ex: antes de salvar no banco)
    public Usuario(String nome, String telefone, String endereco, int idade, String nomeUsuario, String senha, String tipo){
        this.nome = nome;
        this.telefone = telefone;
        this.endereco = endereco;
        this.idade = idade;
        this.nomeUsuario = nomeUsuario;
        this.senha = senha;
        this.tipo = tipo;
    }

    public int getId() {
        return id;
    }

    public void setId(int id) {
        this.id = id;
    }

    public String getNome() {
        return nome;
    }

    public void setNome(String nome) {
        this.nome = nome;
    }

    public int getIdade() {
        return idade;
    }

    public void setIdade(int idade) {
        this.idade = idade;
    }

    public String getTelefone() {
        return telefone;
    }

    public void setTelefone(String telefone) {
        this.telefone = telefone;
    }

    public String getEndereco() {
        return endereco;
    }

    public void setEndereco(String endereco) {
        this.endereco = endereco;
    }

    public String getNomeUsuario() {
        return nomeUsuario;
    }

    public void setNomeUsuario(String nomeUsuario) {
        this.nomeUsuario = nomeUsuario;
    }

    public String getSenha() {
        return senha;
    }

    public void setSenha(String senha) {
        this.senha = senha;
    }

    public String getTipo() {
        return tipo;
    }

    public void setTipo(String tipo) {
        this.tipo = tipo;
    }

    
}
