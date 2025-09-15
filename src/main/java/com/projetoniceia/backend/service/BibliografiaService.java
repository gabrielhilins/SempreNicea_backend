package com.projetoniceia.backend.service;

import com.projetoniceia.backend.dto.BibliografiaDTO.BibliografiaDTO;
import com.projetoniceia.backend.exception.Bibliografia.BibliografiaNaoEncontradaException;
import com.projetoniceia.backend.model.Bibliografia;
import com.projetoniceia.backend.repository.BibliografiaRepository;
import com.projetoniceia.backend.service.converters.BibliografiaDTOConverter;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.Optional;
import java.util.stream.Collectors;

@Service
public class BibliografiaService {
    @Autowired
    private BibliografiaRepository bibliografiaRepository;

    @Autowired
    private BibliografiaDTOConverter converter;

    public BibliografiaDTO create(BibliografiaDTO dto) {
        Bibliografia entity = converter.dtoParaModel(dto);
        Bibliografia savedEntity = bibliografiaRepository.save(entity);
        return converter.modelParaDTO(savedEntity);
    }

    public BibliografiaDTO findById(Long id) {
        Optional<Bibliografia> entity = bibliografiaRepository.findById(id);
        return entity.map(converter::modelParaDTO).orElse(null);
    }

    // Read all without pagination
    public List<BibliografiaDTO> findAll() {
        List<Bibliografia> entities = bibliografiaRepository.findAll();
        return entities.stream()
                .map(converter::modelParaDTO)
                .collect(Collectors.toList());
    }

    public List<BibliografiaDTO> findByTitulo(String titulo) {
        List<Bibliografia> entities = bibliografiaRepository.findByTituloContainingIgnoreCase(titulo);
        return entities.stream()
                .map(converter::modelParaDTO)
                .collect(Collectors.toList());
    }

    public List<BibliografiaDTO> findRecentes(int limite) {
        if (limite <= 0) {
            throw new IllegalArgumentException("O limite deve ser maior que zero.");
        }

        Pageable pageable = PageRequest.of(0, limite);
        Page<Bibliografia> page = bibliografiaRepository.findAllByOrderByDataDesc(pageable);
        List<Bibliografia> bibliografias = page.getContent();

        if (bibliografias.isEmpty()) {
            throw new BibliografiaNaoEncontradaException("Nenhuma bibliografia encontrada.");
        }

        return bibliografias.stream()
                .map(converter::modelParaDTO)
                .collect(Collectors.toList());
    }

    public BibliografiaDTO update(Long id, BibliografiaDTO dto) {
        Optional<Bibliografia> existingEntity = bibliografiaRepository.findById(id);
        if (existingEntity.isPresent()) {
            Bibliografia entity = existingEntity.get();

            if (dto.getTitulo() != null) {
                entity.setTitulo(dto.getTitulo());
            }
            if (dto.getData() != null) {
                entity.setData(dto.getData());
            }
            if (dto.getArquivo() != null) {
                entity.setArquivo(dto.getArquivo());
            }

            Bibliografia updatedEntity = bibliografiaRepository.save(entity);
            return converter.modelParaDTO(updatedEntity);
        }
        return null;
    }

    public boolean delete(Long id) {
        if (bibliografiaRepository.existsById(id)) {
            bibliografiaRepository.deleteById(id);
            return true;
        }
        return false;
    }
}
