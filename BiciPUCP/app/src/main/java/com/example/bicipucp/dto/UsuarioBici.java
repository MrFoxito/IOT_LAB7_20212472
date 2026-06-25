package com.example.bicipucp.dto;

public class UsuarioBici {
    private String nombre;
    private String correo;
    private String codigo;
    private String pin;
    private String status;
    private String iot_auth_token;
    private int desbloqueo_expira_en;
    private long timestamp_millis;
    private String foto_url;

    public UsuarioBici() {
    }

    public UsuarioBici(String nombre, String correo, String codigo, String pin, String status, String iot_auth_token, int desbloqueo_expira_en, long timestamp_millis) {
        this.nombre = nombre;
        this.correo = correo;
        this.codigo = codigo;
        this.pin = pin;
        this.status = status;
        this.iot_auth_token = iot_auth_token;
        this.desbloqueo_expira_en = desbloqueo_expira_en;
        this.timestamp_millis = timestamp_millis;
    }

    public String getNombre() { return nombre; }
    public void setNombre(String nombre) { this.nombre = nombre; }
    
    public String getCorreo() { return correo; }
    public void setCorreo(String correo) { this.correo = correo; }
    
    public String getCodigo() { return codigo; }
    public void setCodigo(String codigo) { this.codigo = codigo; }
    
    public String getPin() { return pin; }
    public void setPin(String pin) { this.pin = pin; }
    
    public String getStatus() { return status; }
    public void setStatus(String status) { this.status = status; }
    
    public String getIot_auth_token() { return iot_auth_token; }
    public void setIot_auth_token(String iot_auth_token) { this.iot_auth_token = iot_auth_token; }
    
    public int getDesbloqueo_expira_en() { return desbloqueo_expira_en; }
    public void setDesbloqueo_expira_en(int desbloqueo_expira_en) { this.desbloqueo_expira_en = desbloqueo_expira_en; }
    
    public long getTimestamp_millis() { return timestamp_millis; }
    public void setTimestamp_millis(long timestamp_millis) { this.timestamp_millis = timestamp_millis; }
    
    public String getFoto_url() { return foto_url; }
    public void setFoto_url(String foto_url) { this.foto_url = foto_url; }
}
