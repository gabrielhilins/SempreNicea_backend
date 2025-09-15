package com.projetoniceia.backend.service;

import java.time.LocalDate;
import java.util.List;
import java.util.Optional;
import java.util.stream.Collectors;

import com.projetoniceia.backend.dto.ProjetoDTO.ProjetoDTO;
import com.projetoniceia.backend.exception.AreasTematicas.AreaTematicaNaoEncontradaException;
import com.projetoniceia.backend.model.Enum.Status;
import com.projetoniceia.backend.model.Projeto;
import com.projetoniceia.backend.service.converters.ProjetoDTOConverter;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import com.projetoniceia.backend.dto.AreasTematicasDTO.AreasTematicasDTO;
import com.projetoniceia.backend.exception.AreasTematicas.InvalidAreasTematicasException;
import com.projetoniceia.backend.model.AreasTematicas;
import com.projetoniceia.backend.repository.AreasTematicasRepository;
import com.projetoniceia.backend.service.converters.AreasTematicasDTOConverter;

@Service
public class AreasTematicasService {

    @Autowired
    private AreasTematicasRepository areasTematicasRepository;
    @Autowired
    private ProjetoDTOConverter projetoDTOConverter;

    // Insere uma nova área temática a partir de um DTO
    public AreasTematicasDTO insertAreaTematica(AreasTematicasDTO dto) {
        AreasTematicas areaTematica = AreasTematicasDTOConverter.paraEntity(dto);
        validateAreasTematicas(areaTematica);
        AreasTematicas savedAreaTematica = areasTematicasRepository.save(areaTematica);
        return AreasTematicasDTOConverter.paraDTO(savedAreaTematica);
    }

    // Lista todas as áreas temáticas como DTOs
    public List<AreasTematicasDTO> getAllAreasTematicas() {
        List<AreasTematicas> areasTematicasList = areasTematicasRepository.findAll();
        if (areasTematicasList.isEmpty()) {
            throw new InvalidAreasTematicasException("Nenhuma área temática encontrada no sistema.");
        }
        return areasTematicasList.stream()
                .map(AreasTematicasDTOConverter::paraDTO)
                .collect(Collectors.toList());
    }

    public List<ProjetoDTO> getProjetosByAreaTematicaTitulo(String titulo) {
        List<AreasTematicas> areasTematicasList = areasTematicasRepository.findByTitulo(titulo);
        if (areasTematicasList.isEmpty()) {
            throw new AreaTematicaNaoEncontradaException("Área temática não encontrada com o título: " + titulo);
        }

        // Assume que o título é único e pega a primeira área temática encontrada
        AreasTematicas areaTematica = areasTematicasList.get(0);
        List<Projeto> projetos = areaTematica.getProjetos();
        if (projetos.isEmpty()) {
            throw new InvalidAreasTematicasException("Nenhum projeto encontrado para a área temática com o título: " + titulo);
        }

        return projetos.stream()
                .map(projetoDTOConverter::modelParaDTO)
                .collect(Collectors.toList());
    }

    public List<ProjetoDTO> getProjetosByAreaTematicaId(Long areaTematicaId) {
        System.out.println("Buscando projetos para área temática com ID: " + areaTematicaId);
        Optional<AreasTematicas> optionalAreaTematica = areasTematicasRepository.findById(areaTematicaId);
        if (optionalAreaTematica.isEmpty()) {
            throw new AreaTematicaNaoEncontradaException("Área temática não encontrada com o ID: " + areaTematicaId);
        }

        AreasTematicas areaTematica = optionalAreaTematica.get();
        List<Projeto> projetos = areaTematica.getProjetos();
        if (projetos.isEmpty()) {
            throw new InvalidAreasTematicasException("Nenhum projeto encontrado para a área temática com o ID: " + areaTematicaId);
        }

        // Filter projects by Status.APROVADO
        List<Projeto> projetosAprovados = projetos.stream()
                .filter(projeto -> projeto.getStatus() == Status.APROVADO)
                .toList();

        if (projetosAprovados.isEmpty()) {
            throw new InvalidAreasTematicasException("Nenhum projeto aprovado encontrado para a área temática com o ID: " + areaTematicaId);
        }

        return projetosAprovados.stream()
                .map(projetoDTOConverter::modelParaDTO)
                .collect(Collectors.toList());
    }

    public AreasTematicasDTO getAreaTematicaById(Long id) {
        Optional<AreasTematicas> areasTematicas = areasTematicasRepository.findById(id);
        if (areasTematicas.isEmpty()) {
            throw new AreaTematicaNaoEncontradaException("Área temática não encontrada com o ID: " + id);
        }
        return AreasTematicasDTOConverter.paraDTO(areasTematicas.get());
    }

