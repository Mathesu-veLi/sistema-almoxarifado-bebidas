package com.senai.bebidas.dto;

import jakarta.validation.constraints.Digits;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;
import jakarta.validation.constraints.Size;
import java.math.BigDecimal;
import java.time.LocalDate;

/**
 * DTO de entrada para registrar uma Movimentacao.
 * Nao recebe usuarioId (vem do JWT) nem saldoAnterior/saldoAtual (calculados pelo servidor).
 */
public class MovimentacaoRequest {

    @NotNull(message = "O campo insumoId é obrigatório")
    private Long insumoId;

    @NotNull(message = "O campo tipo é obrigatório")
    private String tipo;

    @NotNull(message = "O campo quantidade é obrigatório")
    @Positive(message = "A quantidade deve ser maior que zero")
    @Digits(integer = 12, fraction = 3, message = "A quantidade deve ter no máximo 3 casas decimais")
    private BigDecimal quantidade;

    private Long setorId;

    @NotNull(message = "O campo dataMovimentacao é obrigatório")
    private LocalDate dataMovimentacao;

    @Size(max = 50, message = "O lote deve ter no máximo 50 caracteres")
    private String lote;

    private LocalDate validade;

    public MovimentacaoRequest() {
    }

    public Long getInsumoId() {
        return insumoId;
    }

    public void setInsumoId(Long insumoId) {
        this.insumoId = insumoId;
    }

    public String getTipo() {
        return tipo;
    }

    public void setTipo(String tipo) {
        this.tipo = tipo;
    }

    public BigDecimal getQuantidade() {
        return quantidade;
    }

    public void setQuantidade(BigDecimal quantidade) {
        this.quantidade = quantidade;
    }

    public Long getSetorId() {
        return setorId;
    }

    public void setSetorId(Long setorId) {
        this.setorId = setorId;
    }

    public LocalDate getDataMovimentacao() {
        return dataMovimentacao;
    }

    public void setDataMovimentacao(LocalDate dataMovimentacao) {
        this.dataMovimentacao = dataMovimentacao;
    }

    public String getLote() {
        return lote;
    }

    public void setLote(String lote) {
        this.lote = lote;
    }

    public LocalDate getValidade() {
        return validade;
    }

    public void setValidade(LocalDate validade) {
        this.validade = validade;
    }
}
