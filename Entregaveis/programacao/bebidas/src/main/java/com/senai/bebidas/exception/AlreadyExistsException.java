package com.senai.bebidas.exception;

/**
 * Exceção lançada quando um recurso ja existe (ex.: login, email ou cnpj duplicado).
 * Responde com HTTP 409 (conflito de duplicidade).
 */
public class AlreadyExistsException extends RuntimeException {

    public AlreadyExistsException(String message) {
        super(message);
    }
}
