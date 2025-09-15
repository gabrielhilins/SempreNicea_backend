package com.projetoniceia.backend.service;

import com.projetoniceia.backend.dto.MembroDTO.MembroRequestDTO;
import com.projetoniceia.backend.dto.MembroDTO.MembroResponseDTO;
import com.projetoniceia.backend.dto.ProjetoDTO.ProjetoDTO;
import com.projetoniceia.backend.exception.Membro.MembroInvalidoException;
import com.projetoniceia.backend.exception.Membro.MembroNaoEncontradoException;
import com.projetoniceia.backend.exception.Projeto.ProjetoNaoEncontradoException;
import com.projetoniceia.backend.model.*;
import com.projetoniceia.backend.model.Enum.SituacaoFormacao;
import com.projetoniceia.backend.model.Enum.Status;
import com.projetoniceia.backend.repository.MembroRepository;
import com.projetoniceia.backend.repository.NoticiaRepository;
import com.projetoniceia.backend.repository.ProjetoRepository;
import com.projetoniceia.backend.repository.EventosRepository;
import com.projetoniceia.backend.service.converters.MembroDTOConverter;
import com.projetoniceia.backend.service.converters.ProjetoDTOConverter;
import jakarta.mail.MessagingException;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.List;
import java.util.stream.Collectors;

@Service
public class MembroService {

    @Autowired
    private MembroRepository membroRepository;
    @Autowired
    private ProjetoRepository projetoRepository;
    @Autowired
    private EventosRepository eventoRepository;
    @Autowired
    private NoticiaRepository noticiaRepository;
    @Autowired
    private MembroDTOConverter membroDTOConverter;
    @Autowired
    private ProjetoDTOConverter projetoDTOConverter;
    @Autowired
    private EmailService emailService;
    @Autowired
    private ValidacaoEmailUnico validacaoEmailUnico;
    private final PasswordEncoder passwordEncoder = new BCryptPasswordEncoder();

    // Solicitar um novo membro
    public MembroResponseDTO solicitarMembro(MembroRequestDTO membroRequestDTO) {
        validacaoEmailUnico.validarEmailUnico(membroRequestDTO.getEmail());
        Membro membro = membroDTOConverter.dtoParaModel(membroRequestDTO);
        validateMembro(membro);
        membro.setStatus(Status.SOLICITADO);
        membro.setDataCriado(null); // Data será definida na aprovação
        String senhaCriptografada = passwordEncoder.encode(membro.getSenha());
        membro.setSenha(senhaCriptografada);
        Membro membroSalvo = membroRepository.save(membro);
        return membroDTOConverter.modelParaDTO(membroSalvo);
    }

    // Criar membro diretamente (apenas admin)
    public MembroResponseDTO criarMembro(MembroRequestDTO membroRequestDTO) {
        validacaoEmailUnico.validarEmailUnico(membroRequestDTO.getEmail());
        Membro membro = membroDTOConverter.dtoParaModel(membroRequestDTO);
        validateMembro(membro);
        membro.setStatus(Status.APROVADO);
        membro.setDataCriado(LocalDateTime.now());
        String senhaCriptografada = passwordEncoder.encode(membro.getSenha());
        membro.setSenha(senhaCriptografada);
        Membro membroSalvo = membroRepository.save(membro);
        return membroDTOConverter.modelParaDTO(membroSalvo);
    }

    // Aprovar membro
    public MembroResponseDTO aprovarMembro(Long id) {
        Membro membro = membroRepository.findById(id)
                .orElseThrow(() -> new MembroNaoEncontradoException("Membro não encontrado com id: " + id));
        if (membro.getStatus() != Status.SOLICITADO) {
            throw new MembroInvalidoException("O membro não está no estado SOLICITADO.");
        }
        membro.setStatus(Status.APROVADO);
        membro.setDataCriado(LocalDateTime.now());
        Membro savedMembro = membroRepository.save(membro);

        // Send email notification
        try {
            String mensagem = "<h3>Notificação do Sistema Sempre Niceia</h3><p>Sua solicitação de membro foi aprovada com sucesso!</p>";
            emailService.enviarEmail(
                    membro.getEmail(),
                    "Aprovação de Solicitação de Membro",
                    mensagem
            );
        } catch (MessagingException e) {
            throw new RuntimeException("Falha ao enviar e-mail para membro ID: " + id, e);
        }
        return membroDTOConverter.modelParaDTO(savedMembro);
    }

