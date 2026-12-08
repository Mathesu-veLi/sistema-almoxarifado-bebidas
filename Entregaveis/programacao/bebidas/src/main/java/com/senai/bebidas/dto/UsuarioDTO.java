package com.senai.bebidas.dto;

public class UsuarioDTO {

    private Long id;
    private String nome;
    private String login;
    private boolean ativo;

    public UsuarioDTO() {
    }

    public UsuarioDTO(Long id, String nome, String login, boolean ativo) {
        this.id = id;
        this.nome = nome;
        this.login = login;
        this.ativo = ativo;
    }

    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public String getNome() {
        return nome;
    }

    public void setNome(String nome) {
        this.nome = nome;
    }

    public String getLogin() {
        return login;
    }

    public void setLogin(String login) {
        this.login = login;
    }

    public boolean isAtivo() {
        return ativo;
    }

    public void setAtivo(boolean ativo) {
        this.ativo = ativo;
    }
}
