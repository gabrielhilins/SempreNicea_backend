package com.projetoniceia.backend.exception.Noticia;

public class NoticiaNaoEncontradaException extends RuntimeException {
    public NoticiaNaoEncontradaException(String message) {
        super(message);
    }
}