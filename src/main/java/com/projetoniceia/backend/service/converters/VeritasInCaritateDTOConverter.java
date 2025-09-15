package com.projetoniceia.backend.service.converters;

import com.projetoniceia.backend.dto.VeritasInCaritateDTO.VeritasInCaritateDTO;
import com.projetoniceia.backend.model.VeritasInCaritate;
import com.projetoniceia.backend.repository.VeritasInCaritateRepository;
import lombok.AllArgsConstructor;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;

@Component
@AllArgsConstructor
public class VeritasInCaritateDTOConverter {

    public VeritasInCaritateDTO modelParaDTO(VeritasInCaritate veritasInCaritate) {
        if (veritasInCaritate == null) {
            return null;
        }
        VeritasInCaritateDTO veritasInCaritateDTO = new VeritasInCaritateDTO();
        veritasInCaritateDTO.setId(veritasInCaritate.getId());
        veritasInCaritateDTO.setTitulo(veritasInCaritate.getTitulo());
        veritasInCaritateDTO.setData(veritasInCaritate.getData());
        veritasInCaritateDTO.setArquivo(veritasInCaritate.getArquivo());
        return veritasInCaritateDTO;
    }
    public VeritasInCaritate dtoParaModel(VeritasInCaritateDTO veritasInCaritateDTO) {
        if (veritasInCaritateDTO == null) {
            return null;
        }
        VeritasInCaritate veritasInCaritate = new VeritasInCaritate();
        veritasInCaritate.setId(veritasInCaritateDTO.getId());
        veritasInCaritate.setTitulo(veritasInCaritateDTO.getTitulo());
        veritasInCaritate.setData(veritasInCaritateDTO.getData());
        veritasInCaritate.setArquivo(veritasInCaritateDTO.getArquivo());
        return veritasInCaritate;
    }
}
