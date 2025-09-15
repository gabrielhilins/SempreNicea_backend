package com.projetoniceia.backend.exception;

import com.projetoniceia.backend.exception.Login.EmailEmUsoException;
import com.projetoniceia.backend.exception.Noticia.NoticiaNaoEncontradaException;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;

@RestControllerAdvice
public class GlobalExceptionHandler {

    // Captura erros de argumentos inválidos (ex.: validação)
    @ExceptionHandler(IllegalArgumentException.class)
    public ResponseEntity<String> handleIllegalArgumentException(IllegalArgumentException ex) {
        return ResponseEntity.badRequest().body("Erro de validação: " + ex.getMessage());
    }

    // Captura exceções personalizadas, como NoticiaNaoEncontradaException
    @ExceptionHandler(NoticiaNaoEncontradaException.class)
    public ResponseEntity<String> handleNoticiaNaoEncontradaException(NoticiaNaoEncontradaException ex) {
        return ResponseEntity.status(404).body(ex.getMessage());
    }

    // Captura qualquer outra exceção genérica
    @ExceptionHandler(Exception.class)
    public ResponseEntity<String> handleException(Exception ex) {
        ex.printStackTrace(); // Log completo do erro
        return ResponseEntity.status(500).body("Erro interno do servidor.");
    }

    @ExceptionHandler(EmailEmUsoException.class)
    public ResponseEntity<String> handleEmailJaEmUsoException(EmailEmUsoException ex) {
        // Retorna o erro 400 (Bad Request) com a mensagem personalizada
        return new ResponseEntity<>(ex.getMessage(), HttpStatus.BAD_REQUEST);
    }
}
