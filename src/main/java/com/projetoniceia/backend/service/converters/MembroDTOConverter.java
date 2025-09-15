package com.projetoniceia.backend.service.converters;

import com.projetoniceia.backend.dto.FormacaoAcademicaDTO.FormacaoAcademicaDTO;
import com.projetoniceia.backend.model.*;
import org.springframework.stereotype.Component;

import com.projetoniceia.backend.dto.MembroDTO.MembroRequestDTO;
import com.projetoniceia.backend.dto.MembroDTO.MembroResponseDTO;
import com.projetoniceia.backend.exception.Membro.MembroNaoEncontradoException;
import com.projetoniceia.backend.repository.EventosRepository;
import com.projetoniceia.backend.repository.MembroRepository;
import com.projetoniceia.backend.repository.NoticiaRepository;
import com.projetoniceia.backend.repository.ProjetoRepository;

import lombok.AllArgsConstructor;

import java.util.List;
import java.util.stream.Collectors;

@Component
@AllArgsConstructor
public class MembroDTOConverter {

    private final MembroRepository membroRepository;
    private final ProjetoRepository projetoRepository;
    private final EventosRepository eventosRepository;
    private final NoticiaRepository noticiaRepository;

    // Converte Membro para MembroResponseDTO
    public MembroResponseDTO modelParaDTO(Membro membro) {
        if (membro == null) {
            return null;
        }

        MembroResponseDTO dto = new MembroResponseDTO();
        dto.setId(membro.getId());
        dto.setNome(membro.getNome());
        dto.setSobrenome(membro.getSobrenome());
        dto.setEmail(membro.getEmail());
        dto.setBio(membro.getBio());
        dto.setContato(membro.getContato());
        dto.setLocalizacao(membro.getLocalizacao());
        dto.setFotoPerfil(membro.getFotoPerfil());
        dto.setFotoFundo(membro.getFotoFundo());
        dto.setStatus(membro.getStatus());

        // Converte formações acadêmicas
        dto.setFormacoesAcademicas(membro.getFormacoesAcademicas() != null
                ? membro.getFormacoesAcademicas().stream()
                .map(this::toFormacaoAcademicaDTO)
                .collect(Collectors.toList())
                : List.of());

        // Converte listas de associações para IDs, inicializa como vazias se necessário
        dto.setEventosPostadosId(membro.getEventosPostados() != null
                ? membro.getEventosPostados().stream()
                .map(Eventos::getId)
                .collect(Collectors.toList())
                : List.of()); // Lista vazia

        dto.setProjetosPostadosId(membro.getProjetos() != null
                ? membro.getProjetos().stream()
                .map(Projeto::getId)
                .collect(Collectors.toList())
                : List.of()); // Lista vazia

        dto.setNoticiasPostadasId(membro.getNoticiasPostadas() != null
                ? membro.getNoticiasPostadas().stream()
                .map(Noticia::getId)
                .collect(Collectors.toList())
                : List.of()); // Lista vazia

        dto.setProjetosFavoritosId(
                membro.getProjetosFavoritos() != null
                        ? membro.getProjetosFavoritos().stream().map(Projeto::getId).collect(Collectors.toList())
                        : List.of()
        );
        dto.setRole(membro.getRole());
        return dto;
    }


    // Converte MembroRequestDTO para Membro
    public Membro dtoParaModel(MembroRequestDTO dto) {
        if (dto == null) {
            return null;
        }

        Membro membro = new Membro();
        membro.setId(dto.getId());
        membro.setNome(dto.getNome());
        membro.setSobrenome(dto.getSobrenome());
        membro.setEmail(dto.getEmail());
        membro.setSenha(dto.getSenha());
        membro.setBio(dto.getBio());
        membro.setContato(dto.getContato());
        membro.setLocalizacao(dto.getLocalizacao());
        membro.setFotoPerfil(dto.getFotoPerfil());
        membro.setFotoFundo(dto.getFotoFundo());

        // Converte formações acadêmicas
        if (dto.getFormacoesAcademicas() != null) {
            List<FormacaoAcademica> formacoes = dto.getFormacoesAcademicas().stream()
                    .map(this::toFormacaoAcademicaEntity)
                    .collect(Collectors.toList());
            formacoes.forEach(formacao -> formacao.setMembro(membro));
            membro.setFormacoesAcademicas(formacoes);
        } else {
            membro.setFormacoesAcademicas(List.of());
        }

        // Resolve associações ou inicializa listas vazias
        membro.setEventosPostados(dto.getEventosPostadosId() != null
                ? dto.getEventosPostadosId().stream()
                .map(eventoId -> eventosRepository.findById(eventoId)
                        .orElseThrow(() -> new MembroNaoEncontradoException("Evento não encontrado com o ID: " + eventoId)))
                .collect(Collectors.toList())
                : List.of()); // Lista vazia

        membro.setProjetos(dto.getProjetosPostadosId() != null
                ? dto.getProjetosPostadosId().stream()
                .map(projetoId -> projetoRepository.findById(projetoId)
                        .orElseThrow(() -> new MembroNaoEncontradoException("Projeto não encontrado com o ID: " + projetoId)))
                .collect(Collectors.toList())
                : List.of()); // Lista vazia

        membro.setNoticiasPostadas(dto.getNoticiasPostadasId() != null
                ? dto.getNoticiasPostadasId().stream()
                .map(noticiaId -> noticiaRepository.findById(noticiaId)
                        .orElseThrow(() -> new MembroNaoEncontradoException("Notícia não encontrada com o ID: " + noticiaId)))
                .collect(Collectors.toList())
                : List.of()); // Lista vazia

        membro.setRole(dto.getRole());

        // Verifica se o membro existe para cenários de atualização
        if (dto.getId() != null) {
            membroRepository.findById(dto.getId())
                    .orElseThrow(() -> new MembroNaoEncontradoException("Membro não encontrado com o ID: " + dto.getId()));
        }

        return membro;
    }

    // Converte FormacaoAcademica para FormacaoAcademicaDTO
    public FormacaoAcademicaDTO toFormacaoAcademicaDTO(FormacaoAcademica formacao) {
        FormacaoAcademicaDTO dto = new FormacaoAcademicaDTO();
        dto.setId(formacao.getId());
        dto.setAreaEstudo(formacao.getAreaEstudo());
        dto.setInstituicao(formacao.getInstituicao());
        dto.setDiploma(formacao.getDiploma());
        dto.setSituacao(formacao.getSituacao());
        dto.setDescricao(formacao.getDescricao());
        dto.setDataInicio(formacao.getDataInicio());
        dto.setDataFim(formacao.getDataFim());
        return dto;
    }

    // Converte FormacaoAcademicaDTO para FormacaoAcademica
    public FormacaoAcademica toFormacaoAcademicaEntity(FormacaoAcademicaDTO dto) {
        FormacaoAcademica formacao = new FormacaoAcademica();
        formacao.setId(dto.getId());
        formacao.setAreaEstudo(dto.getAreaEstudo());
        formacao.setInstituicao(dto.getInstituicao());
        formacao.setDiploma(dto.getDiploma());
        formacao.setSituacao(dto.getSituacao());
        formacao.setDescricao(dto.getDescricao());
        formacao.setDataInicio(dto.getDataInicio());
        formacao.setDataFim(dto.getDataFim());
        return formacao;
    }

}
