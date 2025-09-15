package com.projetoniceia.backend.exception.Membro;

public class MembroNaoEncontradoException extends RuntimeException {
    public MembroNaoEncontradoException(String message) {
        super(message);
    }
}