package com.projetoniceia.backend.service;

import com.projetoniceia.backend.dto.UsuarioDTO.UsuarioRequestDTO;
import com.projetoniceia.backend.dto.UsuarioDTO.UsuarioResponseDTO;
import com.projetoniceia.backend.dto.ProjetoDTO.ProjetoDTO;
import com.projetoniceia.backend.dto.UsuarioDTO.UsuarioRequestDTO;
import com.projetoniceia.backend.dto.UsuarioDTO.UsuarioResponseDTO;
import com.projetoniceia.backend.exception.Usuario.UsuarioNaoEncontradoException;
import com.projetoniceia.backend.exception.Projeto.ProjetoNaoEncontradoException;
import com.projetoniceia.backend.exception.Usuario.UsuarioInvalidoException;
import com.projetoniceia.backend.exception.Usuario.UsuarioNaoEncontradoException;
import com.projetoniceia.backend.model.Eventos;
import com.projetoniceia.backend.model.Usuario;
import com.projetoniceia.backend.model.Projeto;
import com.projetoniceia.backend.model.Usuario;
import com.projetoniceia.backend.repository.ProjetoRepository;
import com.projetoniceia.backend.repository.UsuarioRepository;
import com.projetoniceia.backend.service.converters.ProjetoDTOConverter;
import com.projetoniceia.backend.service.converters.UsuarioDTOConverter;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.List;
import java.util.stream.Collectors;
@Service
public class UsuarioService {

    @Autowired
    private UsuarioRepository usuarioRepository;

    @Autowired
    private UsuarioDTOConverter usuarioDTOConverter;

    @Autowired
    private ProjetoRepository projetoRepository;

    @Autowired
    private ProjetoDTOConverter projetoDTOConverter;

    @Autowired
    private ValidacaoEmailUnico validacaoEmailUnico;

    private final PasswordEncoder passwordEncoder = new BCryptPasswordEncoder();

    // Buscar todos os usuários
    public List<UsuarioResponseDTO> getAllUsuarios() {
        List<Usuario> usuarios = usuarioRepository.findAll();
        if (usuarios.isEmpty()) {
            throw new UsuarioInvalidoException("Nenhum usuário encontrado no sistema.");
        }
        return usuarios.stream()
                .map(usuarioDTOConverter::modelParaDTO)
                .collect(Collectors.toList());
    }

    // Criar um novo usuário
    public UsuarioResponseDTO createUsuario(UsuarioRequestDTO usuarioRequestDTO) {
        validacaoEmailUnico.validarEmailUnico(usuarioRequestDTO.getEmail());
        Usuario usuario = usuarioDTOConverter.dtoParaModel(usuarioRequestDTO);
        validateUsuario(usuario);

        // Criptografar a senha antes de salvar
        usuario.setSenha(passwordEncoder.encode(usuario.getSenha()));

        Usuario usuarioSalvo = usuarioRepository.save(usuario);
        return usuarioDTOConverter.modelParaDTO(usuarioSalvo);
    }

    // Buscar por ID
    public UsuarioResponseDTO getUsuarioById(Long id) {
        Usuario usuario = usuarioRepository.findById(id)
                .orElseThrow(() -> new UsuarioNaoEncontradoException("Usuário não encontrado."));
        return usuarioDTOConverter.modelParaDTO(usuario);
    }

    // Buscar por dataCriado
    public UsuarioResponseDTO getUsuarioByDataCriado(LocalDateTime dataCriado) {
        Usuario usuario = usuarioRepository.findByDataCriado(dataCriado)
                .orElseThrow(() -> new UsuarioNaoEncontradoException("Usuário não encontrado com a data fornecida."));
        return usuarioDTOConverter.modelParaDTO(usuario);
    }

    public UsuarioResponseDTO getUsuarioByNomeAndSobrenome(String nome, String sobrenome) {
        if ((nome == null || nome.trim().isEmpty()) && (sobrenome == null || sobrenome.trim().isEmpty())) {
            throw new IllegalArgumentException("Pelo menos um dos parâmetros (nome ou sobrenome) deve ser fornecido.");
        }

        List<Usuario> usuarios = usuarioRepository.findByNomeAndSobrenome(nome, sobrenome);
        if (usuarios.isEmpty()) {
            throw new UsuarioNaoEncontradoException("Usuário não encontrado com os parâmetros fornecidos: nome='" + nome + "', sobrenome='" + sobrenome + "'.");
        }
        if (usuarios.size() > 1) {
            throw new UsuarioNaoEncontradoException(
                    "Múltiplos usuários encontrados com nome '" + nome + "' e sobrenome '" + sobrenome + "'. Por favor, especifique mais detalhes.");
        }

        Usuario usuario = usuarios.get(0);
        return usuarioDTOConverter.modelParaDTO(usuario);
    }

