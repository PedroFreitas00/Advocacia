package model;

public class Notificacao {
    private int id;
    private int processoId;
    private int usuarioId;
    private String mensagem;
    private boolean visto;

    public Notificacao(int id, int processoId, int usuarioId, String mensagem, boolean visto){
        this.id = id;
        this.processoId = processoId;
        this.mensagem = mensagem;
        this.visto = visto;
    }

    public int getId() {
        return id;
    }

    public void setId(int id) {
        this.id = id;
    }

    public int getProcessoId() {
        return processoId;
    }

    public void setProcessoId(int processoId) {
        this.processoId = processoId;
    }

    public int getUsuarioId() {
        return usuarioId;
    }

    public void setUsuarioId(int usuarioId) {
        this.usuarioId = usuarioId;
    }

    public String getMensagem() {
        return mensagem;
    }

    public void setMensagem(String mensagem) {
        this.mensagem = mensagem;
    }

    public boolean isVisto() {
        return visto;
    }

    public void setVisto(boolean visto) {
        this.visto = visto;
    }

    
}
