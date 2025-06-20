package model;

// Classe para notificações relacionadas a processos e usuários
public class Notificacao {
    private int id;
    private int processoId;
    private int usuarioId;
    private String mensagem;
    private boolean visto; // Flag indicando se a notificação foi visualizada

    public Notificacao(int id, int processoId, int usuarioId, String mensagem, boolean visto){
        this.id = id;
        this.processoId = processoId;
        this.mensagem = mensagem;
        this.visto = visto;
    }

    public int getId() {
        return id;
    }

    public int getProcessoId() {
        return processoId;
    }

    public int getUsuarioId() {
        return usuarioId;
    }

    public String getMensagem() {
        return mensagem;
    }

    public boolean isVisto() {
        return visto;
    }
    
}
