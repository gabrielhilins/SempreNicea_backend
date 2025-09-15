package com.projetoniceia.backend.exception.Usuario;

public class UsuarioNaoEncontradoException extends RuntimeException {
    public UsuarioNaoEncontradoException(String message) {
        super(message);
    }

    public UsuarioNaoEncontradoException() {
        super("Usuário não foi encontrado.");
    }
}
