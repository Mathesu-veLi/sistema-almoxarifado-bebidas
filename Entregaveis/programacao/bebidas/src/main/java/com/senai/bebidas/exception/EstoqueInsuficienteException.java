package com.senai.bebidas.exception;

/**
 * Exceção lançada quando uma saida de estoque deixaria o saldo do insumo negativo.
 * Responde com HTTP 409 (conflito de estado/regra de negocio).
 */
public class EstoqueInsuficienteException extends RuntimeException {

    public EstoqueInsuficienteException(String message) {
        super(message);
    }
}
