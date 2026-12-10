package com.senai.bebidas.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

public class UsuarioUpdateRequest {

    @NotBlank(message = "O campo nome é obrigatório")
    @Size(max = 150, message = "O nome deve ter no máximo 150 caracteres")
    private String nome;

    @NotBlank(message = "O campo login é obrigatório")
    @Size(max = 50, message = "O login deve ter no máximo 50 caracteres")
    private String login;

    /** Obrigatório no PUT (contrato); permite reativação quando true. */
    @NotNull(message = "O campo ativo é obrigatório")
    private Boolean ativo;

    public UsuarioUpdateRequest() {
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

    public Boolean getAtivo() {
        return ativo;
    }

    public void setAtivo(Boolean ativo) {
        this.ativo = ativo;
    }
}
