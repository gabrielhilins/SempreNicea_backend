package com.projetoniceia.backend.service;

import com.projetoniceia.backend.dto.AdminDTO.AdminRequestDTO;
import com.projetoniceia.backend.dto.AdminDTO.AdminResponseDTO;
import com.projetoniceia.backend.exception.Admin.AdminNaoEncontradoException;
import com.projetoniceia.backend.model.Admin;
import com.projetoniceia.backend.repository.AdminRepository;
import com.projetoniceia.backend.service.converters.AdminDTOConverter;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.stream.Collectors;

@Service
public class AdminService {
    @Autowired
    private AdminRepository adminRepository;

    @Autowired
    private AdminDTOConverter adminDTOConverter;

    private final PasswordEncoder passwordEncoder = new BCryptPasswordEncoder();
    @Autowired
    private ValidacaoEmailUnico validacaoEmailUnico;

    public AdminResponseDTO criarAdmin(AdminRequestDTO AdminRequestDTO) {
        validacaoEmailUnico.validarEmailUnico(AdminRequestDTO.getEmail());
        Admin Admin = adminDTOConverter.dtoParaModel(AdminRequestDTO);

        // Criptografar a senha antes de salvar
        String senhaCriptografada = passwordEncoder.encode(Admin.getSenha());
        Admin.setSenha(senhaCriptografada); // setando a senha criptografada

        Admin AdminSalvo = adminRepository.save(Admin);
        return adminDTOConverter.modelParaDTO(AdminSalvo);
    }

    // Deletar Admin
    public void deletarAdmin(Long id) {
        if (!adminRepository.existsById(id)) {
            throw new AdminNaoEncontradoException("Admin não encontrado com o ID: " + id);
        }
        adminRepository.deleteById(id);
    }

    // Listar todos os Admin
    public List<AdminResponseDTO> listarTodosAdmin() {
        List<Admin> Admin = adminRepository.findAll();
        return Admin.stream()
                .map(adminDTOConverter::modelParaDTO)
                .collect(Collectors.toList());
    }

    // Buscar admin por ID
    public AdminResponseDTO buscarAdminPorId(Long id) {
        Admin admin = adminRepository.findById(id)
                .orElseThrow(() -> new AdminNaoEncontradoException("Admin não encontrado"));

        return adminDTOConverter.modelParaDTO(admin);
    }

    // Atualizar admin
    public AdminResponseDTO atualizarAdmin(Long id, AdminRequestDTO adminRequestDTO) {
        Admin adminAtual = adminRepository.findById(id)
                .orElseThrow(() -> new AdminNaoEncontradoException("Admin não encontrado"));

        // Atualizar campos apenas se forem fornecidos no DTO
        if (adminRequestDTO.getNome() != null) {
            adminAtual.setNome(adminRequestDTO.getNome());
        }
        if (adminRequestDTO.getSobrenome() != null) {
            adminAtual.setSobrenome(adminRequestDTO.getSobrenome());
        }

        // Atualizar a senha se fornecida
        if (adminRequestDTO.getSenha() != null && !adminRequestDTO.getSenha().isEmpty()) {
            adminAtual.setSenha(passwordEncoder.encode(adminRequestDTO.getSenha()));
        }
        // Salvar as mudanças no admin
        Admin adminAtualizado = adminRepository.save(adminAtual);

        return adminDTOConverter.modelParaDTO(adminAtualizado);
    }

}
