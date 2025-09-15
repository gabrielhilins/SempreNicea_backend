package com.projetoniceia.backend.controller;

import com.projetoniceia.backend.dto.VeritasInCaritateDTO.VeritasInCaritateDTO;
import com.projetoniceia.backend.exception.VeritasInCaritate.VeritasInCaritateNaoEncontradaException;
import com.projetoniceia.backend.service.VeritasInCaritateService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.util.Collections;
import java.util.List;

@RestController
@RequestMapping("/api/veritas")
public class VeritasInCaritateController {
    @Autowired
    private VeritasInCaritateService veritasInCaritateService;

    @PreAuthorize("hasAnyRole('ADMIN')")
    @PostMapping("/create")
    public ResponseEntity<VeritasInCaritateDTO> create(@RequestBody VeritasInCaritateDTO dto) {
        try {
            VeritasInCaritateDTO created = veritasInCaritateService.create(dto);
            return ResponseEntity.ok(created);
        } catch (IllegalArgumentException e) {
            return ResponseEntity.badRequest().body(null);
        } catch (Exception e) {
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).body(null);
        }
    }

    @GetMapping("/{id}")
    public ResponseEntity<VeritasInCaritateDTO> findById(@PathVariable Long id) {
        try {
            VeritasInCaritateDTO dto = veritasInCaritateService.findById(id);
            return dto != null ? ResponseEntity.ok(dto) : ResponseEntity.notFound().build();
        } catch (VeritasInCaritateNaoEncontradaException e) {
            return ResponseEntity.notFound().build();
        } catch (Exception e) {
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).body(null);
        }
    }

    @GetMapping
    public ResponseEntity<List<VeritasInCaritateDTO>> findAll() {
        try {
            List<VeritasInCaritateDTO> dtos = veritasInCaritateService.findAll();
            return ResponseEntity.ok(dtos);
        } catch (Exception e) {
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).body(Collections.emptyList());
        }
    }

    @GetMapping("/search")
    public ResponseEntity<List<VeritasInCaritateDTO>> findByTitulo(@RequestParam String titulo) {
        try {
            List<VeritasInCaritateDTO> dtos = veritasInCaritateService.findByTitulo(titulo);
            return ResponseEntity.ok(dtos);
        } catch (IllegalArgumentException e) {
            return ResponseEntity.badRequest().body(Collections.emptyList());
        } catch (Exception e) {
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).body(Collections.emptyList());
        }
    }

    @GetMapping("/recentes")
    public ResponseEntity<List<VeritasInCaritateDTO>> findRecentes(@RequestParam int limite) {
        try {
            List<VeritasInCaritateDTO> dtos = veritasInCaritateService.findRecentes(limite);
            return ResponseEntity.ok(dtos);
        } catch (VeritasInCaritateNaoEncontradaException e) {
            return ResponseEntity.status(HttpStatus.NOT_FOUND).body(Collections.emptyList());
        } catch (IllegalArgumentException e) {
            return ResponseEntity.badRequest().body(Collections.emptyList());
        } catch (Exception e) {
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).body(Collections.emptyList());
        }
    }

    @PreAuthorize("hasAnyRole('ADMIN')")
    @PatchMapping("/update/{id}")
    public ResponseEntity<VeritasInCaritateDTO> update(@PathVariable Long id, @RequestBody VeritasInCaritateDTO dto) {
        try {
            VeritasInCaritateDTO updated = veritasInCaritateService.update(id, dto);
            return updated != null ? ResponseEntity.ok(updated) : ResponseEntity.notFound().build();
        } catch (VeritasInCaritateNaoEncontradaException e) {
            return ResponseEntity.notFound().build();
        } catch (IllegalArgumentException e) {
            return ResponseEntity.badRequest().body(null);
        } catch (Exception e) {
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).body(null);
        }
    }

    @PreAuthorize("hasAnyRole('ADMIN')")
    @DeleteMapping("/delete/{id}")
    public ResponseEntity<Void> delete(@PathVariable Long id) {
        try {
            boolean deleted = veritasInCaritateService.delete(id);
            return deleted ? ResponseEntity.noContent().build() : ResponseEntity.notFound().build();
        } catch (VeritasInCaritateNaoEncontradaException e) {
            return ResponseEntity.notFound().build();
        } catch (Exception e) {
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).build();
        }
    }
}