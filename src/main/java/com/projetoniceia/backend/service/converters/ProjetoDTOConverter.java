package com.projetoniceia.backend.service.converters;

import com.projetoniceia.backend.model.Usuario;
import com.projetoniceia.backend.dto.ProjetoDTO.ProjetoDTO;
import com.projetoniceia.backend.exception.Membro.MembroNaoEncontradoException;
import com.projetoniceia.backend.model.Projeto;
import com.projetoniceia.backend.model.Membro;
import com.projetoniceia.backend.model.AreasTematicas;
import com.projetoniceia.backend.repository.MembroRepository;
import com.projetoniceia.backend.repository.AreasTematicasRepository;
import lombok.AllArgsConstructor;
import org.springframework.stereotype.Component;

import java.util.List;
import java.util.stream.Collectors;

@Component
@AllArgsConstructor
public class ProjetoDTOConverter {

    private final MembroRepository membroRepository;
    private final AreasTematicasRepository areasTematicasRepository;

    // Converte Projeto para ProjetoDTO
    public ProjetoDTO modelParaDTO(Projeto projeto) {
        if (projeto == null) {
            return null;
        }

        ProjetoDTO dto = new ProjetoDTO();
        dto.setId(projeto.getId());
        dto.setTitulo(projeto.getTitulo());
        dto.setDescricao(projeto.getDescricao());
        dto.setImagem(projeto.getImagem());
        dto.setArquivo(projeto.getArquivo());
        dto.setDataPublicado(projeto.getDataPublicado());
        dto.setStatus(projeto.getStatus());

        // Atribui o nome completo do publicador
        if (projeto.getPublicador() != null) {
            dto.setPublicadorNomeESobrenome(projeto.getPublicador().getNomeCompleto());
        }

        // Atribui os nomes completos dos contribuintes
        dto.setContribuidoresNomeESobrenome(projeto.getContribuidores().stream()
                .map(Membro::getNomeCompleto)
                .collect(Collectors.toList()));

        // Atribui o ID e o titulo da área temática
        if (projeto.getAreaTematica() != null) {
            dto.setAreaTematicaId(projeto.getAreaTematica().getId());
            dto.setAreaTematicaTitulo(projeto.getAreaTematica().getTitulo());
        }

        dto.setFavoritadoPorUsuariosId(
                projeto.getFavoritadoPorUsuarios() != null
                        ? projeto.getFavoritadoPorUsuarios().stream().map(Usuario::getId).collect(Collectors.toList())
                        : List.of()
        );
        dto.setFavoritadoPorMembrosId(
                projeto.getFavoritadoPorMembros() != null
                        ? projeto.getFavoritadoPorMembros().stream().map(Membro::getId).collect(Collectors.toList())
                        : List.of()
        );
        return dto;
    }

    // Converte ProjetoDTO para Projeto
    public Projeto dtoParaModel(ProjetoDTO dto) {
        if (dto == null) {
            return null;
        }

        Projeto projeto = new Projeto();
        projeto.setId(dto.getId());
        projeto.setTitulo(dto.getTitulo());
        projeto.setDescricao(dto.getDescricao());
        projeto.setImagem(dto.getImagem());
        projeto.setArquivo(dto.getArquivo());
        projeto.setDataPublicado(dto.getDataPublicado());

        // Atribui o publicador a partir do ID
        if (dto.getPublicadorId() != null) {
            Membro publicador = membroRepository.findById(dto.getPublicadorId())
                    .orElseThrow(() -> new MembroNaoEncontradoException("Publicador com ID " + dto.getPublicadorId() + " não encontrado."));
            projeto.setPublicador(publicador);
        }

        // Atribui a lista de contribuintes a partir dos IDs
        if (dto.getContribuidoresId() != null && !dto.getContribuidoresId().isEmpty()) {
            List<Membro> contribuintes = dto.getContribuidoresId().stream()
                    .map(id -> membroRepository.findById(id)
                            .orElseThrow(() -> new MembroNaoEncontradoException("Contribuidor com ID " + id + " não encontrado.")))
                    .collect(Collectors.toList());
            projeto.setContribuidores(contribuintes);
        } else {
            projeto.setContribuidores(List.of());
        }

        // Atribui a área temática a partir do ID
        if (dto.getAreaTematicaId() != null) {
            System.out.println("Buscando área temática com ID: " + dto.getAreaTematicaId());
            AreasTematicas areaTematica = areasTematicasRepository.findById(dto.getAreaTematicaId())
                    .orElseThrow(() -> new IllegalArgumentException("Área Temática com ID " + dto.getAreaTematicaId() + " não encontrada."));
            projeto.setAreaTematica(areaTematica);
        } else {
            throw new IllegalArgumentException("Área Temática é obrigatória para criar um projeto.");
        }

        return projeto;
    }
}