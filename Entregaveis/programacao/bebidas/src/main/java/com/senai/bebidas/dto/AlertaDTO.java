package com.senai.bebidas.dto;

import java.math.BigDecimal;

public class AlertaDTO {

    private Long insumoId;
    private String nome;
    private BigDecimal quantidadeAtual;
    private BigDecimal estoqueMinimo;
    private String situacao = "CRITICO";

    public AlertaDTO() {
    }

    public AlertaDTO(Long insumoId, String nome, BigDecimal quantidadeAtual, BigDecimal estoqueMinimo, String situacao) {
        this.insumoId = insumoId;
        this.nome = nome;
        this.quantidadeAtual = quantidadeAtual;
        this.estoqueMinimo = estoqueMinimo;
        this.situacao = situacao;
    }

    public Long getInsumoId() {
        return insumoId;
    }

    public void setInsumoId(Long insumoId) {
        this.insumoId = insumoId;
    }

    public String getNome() {
        return nome;
    }

    public void setNome(String nome) {
        this.nome = nome;
    }

    public BigDecimal getQuantidadeAtual() {
        return quantidadeAtual;
    }

    public void setQuantidadeAtual(BigDecimal quantidadeAtual) {
        this.quantidadeAtual = quantidadeAtual;
    }

    public BigDecimal getEstoqueMinimo() {
        return estoqueMinimo;
    }

    public void setEstoqueMinimo(BigDecimal estoqueMinimo) {
        this.estoqueMinimo = estoqueMinimo;
    }

    public String getSituacao() {
        return situacao;
    }

    public void setSituacao(String situacao) {
        this.situacao = situacao;
    }
}
