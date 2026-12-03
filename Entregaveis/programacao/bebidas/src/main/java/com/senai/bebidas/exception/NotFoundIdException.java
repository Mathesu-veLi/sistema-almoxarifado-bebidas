package com.senai.bebidas.exception;

/**
 * Exceção lançada quando um recurso não é encontrado pelo ID informado.
 * Aplica-se a qualquer entidade: usuario, insumo, setor, fornecedor, etc.
 * Responde com HTTP 404.
 */
public class NotFoundIdException extends RuntimeException {

    public NotFoundIdException(String message) {
        super(message);
    }
}
