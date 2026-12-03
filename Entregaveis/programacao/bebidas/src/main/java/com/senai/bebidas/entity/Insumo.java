package com.senai.bebidas.entity;

import com.senai.bebidas.exception.EstoqueInsuficienteException;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.Table;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;
import java.math.BigDecimal;

@Entity
@Table(name = "insumos")
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
public class Insumo {

    public enum UnidadeMedida {
        UN, KG, L
    }

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "id")
    private Long id;

    @Column(name = "nome", nullable = false, length = 150)
    private String nome;

    @Column(name = "unidade_medida", nullable = false)
    @Enumerated(EnumType.STRING)
    private UnidadeMedida unidadeMedida;

    @Column(name = "quantidade_atual", nullable = false, precision = 15, scale = 3)
    private BigDecimal quantidadeAtual = BigDecimal.ZERO;

    @Column(name = "estoque_minimo", nullable = false, precision = 15, scale = 3)
    private BigDecimal estoqueMinimo;

    @ManyToOne
    @JoinColumn(name = "fornecedor_id", nullable = false)
    private Fornecedor fornecedor;

    @Column(name = "ativo", nullable = false)
    private boolean ativo = true;

    public Insumo(String nome, UnidadeMedida unidadeMedida, BigDecimal estoqueMinimo, Fornecedor fornecedor) {
        this.nome = nome;
        this.unidadeMedida = unidadeMedida;
        this.estoqueMinimo = estoqueMinimo;
        this.fornecedor = fornecedor;
    }

    public BigDecimal movimentarEstoque(Movimentacao.Tipo tipo, BigDecimal quantidade) {
        if (tipo == Movimentacao.Tipo.ENTRADA) {
            this.quantidadeAtual = this.quantidadeAtual.add(quantidade);
            return this.quantidadeAtual;
        }

        BigDecimal novoSaldo = this.quantidadeAtual.subtract(quantidade);
        if (novoSaldo.compareTo(BigDecimal.ZERO) < 0) {
            throw new EstoqueInsuficienteException("Quantidade solicitada superior ao estoque disponível");
        }
        this.quantidadeAtual = novoSaldo;
        return this.quantidadeAtual;
    }
}
