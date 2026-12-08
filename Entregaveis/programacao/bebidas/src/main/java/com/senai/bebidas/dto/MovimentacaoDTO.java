package com.senai.bebidas.dto;

import com.fasterxml.jackson.annotation.JsonFormat;
import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.OffsetDateTime;

public class MovimentacaoDTO {

    private Long id;
    private Long insumoId;
    private String tipo;
    private BigDecimal quantidade;
    private Long setorId;
    private Long usuarioId;
    private LocalDate dataMovimentacao;

    @JsonFormat(shape = JsonFormat.Shape.STRING, pattern = "yyyy-MM-dd'T'HH:mm:ssXXX")
    private OffsetDateTime dataRegistro;

    private String lote;
    private LocalDate validade;
    private BigDecimal saldoAnterior;
    private BigDecimal saldoAtual;

    public MovimentacaoDTO() {
    }

    public MovimentacaoDTO(Long id, Long insumoId, String tipo, BigDecimal quantidade, Long setorId, Long usuarioId,
                           LocalDate dataMovimentacao, OffsetDateTime dataRegistro, String lote, LocalDate validade,
                           BigDecimal saldoAnterior, BigDecimal saldoAtual) {
        this.id = id;
        this.insumoId = insumoId;
        this.tipo = tipo;
        this.quantidade = quantidade;
        this.setorId = setorId;
        this.usuarioId = usuarioId;
        this.dataMovimentacao = dataMovimentacao;
        this.dataRegistro = dataRegistro;
        this.lote = lote;
        this.validade = validade;
        this.saldoAnterior = saldoAnterior;
        this.saldoAtual = saldoAtual;
    }

    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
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

    public Long getUsuarioId() {
        return usuarioId;
    }

    public void setUsuarioId(Long usuarioId) {
        this.usuarioId = usuarioId;
    }

    public LocalDate getDataMovimentacao() {
        return dataMovimentacao;
    }

    public void setDataMovimentacao(LocalDate dataMovimentacao) {
        this.dataMovimentacao = dataMovimentacao;
    }

    public OffsetDateTime getDataRegistro() {
        return dataRegistro;
    }

    public void setDataRegistro(OffsetDateTime dataRegistro) {
        this.dataRegistro = dataRegistro;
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

    public BigDecimal getSaldoAnterior() {
        return saldoAnterior;
    }

    public void setSaldoAnterior(BigDecimal saldoAnterior) {
        this.saldoAnterior = saldoAnterior;
    }

    public BigDecimal getSaldoAtual() {
        return saldoAtual;
    }

    public void setSaldoAtual(BigDecimal saldoAtual) {
        this.saldoAtual = saldoAtual;
    }
}
