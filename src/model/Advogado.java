package model;



public class Advogado{
    private String nome;
    Especializacao esp;
    
    
    public Advogado(String nome, Especializacao esp){
        this.nome = nome;
        this.esp = esp;
    }
     
     
    public String getNome() {
        return nome;
    }

    public void setNome(String nome) {
        this.nome = nome;
    }

    

   
    public void verificarSolicitacao(Cliente cliente){
        
        if(cliente.isProcessoAtivo() == true && this.podeAtuar(cliente.getTipoProcesso())){ 
            System.out.println("O advogado " + this.getNome() + 
                    " esta analisando a solicitacao do cliente " + cliente.getNome());
            System.out.println("Processo aceito");
        }else if(cliente.isProcessoAtivo() == true && !this.podeAtuar(cliente.getTipoProcesso())){
            System.out.println("O advogado " + this.getNome() + 
                    " esta analisando a solicitacao do cliente " + cliente.getNome());
            System.out.println("Processo negado advogado atua em area diferente");
        }else if(cliente.isProcessoAtivo() == false && cliente.getIdade() <= 18){
            System.out.println("Processo negado pelo cliente " + cliente.getNome() + " ter menos de 18 anos");
        }
        else{
            System.out.println("Processo negado erro na solicitacao");
        }
    }
    
    public void encerrarProcesso(Cliente cliente){
        System.out.println("Processo resolvido e encerrado");
        if(cliente.isProcessoAtivo() == false){
            System.out.println("Processo encerrado devido solicitacao do cliente " + cliente.getNome());
        }
    }

    public boolean podeAtuar(String tipoProcesso){
        switch(esp){
            case Especializacao.direitoCivil: {
                return tipoProcesso.equals("Divorcio") || tipoProcesso.equals("Inventario") 
                        || tipoProcesso.equals("Contratos");
            }
            case Especializacao.direitoCriminal: {
                return tipoProcesso.equals("habea Corpus") || tipoProcesso.equals("Defesa Criminal");
            } 
            case Especializacao.direitoDoTrabalho: {
                return tipoProcesso.equals("Reclamacao Trabalhista") 
                        || tipoProcesso.equals ("Acidente do Trabalho");
            }
        }
        return false;
    }
    

}