    // Rejeitar membro
    public MembroResponseDTO rejeitarMembro(Long id) {
        Membro membro = membroRepository.findById(id)
                .orElseThrow(() -> new MembroNaoEncontradoException("Membro não encontrado com id: " + id));
        if (membro.getStatus() != Status.SOLICITADO) {
            throw new MembroInvalidoException("O membro não está no estado SOLICITADO.");
        }
        membro.setStatus(Status.REJEITADO);
        Membro savedMembro = membroRepository.save(membro);

        // Send email notification
        try {
            String mensagem = "<h3>Notificação do Sistema Sempre Niceia</h3><p>Sua solicitação de membro foi rejeitada.</p>";
            emailService.enviarEmail(
                    membro.getEmail(),
                    "Rejeição de Solicitação de Membro",
                    mensagem
            );
        } catch (MessagingException e) {
            throw new RuntimeException("Falha ao enviar e-mail para membro ID: " + id, e);
        }
        return membroDTOConverter.modelParaDTO(savedMembro);
    }

    // Listar membros solicitados
    public List<MembroResponseDTO> getMembrosPorStatus(Status status) {
        List<Membro> membros = membroRepository.findByStatus(status);
        if (membros.isEmpty()) {
            throw new MembroNaoEncontradoException("Nenhum membro encontrado com status: " + status);
        }
        return membros.stream()
                .map(membroDTOConverter::modelParaDTO)
                .collect(Collectors.toList());
    }



    // Deletar membro
    public void deletarMembro(Long id) {
        if (!membroRepository.existsById(id)) {
            throw new MembroNaoEncontradoException("Membro não encontrado com o ID: " + id);
        }
        membroRepository.deleteById(id);
    }

    // Listar todos os membros
    public List<MembroResponseDTO> listarTodosMembros() {
        List<Membro> membros = membroRepository.findAll();
        return membros.stream()
                .map(membroDTOConverter::modelParaDTO)
                .collect(Collectors.toList());
    }

    // Buscar membro por ID
    public MembroResponseDTO buscarMembroPorId(Long id) {
        Membro membro = membroRepository.findById(id)
                .orElseThrow(() -> new MembroNaoEncontradoException("Membro não encontrado"));

        return membroDTOConverter.modelParaDTO(membro);
    }

    // Atualizar membro
    public MembroResponseDTO atualizarMembro(Long id, MembroRequestDTO membroRequestDTO) {
        Membro membroAtual = membroRepository.findById(id)
                .orElseThrow(() -> new MembroNaoEncontradoException("Membro não encontrado"));

        // Atualizar campos apenas se forem fornecidos no DTO
        if (membroRequestDTO.getNome() != null) {
            membroAtual.setNome(membroRequestDTO.getNome());
        }
        if (membroRequestDTO.getSobrenome() != null) {
            membroAtual.setSobrenome(membroRequestDTO.getSobrenome());
        }
        if (membroRequestDTO.getBio() != null) {
            membroAtual.setBio(membroRequestDTO.getBio());
        }
        if (membroRequestDTO.getEmail() != null) {
            membroAtual.setEmail(membroRequestDTO.getEmail());
        }
        if (membroRequestDTO.getContato() != null) {
            membroAtual.setContato(membroRequestDTO.getContato());
        }
        if (membroRequestDTO.getLocalizacao() != null) {
            membroAtual.setLocalizacao(membroRequestDTO.getLocalizacao());
        }
        if (membroRequestDTO.getFotoPerfil() != null) {
            membroAtual.setFotoPerfil(membroRequestDTO.getFotoPerfil());
        }
        if (membroRequestDTO.getFotoFundo() != null) {
            membroAtual.setFotoFundo(membroRequestDTO.getFotoFundo());
        }
        if (membroRequestDTO.getEventosPostadosId() != null) {
            List<Eventos> eventos = eventoRepository.findAllById(membroRequestDTO.getEventosPostadosId());
            membroAtual.setEventosPostados(eventos);
        }

        if (membroRequestDTO.getNoticiasPostadasId() != null) {
            List<Noticia> noticias = noticiaRepository.findAllById(membroRequestDTO.getNoticiasPostadasId());
            membroAtual.setNoticiasPostadas(noticias);
        }

        // Atualizar formações acadêmicas
        if (membroRequestDTO.getFormacoesAcademicas() != null) {
            membroAtual.getFormacoesAcademicas().clear();
            List<FormacaoAcademica> novasFormacoes = membroRequestDTO.getFormacoesAcademicas().stream()
                    .map(membroDTOConverter::toFormacaoAcademicaEntity)
                    .toList();
            novasFormacoes.forEach(formacao -> formacao.setMembro(membroAtual));
            membroAtual.getFormacoesAcademicas().addAll(novasFormacoes);
        }

        validateMembro(membroAtual);
        // Salvar as mudanças no membro
        Membro membroAtualizado = membroRepository.save(membroAtual);

        return membroDTOConverter.modelParaDTO(membroAtualizado);
    }


    // Buscar projetos por publicador
    public List<Projeto> buscarProjetosPublicados(Long publicadorId) {
        Membro publicador = membroRepository.findById(publicadorId)
                .orElseThrow(() -> new MembroNaoEncontradoException("Membro não encontrado com o ID: " + publicadorId));

        List<Projeto> projetos = projetoRepository.findByPublicador(publicador);
        if (projetos.isEmpty()) {
            throw new RuntimeException("Projeto não encontrado para o publicador com o ID: " + publicadorId);
        }
        return projetos;
    }

