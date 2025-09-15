package com.projetoniceia.backend.service.converters;

import com.projetoniceia.backend.dto.AreasTematicasDTO.AreasTematicasDTO;
import com.projetoniceia.backend.model.AreasTematicas;

public class AreasTematicasDTOConverter {

    // Converte de AreasTematicas (Model) para AreasTematicasDTO
    public static AreasTematicasDTO paraDTO(AreasTematicas areaTematica) {
        if (areaTematica == null) {
            return null;
        }

        return new AreasTematicasDTO(
                areaTematica.getId(),
                areaTematica.getTitulo(),
                areaTematica.getDescricao(),
                areaTematica.getImagem(),
                areaTematica.getDataInicio(),
                areaTematica.getDataTermino(),
                areaTematica.getTempoTotal()
        );
    }

    // Converte de AreasTematicasDTO para AreasTematicas (Model)
    public static AreasTematicas paraEntity(AreasTematicasDTO dto) {
        if (dto == null) {
            return null;
        }

        AreasTematicas areaTematica = new AreasTematicas();
        areaTematica.setId(dto.getId());
        areaTematica.setTitulo(dto.getTitulo());
        areaTematica.setDescricao(dto.getDescricao());
        areaTematica.setImagem(dto.getImagem());
        areaTematica.setDataInicio(dto.getDataInicio());
        areaTematica.setDataTermino(dto.getDataTermino());
        areaTematica.setTempoTotal(dto.getTempoTotal());
        
        return areaTematica;
    }
}