    // Buscar por email
    public UsuarioResponseDTO getUsuarioByEmail(String email) {
        Usuario usuario = usuarioRepository.findByEmail(email);
        if (usuario == null) {
            throw new UsuarioNaoEncontradoException("Usuario nao encontrado com o email fornecido");
        }
        return usuarioDTOConverter.modelParaDTO(usuario);
    }

    // Atualizar usuario
    public UsuarioResponseDTO updateUsuario(Long id, UsuarioRequestDTO usuarioRequestDTO) {
        Usuario usuarioAtual = usuarioRepository.findById(id)
                .orElseThrow(() -> new UsuarioNaoEncontradoException("Usuario não encontrado"));

        // Atualizar campos apenas se forem fornecidos no DTO
        if (usuarioRequestDTO.getNome() != null) {
            usuarioAtual.setNome(usuarioRequestDTO.getNome());
        }
        if (usuarioRequestDTO.getSobrenome() != null) {
            usuarioAtual.setSobrenome(usuarioRequestDTO.getSobrenome());
        }
        if (usuarioRequestDTO.getBio() != null) {
            usuarioAtual.setBio(usuarioRequestDTO.getBio());
        }
        if (usuarioRequestDTO.getEmail() != null) {
            usuarioAtual.setEmail(usuarioRequestDTO.getEmail());
        }
        if (usuarioRequestDTO.getContato() != null) {
            usuarioAtual.setContato(usuarioRequestDTO.getContato());
        }
        if (usuarioRequestDTO.getLocalizacao() != null) {
            usuarioAtual.setLocalizacao(usuarioRequestDTO.getLocalizacao());
        }
        if (usuarioRequestDTO.getFotoPerfil() != null) {
            usuarioAtual.setFotoPerfil(usuarioRequestDTO.getFotoPerfil());
        }
        validateUsuario(usuarioAtual);
        // Salvar as mudanças no usuario
        Usuario usuarioAtualizado = usuarioRepository.save(usuarioAtual);

        return usuarioDTOConverter.modelParaDTO(usuarioAtualizado);
    }


    // Deletar usuário
    public void deleteUsuario(Long id) {
        if (!usuarioRepository.existsById(id)) {
            throw new UsuarioNaoEncontradoException(
                    "Não foi encontrado nenhum usuário com o id: " + id + " para ser deletado.");
        }
        usuarioRepository.deleteById(id);
    }

    @Transactional
    public void favoritarProjeto(Long usuarioId, Long projetoId) {
        Usuario usuario = usuarioRepository.findById(usuarioId)
                .orElseThrow(() -> new UsuarioNaoEncontradoException("Usuário não encontrado"));
        Projeto projeto = projetoRepository.findById(projetoId)
                .orElseThrow(() -> new ProjetoNaoEncontradoException("Projeto não encontrado"));

        if (!usuario.getProjetosFavoritos().contains(projeto)) {
            usuario.getProjetosFavoritos().add(projeto);
            usuarioRepository.save(usuario);
        }
    }

    @Transactional
    public void desfavoritarProjeto(Long usuarioId, Long projetoId) {
        Usuario usuario = usuarioRepository.findById(usuarioId)
                .orElseThrow(() -> new UsuarioNaoEncontradoException("Usuário não encontrado"));
        Projeto projeto = projetoRepository.findById(projetoId)
                .orElseThrow(() -> new ProjetoNaoEncontradoException("Projeto não encontrado"));

        usuario.getProjetosFavoritos().remove(projeto);
        usuarioRepository.save(usuario);
    }

    public List<ProjetoDTO> listarProjetosFavoritos(Long usuarioId) {
        Usuario usuario = usuarioRepository.findById(usuarioId)
                .orElseThrow(() -> new UsuarioNaoEncontradoException("Usuário não encontrado"));
        return usuario.getProjetosFavoritos().stream()
                .map(projetoDTOConverter::modelParaDTO)
                .collect(Collectors.toList());
    }

    // Validação
    private void validateUsuario(Usuario usuario) {
        if (usuario.getNome() == null || usuario.getNome().isEmpty()) {
            throw new UsuarioInvalidoException(
                    "O Nome não pode ser nulo ou vazio");
        }if (usuario.getSobrenome() == null || usuario.getSobrenome().isEmpty()) {
            throw new UsuarioInvalidoException(
                    "O Sobrenome não pode ser nulo ou vazio");
        }
        if (usuario.getEmail() == null || usuario.getEmail().isEmpty() || usuario.getEmail().length() > 70) {
            throw new UsuarioInvalidoException("O email não pode ser nulo, vazio ou ter mais de 70 caracteres.");
        }
        if (!usuario.getEmail().matches("^[A-Za-z0-9+_.-]+@(.+)$")) {
            throw new RuntimeException("O email deve ser válido.");
        }
        if (usuario.getSenha() == null || usuario.getSenha().isEmpty() || usuario.getSenha().length() < 6) {
            throw new UsuarioInvalidoException("A senha não pode ser nula, vazia e deve ter pelo menos 6 caracteres.");
        }
    }
}

