package com.senai.bebidas.exception;

/**
 * Exceção lançada quando um campo unico ja esta cadastrado (ex.: login, email, cnpj).
 * Responde com HTTP 409 (conflito de duplicidade).
 */
public class EntidadeDuplicadaException extends RuntimeException {

    public EntidadeDuplicadaException(String message) {
        super(message);
    }
}
