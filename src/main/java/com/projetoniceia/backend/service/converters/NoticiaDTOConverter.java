package com.projetoniceia.backend.service.converters;

import com.projetoniceia.backend.dto.NoticiaDTO.NoticiaDTO;
import com.projetoniceia.backend.model.Noticia;
import com.projetoniceia.backend.model.Membro;
import com.projetoniceia.backend.repository.MembroRepository;
import lombok.AllArgsConstructor;
import org.springframework.stereotype.Component;

@Component
@AllArgsConstructor
public class NoticiaDTOConverter {

    private final MembroRepository membroRepository;

    // Converte a entidade Noticia para o DTO NoticiaDTO
    public NoticiaDTO converterModelParaDto(Noticia noticia) {
        NoticiaDTO noticiaDTO = new NoticiaDTO();
        noticiaDTO.setId(noticia.getId());
        noticiaDTO.setTitulo(noticia.getTitulo());
        noticiaDTO.setConteudo(noticia.getConteudo());
        noticiaDTO.setCategoria(noticia.getCategoria());
        noticiaDTO.setStatus(noticia.getStatus());
        noticiaDTO.setDataPublicacao(noticia.getDataPublicacao());

        // Definindo o nome completo do publicador e o publicadorId
        if (noticia.getPublicadorNoticia() != null) {
            Membro publicador = noticia.getPublicadorNoticia();
            noticiaDTO.setPublicadorNomeESobrenome(publicador.getNomeCompleto());
            noticiaDTO.setPublicadorId(publicador.getId());
        }

        noticiaDTO.setImagemUrl(noticia.getImagemUrl());

        return noticiaDTO;
    }

    // Converte o DTO NoticiaDTO para a entidade Noticia
    public Noticia converterDtoParaModel(NoticiaDTO noticiaDTO) {
        Noticia noticia = new Noticia();
        noticia.setId(noticiaDTO.getId());
        noticia.setTitulo(noticiaDTO.getTitulo());
        noticia.setConteudo(noticiaDTO.getConteudo());
        noticia.setDataPublicacao(noticiaDTO.getDataPublicacao());

        // Buscando o publicador a partir do ID
        if (noticiaDTO.getPublicadorId() != null) {
            Membro publicador = membroRepository.findById(noticiaDTO.getPublicadorId())
                    .orElseThrow(() -> new RuntimeException("Publicador com ID " + noticiaDTO.getPublicadorId() + " não encontrado."));
            noticia.setPublicadorNoticia(publicador);
        }

        noticia.setCategoria(noticiaDTO.getCategoria());
        noticia.setImagemUrl(noticiaDTO.getImagemUrl());

        return noticia;
    }
}