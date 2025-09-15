package com.projetoniceia.backend.service;

import com.projetoniceia.backend.exception.Login.EmailEmUsoException;
import com.projetoniceia.backend.repository.AdminRepository;
import com.projetoniceia.backend.repository.MembroRepository;
import com.projetoniceia.backend.repository.UsuarioRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

@Service
public class ValidacaoEmailUnico {

    @Autowired
    private AdminRepository adminRepository;
    @Autowired
    private UsuarioRepository usuarioRepository;
    @Autowired
    private MembroRepository membroRepository;

    public void validarEmailUnico(String email) {
        if (usuarioRepository.findByEmail(email) != null ||
                membroRepository.findByEmail(email) != null ||
                adminRepository.findByEmail(email) != null) {
            throw new EmailEmUsoException("E-mail já está em uso!.");
        }
    }
}
