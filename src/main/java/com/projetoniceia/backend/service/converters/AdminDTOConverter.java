package com.projetoniceia.backend.service.converters;

import org.springframework.stereotype.Component;

import com.projetoniceia.backend.dto.AdminDTO.AdminRequestDTO;
import com.projetoniceia.backend.dto.AdminDTO.AdminResponseDTO;
import com.projetoniceia.backend.exception.Admin.AdminNaoEncontradoException;
import com.projetoniceia.backend.model.Admin;
import com.projetoniceia.backend.repository.AdminRepository;

import lombok.AllArgsConstructor;

@Component
@AllArgsConstructor
public class AdminDTOConverter {

    private final AdminRepository adminRepository;

    // Converte Admin para AdminResponseDTO
    public AdminResponseDTO modelParaDTO(Admin admin) {
        if (admin == null) {
            return null;
        }

        AdminResponseDTO dto = new AdminResponseDTO();
        dto.setId(admin.getId());
        dto.setNome(admin.getNome());
        dto.setSobrenome(admin.getSobrenome());
        dto.setEmail(admin.getEmail());
        dto.setRole(admin.getRole());
        return dto;
    }


    // Converte AdminRequestDTO para Admin
    public Admin dtoParaModel(AdminRequestDTO dto) {
        if (dto == null) {
            return null;
        }

        Admin admin = new Admin();
        admin.setId(dto.getId());
        admin.setNome(dto.getNome());
        admin.setSobrenome(dto.getSobrenome());
        admin.setEmail(dto.getEmail());
        admin.setSenha(dto.getSenha());
        admin.setRole(dto.getRole());

        // Verifica se o admin existe para cenários de atualização
        if (dto.getId() != null) {
            adminRepository.findById(dto.getId())
                    .orElseThrow(() -> new AdminNaoEncontradoException("Admin não encontrado com o ID: " + dto.getId()));
        }

        return admin;
    }

}
