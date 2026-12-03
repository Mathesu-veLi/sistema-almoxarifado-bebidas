package com.senai.bebidas.exception;

/**
 * Exceção lançada quando se tenta realizar uma operação em uma entidade inativa
 * (ex.: insumo ou setor inativo). Diferencia-se pela mensagem informada.
 * Responde com HTTP 409.
 */
public class EntidadeInativaException extends RuntimeException {

    public EntidadeInativaException(String message) {
        super(message);
    }
}
