package com.projetoniceia.backend.exception.Login;

public class CredenciaisInvalidasException extends RuntimeException{
    public CredenciaisInvalidasException(String message) {
        super(message);
    }
}
