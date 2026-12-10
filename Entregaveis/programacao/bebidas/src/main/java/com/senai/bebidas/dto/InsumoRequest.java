package com.senai.bebidas.dto;

import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.Digits;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Size;
import java.math.BigDecimal;

public class InsumoRequest {

    @NotBlank(message = "O campo nome é obrigatório")
    @Size(max = 150, message = "O nome deve ter no máximo 150 caracteres")
    private String nome;

    @NotBlank(message = "O campo unidadeMedida é obrigatório")
    @Pattern(regexp = "UN|KG|L", message = "A unidadeMedida deve ser UN, KG ou L")
    private String unidadeMedida;

    @NotNull(message = "O campo estoqueMinimo é obrigatório")
    @DecimalMin(value = "0.0", message = "O estoqueMinimo não pode ser negativo")
    @Digits(integer = 12, fraction = 3, message = "O estoqueMinimo deve ter no máximo 3 casas decimais")
    private BigDecimal estoqueMinimo;

    @NotNull(message = "O campo fornecedorId é obrigatório")
    private Long fornecedorId;

    private Boolean ativo;

    public InsumoRequest() {
    }

    public String getNome() {
        return nome;
    }

    public void setNome(String nome) {
        this.nome = nome;
    }

    public String getUnidadeMedida() {
        return unidadeMedida;
    }

    public void setUnidadeMedida(String unidadeMedida) {
        this.unidadeMedida = unidadeMedida;
    }

    public BigDecimal getEstoqueMinimo() {
        return estoqueMinimo;
    }

    public void setEstoqueMinimo(BigDecimal estoqueMinimo) {
        this.estoqueMinimo = estoqueMinimo;
    }

    public Long getFornecedorId() {
        return fornecedorId;
    }

    public void setFornecedorId(Long fornecedorId) {
        this.fornecedorId = fornecedorId;
    }

    public Boolean getAtivo() {
        return ativo;
    }

    public void setAtivo(Boolean ativo) {
        this.ativo = ativo;
    }
}