    // Busca áreas temáticas por título
    public List<AreasTematicasDTO> getByTitulos(String titulo) {
        List<AreasTematicas> areasTematicasList = areasTematicasRepository.findByTitulo(titulo);
        if (areasTematicasList.isEmpty()) {
            throw new InvalidAreasTematicasException("Nenhuma área temática encontrada com o título: " + titulo);
        }
        return areasTematicasList.stream()
                .map(AreasTematicasDTOConverter::paraDTO)
                .collect(Collectors.toList());
    }

    // Busca áreas temáticas por descrição
    public List<AreasTematicasDTO> getByDescricao(String descricao) {
        List<AreasTematicas> areasTematicasList = areasTematicasRepository.findByDescricao(descricao);
        if (areasTematicasList.isEmpty()) {
            throw new InvalidAreasTematicasException("Nenhuma área temática encontrada com a descrição: " + descricao);
        }
        return areasTematicasList.stream()
                .map(AreasTematicasDTOConverter::paraDTO)
                .collect(Collectors.toList());
    }

    // Busca áreas temáticas dentro de um intervalo de datas
    public List<AreasTematicasDTO> getDatas(LocalDate dataInicio, LocalDate dataTermino) {
        
        List<AreasTematicas> areasTematicasList = areasTematicasRepository.findByDataInicioAndAndDataTermino(dataInicio, dataTermino);
        if (areasTematicasList.isEmpty()) {
            throw new InvalidAreasTematicasException("Nenhuma área temática encontrada para este intervalo de datas.");
        }
        return areasTematicasList.stream()
                .map(AreasTematicasDTOConverter::paraDTO)
                .collect(Collectors.toList());
    }

    // Exclui uma área temática pelo ID
    public void deleteById(Long id) {
        if (!areasTematicasRepository.existsById(id)) {
            throw new InvalidAreasTematicasException("A área temática com este ID não foi encontrada no sistema.");
        }
        areasTematicasRepository.deleteById(id);
        System.out.println("A área temática foi deletada com sucesso!");
    }

    // Atualiza uma área temática existente a partir de um DTO
    public AreasTematicasDTO updateAreasTematicasById(Long id, AreasTematicasDTO dto) {
        if (dto == null) {
            throw new InvalidAreasTematicasException("Os detalhes da área temática não podem ser nulos.");
        }

        Optional<AreasTematicas> optionalAreasTematicas = areasTematicasRepository.findById(id);
        if (optionalAreasTematicas.isEmpty()) {
            throw new InvalidAreasTematicasException("Área temática não encontrada com id: " + id);
        }

        AreasTematicas areasTematicas = optionalAreasTematicas.get();

        // Atualiza os campos apenas se não forem nulos
        if (dto.getTitulo() != null) {
            areasTematicas.setTitulo(dto.getTitulo());
        }
        if (dto.getDescricao() != null) {
            areasTematicas.setDescricao(dto.getDescricao());
        }
        if (dto.getDataInicio() != null) {
            areasTematicas.setDataInicio(dto.getDataInicio());
        }
        if (dto.getDataTermino() != null) {
            areasTematicas.setDataTermino(dto.getDataTermino());
        }
        if (dto.getTempoTotal() != null) {
            areasTematicas.setTempoTotal(dto.getTempoTotal());
        }
        if (dto.getImagem() != null) {
            areasTematicas.setImagem(dto.getImagem());
        }
        // Validar as áreas temáticas antes de salvar
        validateAreasTematicas(areasTematicas);
        // Salva a área temática atualizada no repositório
        AreasTematicas updatedAreaTematica = areasTematicasRepository.save(areasTematicas);
        // Converte a entidade de volta para DTO e retorna
        return AreasTematicasDTOConverter.paraDTO(updatedAreaTematica);
    }

    // Validação dos campos de AreasTematicas
    private void validateAreasTematicas(AreasTematicas areasTematicas) {
        if (areasTematicas.getTitulo() == null || areasTematicas.getTitulo().isEmpty() || areasTematicas.getTitulo().length() > 80) {
            throw new InvalidAreasTematicasException("O título da área temática não pode ser nulo, vazio ou ter mais de 80 caracteres.");
        }
        if (areasTematicas.getDescricao() == null || areasTematicas.getDescricao().isEmpty() || areasTematicas.getDescricao().length() > 1000) {
            throw new InvalidAreasTematicasException("A descrição da área temática não pode ser nula, vazia ou ter mais de 1000 caracteres.");
        }
    }
}