package com.projetoniceia.backend.controller;

import com.projetoniceia.backend.dto.BibliografiaDTO.BibliografiaDTO;
import com.projetoniceia.backend.exception.Bibliografia.BibliografiaNaoEncontradaException;
import com.projetoniceia.backend.service.BibliografiaService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.util.Collections;
import java.util.List;

@RestController
@RequestMapping("/api/bibliografia")
public class BibliografiaController {
    @Autowired
    private BibliografiaService bibliografiaService;

    @PreAuthorize("hasAnyRole('ADMIN')")
    @PostMapping("/create")
    public ResponseEntity<BibliografiaDTO> create(@RequestBody BibliografiaDTO dto) {
        try {
            BibliografiaDTO created = bibliografiaService.create(dto);
            return ResponseEntity.ok(created);
        } catch (IllegalArgumentException e) {
            return ResponseEntity.badRequest().body(null);
        } catch (Exception e) {
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).body(null);
        }
    }

    @GetMapping("/{id}")
    public ResponseEntity<BibliografiaDTO> findById(@PathVariable Long id) {
        try {
            BibliografiaDTO dto = bibliografiaService.findById(id);
            return dto != null ? ResponseEntity.ok(dto) : ResponseEntity.notFound().build();
        } catch (BibliografiaNaoEncontradaException e) {
            return ResponseEntity.notFound().build();
        } catch (Exception e) {
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).body(null);
        }
    }

    @GetMapping
    public ResponseEntity<List<BibliografiaDTO>> findAll() {
        try {
            List<BibliografiaDTO> dtos = bibliografiaService.findAll();
            return ResponseEntity.ok(dtos);
        } catch (Exception e) {
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).body(Collections.emptyList());
        }
    }

    @GetMapping("/search")
    public ResponseEntity<List<BibliografiaDTO>> findByTitulo(@RequestParam String titulo) {
        try {
            List<BibliografiaDTO> dtos = bibliografiaService.findByTitulo(titulo);
            return ResponseEntity.ok(dtos);
        } catch (IllegalArgumentException e) {
            return ResponseEntity.badRequest().body(Collections.emptyList());
        } catch (Exception e) {
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).body(Collections.emptyList());
        }
    }

    @GetMapping("/recentes")
    public ResponseEntity<List<BibliografiaDTO>> findRecentes(@RequestParam int limite) {
        try {
            List<BibliografiaDTO> dtos = bibliografiaService.findRecentes(limite);
            return ResponseEntity.ok(dtos);
        } catch (BibliografiaNaoEncontradaException e) {
            return ResponseEntity.status(HttpStatus.NOT_FOUND).body(Collections.emptyList());
        } catch (IllegalArgumentException e) {
            return ResponseEntity.badRequest().body(Collections.emptyList());
        } catch (Exception e) {
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).body(Collections.emptyList());
        }
    }

    @PreAuthorize("hasAnyRole('ADMIN')")
    @PatchMapping("/update/{id}")
    public ResponseEntity<BibliografiaDTO> update(@PathVariable Long id, @RequestBody BibliografiaDTO dto) {
        try {
            BibliografiaDTO updated = bibliografiaService.update(id, dto);
            return updated != null ? ResponseEntity.ok(updated) : ResponseEntity.notFound().build();
        } catch (BibliografiaNaoEncontradaException e) {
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
            boolean deleted = bibliografiaService.delete(id);
            return deleted ? ResponseEntity.noContent().build() : ResponseEntity.notFound().build();
        } catch (BibliografiaNaoEncontradaException e) {
            return ResponseEntity.notFound().build();
        } catch (Exception e) {
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).build();
        }
    }
}