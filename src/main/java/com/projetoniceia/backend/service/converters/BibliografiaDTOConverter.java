package com.projetoniceia.backend.service.converters;

import com.projetoniceia.backend.dto.BibliografiaDTO.BibliografiaDTO;
import com.projetoniceia.backend.model.Bibliografia;
import com.projetoniceia.backend.repository.BibliografiaRepository;
import lombok.AllArgsConstructor;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;

@Component
@AllArgsConstructor
public class BibliografiaDTOConverter {

    public BibliografiaDTO modelParaDTO(Bibliografia bibliografia) {
        if (bibliografia == null) {
            return null;
        }
        BibliografiaDTO bibliografiaDTO = new BibliografiaDTO();
        bibliografiaDTO.setId(bibliografia.getId());
        bibliografiaDTO.setTitulo(bibliografia.getTitulo());
        bibliografiaDTO.setData(bibliografia.getData());
        bibliografiaDTO.setArquivo(bibliografia.getArquivo());
        return bibliografiaDTO;
    }
    public Bibliografia dtoParaModel(BibliografiaDTO bibliografiaDTO) {
        if (bibliografiaDTO == null) {
            return null;
        }
        Bibliografia bibliografia = new Bibliografia();
        bibliografia.setId(bibliografiaDTO.getId());
        bibliografia.setTitulo(bibliografiaDTO.getTitulo());
        bibliografia.setData(bibliografiaDTO.getData());
        bibliografia.setArquivo(bibliografiaDTO.getArquivo());
        return bibliografia;
    }
}
