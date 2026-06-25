package com.example.orquestador.dto;

public class SolicitudDesbloqueo {
    private String codigo;
    private String pin;

    public SolicitudDesbloqueo() {}

    public String getCodigo() {
        return codigo;
    }

    public void setCodigo(String codigo) {
        this.codigo = codigo;
    }

    public String getPin() {
        return pin;
    }

    public void setPin(String pin) {
        this.pin = pin;
    }
}
