package com.projetoniceia.backend.controller;

import java.time.LocalDate;
import java.util.List;

import com.projetoniceia.backend.dto.ProjetoDTO.ProjetoDTO;
import com.projetoniceia.backend.exception.AreasTematicas.AreaTematicaNaoEncontradaException;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import com.projetoniceia.backend.dto.AreasTematicasDTO.AreasTematicasDTO;
import com.projetoniceia.backend.exception.AreasTematicas.InvalidAreasTematicasException;
import com.projetoniceia.backend.service.AreasTematicasService;

@RestController
@RequestMapping(value = "/api/areasTematicas")
public class AreasTematicasController {

    @Autowired
    private AreasTematicasService areasTematicasService;

    @PostMapping("/add")
    public ResponseEntity<?> inserirAreaTematica(@RequestBody AreasTematicasDTO dto) {
        try {
            AreasTematicasDTO novaAreaTematica = areasTematicasService.insertAreaTematica(dto);
            return ResponseEntity.status(HttpStatus.CREATED).body(novaAreaTematica);
        } catch (InvalidAreasTematicasException e) {
            return ResponseEntity.badRequest().body(e.getMessage());
        }
    }

    @GetMapping
    public ResponseEntity<?> getAllAreasTematicas() {
        try {
            List<AreasTematicasDTO> areasTematicas = areasTematicasService.getAllAreasTematicas();
            return ResponseEntity.ok(areasTematicas);
        } catch (InvalidAreasTematicasException e) {
            return ResponseEntity.status(HttpStatus.NOT_FOUND).body(e.getMessage());
        }
    }

    @GetMapping("/titulo/{titulo}")
    public ResponseEntity<?> getByTitulo(@PathVariable String titulo) {
        try {
            List<AreasTematicasDTO> areasTematicas = areasTematicasService.getByTitulos(titulo);
            return ResponseEntity.ok(areasTematicas);
        } catch (InvalidAreasTematicasException e) {
            return ResponseEntity.status(HttpStatus.NOT_FOUND).body(e.getMessage());
        }
    }

    @GetMapping("/descricao/{descricao}")
    public ResponseEntity<?> getByDescricao(@PathVariable String descricao) {
        try {
            List<AreasTematicasDTO> areasTematicas = areasTematicasService.getByDescricao(descricao);
            return ResponseEntity.ok(areasTematicas);
        } catch (InvalidAreasTematicasException e) {
            return ResponseEntity.status(HttpStatus.NOT_FOUND).body(e.getMessage());
        }
    }

    @GetMapping("/datas/{dataInicio}/{dataTermino}")
    public ResponseEntity<?> getByDatas(@PathVariable LocalDate dataInicio, @PathVariable LocalDate dataTermino) {
        try {
            List<AreasTematicasDTO> areasTematicas = areasTematicasService.getDatas(dataInicio, dataTermino);
            return ResponseEntity.ok(areasTematicas);
        } catch (InvalidAreasTematicasException e) {
            return ResponseEntity.status(HttpStatus.NOT_FOUND).body(e.getMessage());
        }
    }

    @GetMapping("/{id}")
    public ResponseEntity<AreasTematicasDTO> getAreaTematicaById(@PathVariable Long id) {
        try {
            AreasTematicasDTO area = areasTematicasService.getAreaTematicaById(id);
            return ResponseEntity.ok(area);
        } catch (AreaTematicaNaoEncontradaException e) {
            return ResponseEntity.status(404).body(null);
        }
    }

    @GetMapping("/projetos/titulo")
    public ResponseEntity<?> getProjetosByAreaTematicaTitulo(@RequestParam String titulo) {
        try {
            List<ProjetoDTO> projetos = areasTematicasService.getProjetosByAreaTematicaTitulo(titulo);
            return ResponseEntity.ok(projetos);
        } catch (AreaTematicaNaoEncontradaException | InvalidAreasTematicasException e) {
            return ResponseEntity.status(HttpStatus.NOT_FOUND).body(e.getMessage());
        }
    }

    @GetMapping("/projetos")
    public ResponseEntity<?> getProjetosByAreaTematicaId(@RequestParam Long areaTematicaId) {
        try {
            List<ProjetoDTO> projetos = areasTematicasService.getProjetosByAreaTematicaId(areaTematicaId);
            return ResponseEntity.ok(projetos);
        } catch (AreaTematicaNaoEncontradaException | InvalidAreasTematicasException e) {
            return ResponseEntity.status(HttpStatus.NOT_FOUND).body(e.getMessage());
        }
    }

    @DeleteMapping("/delete/{id}")
    public ResponseEntity<?> deleteAreasTematicas(@PathVariable Long id) {
        try {
            areasTematicasService.deleteById(id);
            return ResponseEntity.status(HttpStatus.NO_CONTENT).build();
        } catch (InvalidAreasTematicasException e) {
            return ResponseEntity.status(HttpStatus.NOT_FOUND).body(e.getMessage());
        }
    }

    @PatchMapping("/update/{id}")
    public ResponseEntity<?> updateAreasTematicas(@PathVariable Long id, @RequestBody AreasTematicasDTO dto) {
        try {
            AreasTematicasDTO updatedAreaTematica = areasTematicasService.updateAreasTematicasById(id, dto);
            return ResponseEntity.ok(updatedAreaTematica);
        } catch (InvalidAreasTematicasException e) {
            return ResponseEntity.badRequest().body(e.getMessage());
        } catch (Exception e) {
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).body("Ocorreu um erro inesperado.");
        }
    }
}