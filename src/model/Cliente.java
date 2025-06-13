package model;

public class Cliente {
    private int id;

    public Cliente(int id){
        this.id = id;
    }

    public int getId(){
        return id;
    }

    public void setId(int id) {
        this.id = id;
    }

    // public boolean solicitarProcesso() {
    //     if (this.getAcusado() && this.getIdade() >= 18) {
    //         System.out.println("Pedido feito pelo cliente " + this.getNome() + " encaminhado ao advogado de defesa");
    //     } else if (this.getAcusado() == false && this.getIdade() >= 18) {
    //         System.out.println("Pedido feito pelo cliente " + this.getNome() + " encaminhado ao advogado de acusacao");
    //     } else {
    //         System.out.println("Pedido feito pelo cliente " + this.getNome() + " negado por ter menos de 18 anos");
    //         this.processoAtivo = false;
    //         return false;
    //     }
    //     this.processoAtivo = true;
    //     return true;
    // }

    // public void solicitarEncerramento() {
    //     if (this.isProcessoAtivo()) {
    //         System.out.println("Pedido encerrado");
    //     } else {
    //         System.out.println("Nao ha nenhum processo ativo");
    //     }
    //     this.processoAtivo = false;
    // }

    // public void estadoProcesso() {
    //     if (this.isProcessoAtivo() == true) {
    //         System.out.println("O processo está em andamento");
    //     } else {
    //         System.out.println("O processo foi encerrado");
    //     }
    // }

}
