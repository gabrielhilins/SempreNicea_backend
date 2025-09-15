package com.projetoniceia.backend.exception.Noticia;

public class NoticiaJaExistenteException extends RuntimeException {
    public NoticiaJaExistenteException(String message) {
        super(message);
    }
}