package com.projetoniceia.backend.service;

import com.projetoniceia.backend.dto.ProjetoDTO.ProjetoDTO;
import com.projetoniceia.backend.exception.Membro.MembroNaoEncontradoException;
import com.projetoniceia.backend.exception.Projeto.InvalidProjetoException;
import com.projetoniceia.backend.exception.Projeto.ProjetoNaoEncontradoException;
import com.projetoniceia.backend.model.AreasTematicas;
import com.projetoniceia.backend.model.Membro;
import com.projetoniceia.backend.model.Projeto;
import com.projetoniceia.backend.model.Enum.Status;
import com.projetoniceia.backend.repository.AreasTematicasRepository;
import com.projetoniceia.backend.repository.MembroRepository;
import com.projetoniceia.backend.repository.ProjetoRepository;
import com.projetoniceia.backend.service.converters.ProjetoDTOConverter;
import jakarta.mail.MessagingException;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;
import java.util.stream.Collectors;

@Service
public class ProjetoService {

    @Autowired
    private ProjetoRepository projetoRepository;

    @Autowired
    private MembroRepository membroRepository;

    @Autowired
    private AreasTematicasRepository areasTematicasRepository;

    @Autowired
    private EmailService emailService;

    @Autowired
    private ProjetoDTOConverter projetoDTOConverter;

    // Solicitar um novo projeto
    public ProjetoDTO solicitarProjeto(ProjetoDTO projetoDto) {
        Projeto projeto = projetoDTOConverter.dtoParaModel(projetoDto);
        validateProjeto(projeto);
        projeto.setStatus(Status.SOLICITADO);
        projeto.setDataPublicado(null); // Data será definida na aprovação
        Projeto savedProjeto = projetoRepository.save(projeto);
        return projetoDTOConverter.modelParaDTO(savedProjeto);
    }

    // Inserir projeto diretamente (apenas admin)
    public ProjetoDTO insertProjeto(ProjetoDTO projetoDto) {
        Projeto projeto = projetoDTOConverter.dtoParaModel(projetoDto);
        validateProjeto(projeto);
        projeto.setStatus(Status.APROVADO);
        projeto.setDataPublicado(LocalDateTime.now());
        Projeto savedProjeto = projetoRepository.save(projeto);
        return projetoDTOConverter.modelParaDTO(savedProjeto);
    }

    // Aprovar projeto
    public ProjetoDTO aprovarProjeto(Long id) {
        Projeto projeto = projetoRepository.findById(id)
                .orElseThrow(() -> new ProjetoNaoEncontradoException("Projeto não encontrado com id: " + id));
        if (projeto.getStatus() != Status.SOLICITADO) {
            throw new InvalidProjetoException("O projeto não está no estado SOLICITADO.");
        }
        projeto.setStatus(Status.APROVADO);
        projeto.setDataPublicado(LocalDateTime.now());
        Projeto savedProjeto = projetoRepository.save(projeto);

        try {
            String mensagem = "<h3>Notificação do Sistema Sempre Niceia</h3><p>Seu projeto '" + projeto.getTitulo() + "' foi aprovado com sucesso!</p>";
            emailService.enviarEmail(
                    projeto.getPublicador().getEmail(),
                    "Aprovação de Projeto",
                    mensagem
            );
        } catch (MessagingException e) {
            throw new RuntimeException("Falha ao enviar e-mail para publicador do projeto ID: " + id, e);
        }
        return projetoDTOConverter.modelParaDTO(savedProjeto);
    }

    // Rejeitar projeto
    public ProjetoDTO rejeitarProjeto(Long id) {
        Projeto projeto = projetoRepository.findById(id)
                .orElseThrow(() -> new ProjetoNaoEncontradoException("Projeto não encontrado com id: " + id));
        if (projeto.getStatus() != Status.SOLICITADO) {
            throw new InvalidProjetoException("O projeto não está no estado SOLICITADO.");
        }
        projeto.setStatus(Status.REJEITADO);
        Projeto savedProjeto = projetoRepository.save(projeto);

        // Send email notification
        try {
            String mensagem = "<h3>Notificação do Sistema Sempre Niceia</h3><p>Seu projeto '" + projeto.getTitulo() + "' foi rejeitado.</p>";
            emailService.enviarEmail(
                    projeto.getPublicador().getEmail(),
                    "Rejeição de Projeto",
                    mensagem
            );
        } catch (MessagingException e) {
            throw new RuntimeException("Falha ao enviar e-mail para publicador do projeto ID: " + id, e);
        }
        return projetoDTOConverter.modelParaDTO(savedProjeto);
    }

