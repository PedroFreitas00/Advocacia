package model;

import model.Enums.Especializacao;

public class Advogado {
    private int id;
    Especializacao esp; // Enum da especialização

    public Advogado(int id, Especializacao esp) {
        this.id = id;
        this.esp = esp;
    }

    public int getId() {
        return id;
    }

    public void setId(int id) {
        this.id = id;
    }

    public Especializacao getEsp() {
        return esp;
    }

    public void setEsp(Especializacao esp) {
        this.esp = esp;
    }

}
