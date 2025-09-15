package com.projetoniceia.backend.exception.Usuario;

public class SenhaNulaOuVaziaException extends RuntimeException{
    public SenhaNulaOuVaziaException(String message) {
        super(message);
    }
}
