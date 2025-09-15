package com.projetoniceia.backend.controller;

import com.projetoniceia.backend.dto.AdminDTO.AdminRequestDTO;
import com.projetoniceia.backend.dto.AdminDTO.AdminResponseDTO;
import com.projetoniceia.backend.service.AdminService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/admin")
public class AdminController {

    @Autowired
    private AdminService adminService;

    // Criar um novo admin
    @PostMapping
    public ResponseEntity<AdminResponseDTO> criarAdmin(@RequestBody AdminRequestDTO adminRequestDTO) {
        AdminResponseDTO adminCriado = adminService.criarAdmin(adminRequestDTO);
        return ResponseEntity.ok(adminCriado);
    }

    // Listar todos os admins
    @GetMapping
    public ResponseEntity<List<AdminResponseDTO>> listarAdmins() {
        List<AdminResponseDTO> admins = adminService.listarTodosAdmin();
        return ResponseEntity.ok(admins);
    }

    // Buscar admin por ID
    @GetMapping("/{id}")
    public ResponseEntity<AdminResponseDTO> buscarAdminPorId(@PathVariable Long id) {
        AdminResponseDTO admin = adminService.buscarAdminPorId(id);
        return ResponseEntity.ok(admin);
    }

    // Atualizar admin
    @PutMapping("/{id}")
    public ResponseEntity<AdminResponseDTO> atualizarAdmin(
            @PathVariable Long id,
            @RequestBody AdminRequestDTO adminRequestDTO
    ) {
        AdminResponseDTO adminAtualizado = adminService.atualizarAdmin(id, adminRequestDTO);
        return ResponseEntity.ok(adminAtualizado);
    }

    // Deletar admin
    @DeleteMapping("/{id}")
    public ResponseEntity<Void> deletarAdmin(@PathVariable Long id) {
        adminService.deletarAdmin(id);
        return ResponseEntity.noContent().build();
    }
}
