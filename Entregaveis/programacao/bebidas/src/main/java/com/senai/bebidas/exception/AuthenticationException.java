package com.senai.bebidas.exception;

public class AuthenticationException extends RuntimeException {

    public AuthenticationException(String mensagem) {
        super(mensagem);
    }
}