    // Buscar eventos por publicador
    public List<Eventos> buscarEventosPublicados(Long publicadorId) {
        Membro publicador = membroRepository.findById(publicadorId)
                .orElseThrow(() -> new MembroNaoEncontradoException("Membro não encontrado com o ID: " + publicadorId));

        List<Eventos> eventos = eventoRepository.findByPublicador(publicador);
        if (eventos.isEmpty()) {
            throw new RuntimeException("Evento não encontrado.");
        }
        return eventos;
    }

    public List<MembroResponseDTO> buscarMembrosPorNomeESobrenome(String nome, String sobrenome) {
        // Busca membros com base nos parâmetros fornecidos
        List<Membro> membros = membroRepository.findByNomeAndSobrenome(nome, sobrenome);
        if (membros.isEmpty()) {
            throw new MembroNaoEncontradoException("Nenhum membro encontrado com os parâmetros fornecidos.");
        }
        return membros.stream()
                .map(membroDTOConverter::modelParaDTO)
                .collect(Collectors.toList());
    }

    @Transactional
    public void favoritarProjeto(Long id, Long projetoId) {
        Membro membro = membroRepository.findById(id)
                .orElseThrow(() -> new MembroNaoEncontradoException("Membro não encontrado"));
        Projeto projeto = projetoRepository.findById(projetoId)
                .orElseThrow(() -> new ProjetoNaoEncontradoException("Projeto não encontrado"));

        if (!membro.getProjetosFavoritos().contains(projeto)) {
            membro.getProjetosFavoritos().add(projeto);
            membroRepository.save(membro);
        }
    }

    @Transactional
    public void desfavoritarProjeto(Long id, Long projetoId) {
        Membro membro = membroRepository.findById(id)
                .orElseThrow(() -> new MembroNaoEncontradoException("Membro não encontrado"));
        Projeto projeto = projetoRepository.findById(projetoId)
                .orElseThrow(() -> new ProjetoNaoEncontradoException("Projeto não encontrado"));

        membro.getProjetosFavoritos().remove(projeto);
        membroRepository.save(membro);
    }

    public List<ProjetoDTO> listarProjetosFavoritos(Long id) {
        Membro membro = membroRepository.findById(id)
                .orElseThrow(() -> new MembroNaoEncontradoException("Membro não encontrado"));
        return membro.getProjetosFavoritos().stream()
                .map(projetoDTOConverter::modelParaDTO)
                .collect(Collectors.toList());
    }


    // Validação de membro
    private void validateMembro(Membro membro) {
        if (membro.getNome() == null || membro.getNome().isEmpty()) {
            throw new RuntimeException("O nome não pode ser nulo ou vazio");
        }
        if (membro.getSobrenome() == null || membro.getSobrenome().isEmpty()) {
            throw new RuntimeException("O sobrenome não pode ser nulo ou vazio");
        }
        if (membro.getEmail() == null || membro.getEmail().isEmpty() || membro.getEmail().length() > 70) {
            throw new RuntimeException("O email não pode ser nulo, vazio ou ter mais de 70 caracteres.");
        }
        if (!membro.getEmail().matches("^[A-Za-z0-9+_.-]+@(.+)$")) {
            throw new RuntimeException("O email deve conter formatação válida.");
        }
        if (membro.getSenha() == null || membro.getSenha().isEmpty() || membro.getSenha().length() < 6) {
            throw new RuntimeException("A senha não pode ser nula, vazia e deve ter pelo menos 6 caracteres.");
        }
        // Validação adicional para formações
        if (membro.getFormacoesAcademicas() != null) {
            for (FormacaoAcademica formacao : membro.getFormacoesAcademicas()) {
                if (formacao.getAreaEstudo() == null || formacao.getAreaEstudo().isEmpty()) {
                    throw new RuntimeException("O nome da formação não pode ser nulo ou vazio.");
                }
                if (formacao.getInstituicao() == null || formacao.getInstituicao().isEmpty()) {
                    throw new RuntimeException("A instituição não pode ser nula ou vazia.");
                }
                if (formacao.getSituacao() == null) {
                    throw new RuntimeException("A situação da formação é obrigatória.");
                }
                if (formacao.getDiploma() == null) {
                    throw new RuntimeException("O diploma é obrigatório.");
                }
                if (formacao.getDataInicio() == null) {
                    throw new RuntimeException("A data de início da formação é obrigatória.");
                }
                if (formacao.getSituacao() == SituacaoFormacao.CONCLUIDO && formacao.getDataFim() == null) {
                    throw new RuntimeException("Formações concluídas devem ter data de fim.");
                }
            }
        }
    }

}
