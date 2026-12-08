package com.senai.bebidas.dto;

public class LoginResponse {

    private String token;
    private String tipo = "Bearer";
    private Long expiraEm = 3600L;

    public LoginResponse() {
    }

    public LoginResponse(String token, String tipo, Long expiraEm) {
        this.token = token;
        this.tipo = tipo;
        this.expiraEm = expiraEm;
    }

    public String getToken() {
        return token;
    }

    public void setToken(String token) {
        this.token = token;
    }

    public String getTipo() {
        return tipo;
    }

    public void setTipo(String tipo) {
        this.tipo = tipo;
    }

    public Long getExpiraEm() {
        return expiraEm;
    }

    public void setExpiraEm(Long expiraEm) {
        this.expiraEm = expiraEm;
    }
}
