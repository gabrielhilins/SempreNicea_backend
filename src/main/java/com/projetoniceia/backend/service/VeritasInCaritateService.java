package com.projetoniceia.backend.service;

import com.projetoniceia.backend.dto.VeritasInCaritateDTO.VeritasInCaritateDTO;
import com.projetoniceia.backend.exception.VeritasInCaritate.VeritasInCaritateNaoEncontradaException;
import com.projetoniceia.backend.model.VeritasInCaritate;
import com.projetoniceia.backend.repository.VeritasInCaritateRepository;
import com.projetoniceia.backend.service.converters.VeritasInCaritateDTOConverter;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.Optional;
import java.util.stream.Collectors;

@Service
public class VeritasInCaritateService {
    @Autowired
    private VeritasInCaritateRepository veritasInCaritateRepository;

    @Autowired
    private VeritasInCaritateDTOConverter converter;

    public VeritasInCaritateDTO create(VeritasInCaritateDTO dto) {
        VeritasInCaritate entity = converter.dtoParaModel(dto);
        VeritasInCaritate savedEntity = veritasInCaritateRepository.save(entity);
        return converter.modelParaDTO(savedEntity);
    }

    public VeritasInCaritateDTO findById(Long id) {
        Optional<VeritasInCaritate> entity = veritasInCaritateRepository.findById(id);
        return entity.map(converter::modelParaDTO).orElse(null);
    }

    // Read all without pagination
    public List<VeritasInCaritateDTO> findAll() {
        List<VeritasInCaritate> entities = veritasInCaritateRepository.findAll();
        return entities.stream()
                .map(converter::modelParaDTO)
                .collect(Collectors.toList());
    }

    public List<VeritasInCaritateDTO> findByTitulo(String titulo) {
        List<VeritasInCaritate> entities = veritasInCaritateRepository.findByTituloContainingIgnoreCase(titulo);
        return entities.stream()
                .map(converter::modelParaDTO)
                .collect(Collectors.toList());
    }

    public List<VeritasInCaritateDTO> findRecentes(int limite) {
        if (limite <= 0) {
            throw new IllegalArgumentException("O limite deve ser maior que zero.");
        }

        Pageable pageable = PageRequest.of(0, limite);
        Page<VeritasInCaritate> page = veritasInCaritateRepository.findAllByOrderByDataDesc(pageable);
        List<VeritasInCaritate> veritasInCaritates = page.getContent();

        if (veritasInCaritates.isEmpty()) {
            throw new VeritasInCaritateNaoEncontradaException("Nenhuma veritas in caritate encontrada.");
        }

        return veritasInCaritates.stream()
                .map(converter::modelParaDTO)
                .collect(Collectors.toList());
    }

    public VeritasInCaritateDTO update(Long id, VeritasInCaritateDTO dto) {
        Optional<VeritasInCaritate> existingEntity = veritasInCaritateRepository.findById(id);
        if (existingEntity.isPresent()) {
            VeritasInCaritate entity = existingEntity.get();

            if (dto.getTitulo() != null) {
                entity.setTitulo(dto.getTitulo());
            }
            if (dto.getData() != null) {
                entity.setData(dto.getData());
            }
            if (dto.getArquivo() != null) {
                entity.setArquivo(dto.getArquivo());
            }

            VeritasInCaritate updatedEntity = veritasInCaritateRepository.save(entity);
            return converter.modelParaDTO(updatedEntity);
        }
        return null;
    }

    public boolean delete(Long id) {
        if (veritasInCaritateRepository.existsById(id)) {
            veritasInCaritateRepository.deleteById(id);
            return true;
        }
        return false;
    }
}
