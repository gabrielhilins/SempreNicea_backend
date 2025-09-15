package com.projetoniceia.backend.service.converters;

import com.projetoniceia.backend.dto.UsuarioDTO.UsuarioRequestDTO;
import com.projetoniceia.backend.dto.UsuarioDTO.UsuarioResponseDTO;
import com.projetoniceia.backend.exception.Usuario.UsuarioNaoEncontradoException;
import com.projetoniceia.backend.model.Projeto;
import com.projetoniceia.backend.model.Usuario;
import com.projetoniceia.backend.repository.UsuarioRepository;
import lombok.AllArgsConstructor;
import org.springframework.stereotype.Component;

import java.util.List;
import java.util.stream.Collectors;

@Component
@AllArgsConstructor
public class UsuarioDTOConverter {

    private final UsuarioRepository usuarioRepository;

    // Converte Usuario para UsuarioDTO
    public UsuarioResponseDTO modelParaDTO(Usuario usuario) {
        if (usuario == null) {
            return null;
        }

        UsuarioResponseDTO dto = new UsuarioResponseDTO();
        dto.setId(usuario.getId());
        dto.setNome(usuario.getNome());
        dto.setSobrenome(usuario.getSobrenome());
        dto.setEmail(usuario.getEmail());
        dto.setBio(usuario.getBio());
        dto.setContato(usuario.getContato());
        dto.setLocalizacao(usuario.getLocalizacao());
        dto.setFotoPerfil(usuario.getFotoPerfil());
        dto.setRole(usuario.getRole());
        dto.setProjetosFavoritosId(
                usuario.getProjetosFavoritos() != null
                        ? usuario.getProjetosFavoritos().stream()
                        .map(Projeto::getId)
                        .collect(Collectors.toList())
                        : List.of()
        );

        return dto;
    }

    // Converte UsuarioDTO para Usuario
    public Usuario dtoParaModel(UsuarioRequestDTO dto) {
        if (dto == null) {
            return null;
        }

        Usuario usuario = new Usuario();
        usuario.setId(dto.getId());
        usuario.setNome(dto.getNome());
        usuario.setSobrenome(dto.getSobrenome());
        usuario.setEmail(dto.getEmail());
        usuario.setSenha(dto.getSenha());
        usuario.setBio(dto.getBio());
        usuario.setContato(dto.getContato());
        usuario.setLocalizacao(dto.getLocalizacao());
        usuario.setFotoPerfil(dto.getFotoPerfil());
        usuario.setRole(dto.getRole());

        // verifica se o usuário existe
        if (dto.getId() != null) {
            usuarioRepository.findById(dto.getId())
                    .orElseThrow(
                            () -> new UsuarioNaoEncontradoException("Usuário não encontrado com o ID: " + dto.getId()));
        }

        return usuario;
    }
}