    // Listar projetos por status
    public List<ProjetoDTO> getProjetosPorStatus(Status status) {
        List<Projeto> projetos = projetoRepository.findByStatus(status);
        if (projetos.isEmpty()) {
            throw new ProjetoNaoEncontradoException("Nenhum projeto encontrado com status: " + status);
        }
        return projetos.stream()
                .map(projetoDTOConverter::modelParaDTO)
                .collect(Collectors.toList());
    }

    // Métodos existentes ajustados
    public ProjetoDTO buscarPorId(Long id) {
        Projeto projeto = projetoRepository.findById(id)
                .orElseThrow(() -> new ProjetoNaoEncontradoException("Projeto não encontrado com id: " + id));
        return projetoDTOConverter.modelParaDTO(projeto);
    }

    public List<ProjetoDTO> getAllProjeto() {
        List<Projeto> projetos = projetoRepository.findAll();
        if (projetos.isEmpty()) {
            throw new InvalidProjetoException("Nenhum projeto encontrado no sistema.");
        }
        return projetos.stream()
                .map(projetoDTOConverter::modelParaDTO)
                .collect(Collectors.toList());
    }

    public List<ProjetoDTO> getByTitulos(String titulo) {
        List<Projeto> projetos = projetoRepository.findByTitulo(titulo);
        if (projetos.isEmpty()) {
            throw new InvalidProjetoException("Nenhum projeto encontrado com o título: " + titulo);
        }
        return projetos.stream()
                .map(projetoDTOConverter::modelParaDTO)
                .collect(Collectors.toList());
    }

    public ProjetoDTO getProjetoByDataPostado(LocalDateTime dataPostado) {
        Projeto projeto = projetoRepository.findByDataPublicado(dataPostado)
                .orElseThrow(() -> new ProjetoNaoEncontradoException("Projeto não encontrado com a data fornecida."));
        return projetoDTOConverter.modelParaDTO(projeto);
    }

    public List<ProjetoDTO> buscarProjetosRecentes() {
        List<Projeto> projetos = projetoRepository.findTop5ByStatusOrderByDataPublicadoDesc(Status.APROVADO);
        if (projetos.isEmpty()) {
            throw new ProjetoNaoEncontradoException("Nenhum projeto aprovado encontrado.");
        }
        return projetos.stream()
                .map(projetoDTOConverter::modelParaDTO)
                .collect(Collectors.toList());
    }

    public List<ProjetoDTO> buscarPorPalavraChaveNoTitulo(String palavraChave) {
        List<Projeto> projetos = projetoRepository.findByTituloContainingIgnoreCaseAndStatus(palavraChave, Status.APROVADO);
        if (projetos.isEmpty()) {
            throw new InvalidProjetoException("Nenhum projeto aprovado encontrado com a palavra-chave: " + palavraChave);
        }
        return projetos.stream()
                .map(projetoDTOConverter::modelParaDTO)
                .collect(Collectors.toList());
    }

    public List<ProjetoDTO> getByPublicador(Long publicadorId) {
        Membro publicador = membroRepository.findById(publicadorId)
                .orElseThrow(() -> new MembroNaoEncontradoException("Membro não encontrado com o ID: " + publicadorId));
        List<Projeto> projetos = projetoRepository.findByPublicador(publicador);
        if (projetos.isEmpty()) {
            throw new InvalidProjetoException("Nenhum projeto encontrado com o publicador ID: " + publicadorId);
        }
        return projetos.stream()
                .map(projetoDTOConverter::modelParaDTO)
                .collect(Collectors.toList());
    }

    public List<ProjetoDTO> getByDescricao(String descricao) {
        List<Projeto> projetos = projetoRepository.findByDescricao(descricao);
        if (projetos.isEmpty()) {
            throw new InvalidProjetoException("Nenhum projeto encontrado com a descrição: " + descricao);
        }
        return projetos.stream()
                .map(projetoDTOConverter::modelParaDTO)
                .collect(Collectors.toList());
    }

