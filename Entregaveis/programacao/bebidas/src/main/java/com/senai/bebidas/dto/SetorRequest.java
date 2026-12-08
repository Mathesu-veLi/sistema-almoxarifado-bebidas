package com.senai.bebidas.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;

public class SetorRequest {

    @NotBlank(message = "O campo nome é obrigatório")
    private String nome;

    private String descricao;

    /** Obrigatório no PUT; validado no Service. */
    @NotNull(message = "O campo ativo é obrigatório")
    private Boolean ativo;

    public SetorRequest() {
    }

    public String getNome() {
        return nome;
    }

    public void setNome(String nome) {
        this.nome = nome;
    }

    public String getDescricao() {
        return descricao;
    }

    public void setDescricao(String descricao) {
        this.descricao = descricao;
    }

    public Boolean getAtivo() {
        return ativo;
    }

    public void setAtivo(Boolean ativo) {
        this.ativo = ativo;
    }
}
