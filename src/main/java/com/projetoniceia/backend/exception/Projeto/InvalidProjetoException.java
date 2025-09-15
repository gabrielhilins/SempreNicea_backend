package com.projetoniceia.backend.exception.Projeto;

public class InvalidProjetoException extends RuntimeException {
    public InvalidProjetoException(String message) {
        super(message);
    }

    public InvalidProjetoException() {
        super("O projeto cadastrado não foi encontrado.");
    }
}