    public void deleteById(Long id) {
        if (!projetoRepository.existsById(id)) {
            throw new InvalidProjetoException("O projeto com este ID não foi encontrado no sistema.");
        }
        projetoRepository.deleteById(id);
    }

    public ProjetoDTO updateProjetoById(Long id, ProjetoDTO projetoDTO) {
        if (projetoDTO == null) {
            throw new InvalidProjetoException("Os detalhes do projeto não podem ser nulos.");
        }
        Optional<Projeto> optionalProjeto = projetoRepository.findById(id);
        if (optionalProjeto.isEmpty()) {
            throw new InvalidProjetoException("Projeto não encontrado com ID: " + id);
        }
        Projeto projeto = optionalProjeto.get();
        if (projetoDTO.getTitulo() != null && !projetoDTO.getTitulo().isEmpty() && !projetoDTO.getTitulo().equals(projeto.getTitulo())) {
            projeto.setTitulo(projetoDTO.getTitulo());
        }
        if (projetoDTO.getDescricao() != null && !projetoDTO.getDescricao().isEmpty() && !projetoDTO.getDescricao().equals(projeto.getDescricao())) {
            projeto.setDescricao(projetoDTO.getDescricao());
        }
        if (projetoDTO.getImagem() != null && !projetoDTO.getImagem().isEmpty() && !projetoDTO.getImagem().equals(projeto.getImagem())) {
            projeto.setImagem(projetoDTO.getImagem());
        }
        if (projetoDTO.getArquivo() != null && !projetoDTO.getArquivo().isEmpty() && !projetoDTO.getArquivo().equals(projeto.getArquivo())) {
            projeto.setArquivo(projetoDTO.getArquivo());
        }
        if (projetoDTO.getPublicadorId() != null) {
            Optional<Membro> publicador = membroRepository.findById(projetoDTO.getPublicadorId());
            if (publicador.isEmpty()) {
                throw new InvalidProjetoException("Publicador com ID " + projetoDTO.getPublicadorId() + " não encontrado.");
            }
            if (!publicador.get().equals(projeto.getPublicador())) {
                projeto.setPublicador(publicador.get());
            }
        }
        if (projetoDTO.getContribuidoresId() != null && !projetoDTO.getContribuidoresId().isEmpty()) {
            List<Membro> contribuidores = membroRepository.findAllById(projetoDTO.getContribuidoresId());
            if (contribuidores.size() != projetoDTO.getContribuidoresId().size()) {
                throw new InvalidProjetoException("Alguns IDs de contribuidores não foram encontrados.");
            }
            if (!contribuidores.equals(projeto.getContribuidores())) {
                projeto.setContribuidores(contribuidores);
            }
        }

        // Atualiza área temática
        if (projetoDTO.getAreaTematicaId() != null) {
            Optional<AreasTematicas> areaTematica = areasTematicasRepository.findById(projetoDTO.getAreaTematicaId());
            if (areaTematica.isEmpty()) {
                throw new InvalidProjetoException("Área Temática com ID " + projetoDTO.getAreaTematicaId() + " não encontrada.");
            }
            if (!areaTematica.get().equals(projeto.getAreaTematica())) {
                projeto.setAreaTematica(areaTematica.get());
            }
        } else {
            throw new IllegalArgumentException("Área Temática é obrigatória para atualizar um projeto.");
        }
        validateProjeto(projeto);
        Projeto updatedProjeto = projetoRepository.save(projeto);
        return projetoDTOConverter.modelParaDTO(updatedProjeto);
    }

    private void validateProjeto(Projeto projeto) {
        if (projeto.getTitulo() == null || projeto.getTitulo().isEmpty() || projeto.getTitulo().length() > 400) {
            throw new InvalidProjetoException("O título do projeto não pode ser nulo, vazio ou maior que 400 caracteres.");
        }
        if (projeto.getDescricao() == null || projeto.getDescricao().isEmpty() || projeto.getDescricao().length() > 1200) {
            throw new InvalidProjetoException("A descrição do projeto não pode ser nula, vazia ou maior que 1200 caracteres.");
        }
        if (projeto.getPublicador() == null) {
            throw new InvalidProjetoException("O publicador do projeto não pode ser nulo.");
        }
    }
}