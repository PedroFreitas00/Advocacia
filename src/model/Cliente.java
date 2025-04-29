package model;

public class Cliente {
    private String nome;
    private int idade;
    private String endereco;
    private boolean acusado;
    private boolean processoAtivo;
    private String tipoProcesso;
    
    
    public Cliente(String nome, int idade, String endereco, boolean acusado, String tipoProcesso){
        this.nome = nome;
        this.idade = idade;
        this.endereco = endereco;
        this. acusado = acusado;
        this.tipoProcesso = tipoProcesso;
        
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

    public String getEndereco() {
        return endereco;
    }

    public void setEndereco(String endereco) {
        this.endereco = endereco;
    }

    public boolean getAcusado() {
        return acusado;
    }

    public void setAcusado(boolean acusado) {
        this.acusado = acusado;
        
    }
    
    public boolean isProcessoAtivo(){
        return processoAtivo;
    }
    public void setProcessoAtivo(boolean processoAtivo){
        this.processoAtivo = processoAtivo;
    }

    public String getTipoProcesso() {
        return tipoProcesso;
    }

    public void setTipoProcesso(String tipoProcesso) {
        this.tipoProcesso = tipoProcesso;
    }
    

    public boolean solicitarProcesso(){
        if(this.getAcusado() && this.getIdade() >= 18){
            System.out.println("Pedido feito pelo cliente " + this.getNome() + " encaminhado ao advogado de defesa");
        }else if(this.getAcusado() == false && this.getIdade() >= 18){
            System.out.println("Pedido feito pelo cliente " + this.getNome() + " encaminhado ao advogado de acusacao");
        }else{
            System.out.println("Pedido feito pelo cliente " + this.getNome() + " negado por ter menos de 18 anos");
            this.processoAtivo = false;
            return false;
        }
        this.processoAtivo = true;
        return true;
    }

    public void solicitarEncerramento(){
        if(this.isProcessoAtivo()){
            System.out.println("Pedido encerrado");
        }else{
            System.out.println("Nao ha nenhum processo ativo");
        }
        this.processoAtivo = false;
    }
    
    public void estadoProcesso(){
        if(this.isProcessoAtivo() == true){
            System.out.println("O processo está em andamento");
        }else{
            System.out.println("O processo foi encerrado");
        }
    }
    
}
