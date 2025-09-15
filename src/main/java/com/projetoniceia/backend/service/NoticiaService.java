package com.projetoniceia.backend.service;

import com.projetoniceia.backend.dto.NoticiaDTO.NoticiaDTO;
import com.projetoniceia.backend.dto.ProjetoDTO.ProjetoDTO;
import com.projetoniceia.backend.exception.Noticia.NoticiaNaoEncontradaException;
import com.projetoniceia.backend.exception.Projeto.InvalidProjetoException;
import com.projetoniceia.backend.model.Membro;
import com.projetoniceia.backend.model.Noticia;
import com.projetoniceia.backend.model.Enum.Status;
import com.projetoniceia.backend.model.Projeto;
import com.projetoniceia.backend.repository.MembroRepository;
import com.projetoniceia.backend.repository.NoticiaRepository;
import com.projetoniceia.backend.service.converters.NoticiaDTOConverter;
import jakarta.mail.MessagingException;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;
import java.util.stream.Collectors;

@Service
public class NoticiaService {

    @Autowired
    private NoticiaRepository noticiaRepository;

    @Autowired
    private MembroRepository membroRepository;

    @Autowired
    private NoticiaDTOConverter noticiaDTOConverter;

    @Autowired
    private EmailService emailService;

    // Solicitar uma nova notícia
    public NoticiaDTO solicitarNoticia(NoticiaDTO noticiaDTO) {
        Membro publicador = membroRepository.findById(noticiaDTO.getPublicadorId())
                .orElseThrow(() -> new IllegalArgumentException("Publicador não encontrado com o ID: " + noticiaDTO.getPublicadorId()));
        Noticia noticia = noticiaDTOConverter.converterDtoParaModel(noticiaDTO);
        validateNoticia(noticia);
        noticia.setPublicadorNoticia(publicador);
        noticia.setStatus(Status.SOLICITADO);
        noticia.setDataPublicacao(null); // Data será definida na aprovação
        Noticia savedNoticia = noticiaRepository.save(noticia);
        return noticiaDTOConverter.converterModelParaDto(savedNoticia);
    }

    // Criar notícia diretamente (apenas admin)
    public NoticiaDTO criarNoticia(NoticiaDTO noticiaDTO) {
        Membro publicador = membroRepository.findById(noticiaDTO.getPublicadorId())
                .orElseThrow(() -> new IllegalArgumentException("Publicador não encontrado com o ID: " + noticiaDTO.getPublicadorId()));
        Noticia noticia = noticiaDTOConverter.converterDtoParaModel(noticiaDTO);
        validateNoticia(noticia);
        noticia.setPublicadorNoticia(publicador);
        noticia.setStatus(Status.APROVADO);
        noticia.setDataPublicacao(LocalDateTime.now());
        Noticia savedNoticia = noticiaRepository.save(noticia);
        return noticiaDTOConverter.converterModelParaDto(savedNoticia);
    }

    // Aprovar notícia
    public NoticiaDTO aprovarNoticia(Long id) {
        Noticia noticia = noticiaRepository.findById(id)
                .orElseThrow(() -> new NoticiaNaoEncontradaException("Notícia não encontrada com id: " + id));
        if (noticia.getStatus() != Status.SOLICITADO) {
            throw new IllegalArgumentException("A notícia não está no estado SOLICITADO.");
        }
        noticia.setStatus(Status.APROVADO);
        noticia.setDataPublicacao(LocalDateTime.now());
        Noticia savedNoticia = noticiaRepository.save(noticia);

        // Send email notification
        try {
            String mensagem = "<h3>Notificação do Sistema Sempre Niceia</h3><p>Sua notícia '" + noticia.getTitulo() + "' foi aprovada com sucesso!</p>";
            emailService.enviarEmail(
                    noticia.getPublicadorNoticia().getEmail(),
                    "Aprovação de Notícia",
                    mensagem
            );
        } catch (MessagingException e) {
            throw new RuntimeException("Falha ao enviar e-mail para publicador da notícia ID: " + id, e);
        }
        return noticiaDTOConverter.converterModelParaDto(savedNoticia);
    }

    // Rejeitar notícia
    public NoticiaDTO rejeitarNoticia(Long id) {
        Noticia noticia = noticiaRepository.findById(id)
                .orElseThrow(() -> new NoticiaNaoEncontradaException("Notícia não encontrada com id: " + id));
        if (noticia.getStatus() != Status.SOLICITADO) {
            throw new IllegalArgumentException("A notícia não está no estado SOLICITADO.");
        }
        noticia.setStatus(Status.REJEITADO);
        Noticia savedNoticia = noticiaRepository.save(noticia);

        // Send email notification
        try {
            String mensagem = "<h3>Notificação do Sistema Sempre Niceia</h3><p>Sua notícia '" + noticia.getTitulo() + "' foi rejeitada.</p>";
            emailService.enviarEmail(
                    noticia.getPublicadorNoticia().getEmail(),
                    "Rejeição de Notícia",
                    mensagem
            );
        } catch (MessagingException e) {
            throw new RuntimeException("Falha ao enviar e-mail para publicador da notícia ID: " + id, e);
        }
        return noticiaDTOConverter.converterModelParaDto(savedNoticia);
    }

    // Listar notícias por status
    public List<NoticiaDTO> getNoticiasPorStatus(Status status) {
        List<Noticia> noticias = noticiaRepository.findByStatus(status);
        if (noticias.isEmpty()) {
            throw new NoticiaNaoEncontradaException("Nenhuma notícia encontrada com status: " + status);
        }
        return noticias.stream()
                .map(noticiaDTOConverter::converterModelParaDto)
                .collect(Collectors.toList());
    }

    // Métodos existentes ajustados
    public List<NoticiaDTO> listarTodasAsNoticias() {
        List<Noticia> noticias = noticiaRepository.findAll();
        return noticias.stream()
                .map(noticiaDTOConverter::converterModelParaDto)
                .collect(Collectors.toList());
    }

    public NoticiaDTO buscarPorId(Long id) {
        Noticia noticia = noticiaRepository.findById(id)
                .orElseThrow(() -> new NoticiaNaoEncontradaException("Notícia não encontrada com id: " + id));
        return noticiaDTOConverter.converterModelParaDto(noticia);
    }

    public NoticiaDTO atualizarNoticia(Long id, NoticiaDTO noticiaDTO) {
        Noticia noticiaExistente = noticiaRepository.findById(id)
                .orElseThrow(() -> new NoticiaNaoEncontradaException("Notícia não encontrada com id: " + id));
        if (noticiaDTO.getTitulo() != null && !noticiaDTO.getTitulo().isEmpty() && !noticiaDTO.getTitulo().equals(noticiaExistente.getTitulo())) {
            noticiaExistente.setTitulo(noticiaDTO.getTitulo());
        }
        if (noticiaDTO.getConteudo() != null && !noticiaDTO.getConteudo().isEmpty() && !noticiaDTO.getConteudo().equals(noticiaExistente.getConteudo())) {
            noticiaExistente.setConteudo(noticiaDTO.getConteudo());
        }
        if (noticiaDTO.getCategoria() != null && !noticiaDTO.getCategoria().isEmpty() && !noticiaDTO.getCategoria().equals(noticiaExistente.getCategoria())) {
            noticiaExistente.setCategoria(noticiaDTO.getCategoria());
        }
        if (noticiaDTO.getImagemUrl() != null && !noticiaDTO.getImagemUrl().isEmpty() && !noticiaDTO.getImagemUrl().equals(noticiaExistente.getImagemUrl())) {
            noticiaExistente.setImagemUrl(noticiaDTO.getImagemUrl());
        }
        if (noticiaDTO.getPublicadorId() != null) {
            Optional<Membro> publicador = membroRepository.findById(noticiaDTO.getPublicadorId());
            if (publicador.isEmpty()) {
                throw new InvalidProjetoException("Publicador com ID " + noticiaDTO.getPublicadorId() + " não encontrado.");
            }
            if (noticiaExistente.getPublicadorNoticia() == null || !publicador.get().equals(noticiaExistente.getPublicadorNoticia())) {
                noticiaExistente.setPublicadorNoticia(publicador.get());
            }
        }
        validateNoticia(noticiaExistente);
        Noticia noticiaAtualizada = noticiaRepository.save(noticiaExistente);
        return noticiaDTOConverter.converterModelParaDto(noticiaAtualizada);
    }

    public List<NoticiaDTO> buscarNoticiasRecentes(int limite) {
        Pageable pageable = PageRequest.of(0, limite);
        List<Noticia> noticias = noticiaRepository.findByStatusOrderByDataPublicacaoDesc(Status.APROVADO, pageable);

        if (noticias.isEmpty()) {
            throw new NoticiaNaoEncontradaException("Nenhuma notícia aprovada encontrada.");
        }

        return noticias.stream()
                .map(noticiaDTOConverter::converterModelParaDto)
                .collect(Collectors.toList());
    }


    public void deletarNoticia(Long id) {
        Noticia noticia = noticiaRepository.findById(id)
                .orElseThrow(() -> new NoticiaNaoEncontradaException("Notícia não encontrada com id: " + id));
        noticiaRepository.delete(noticia);
    }

    public NoticiaDTO buscarPorTitulo(String titulo) {
        Noticia noticia = noticiaRepository.findByTitulo(titulo);
        if (noticia == null) {
            throw new NoticiaNaoEncontradaException("Notícia não encontrada com o título informado");
        }
        return noticiaDTOConverter.converterModelParaDto(noticia);
    }

    public List<NoticiaDTO> buscarPorPalavraChaveNoTitulo(String palavraChave) {
        List<Noticia> noticias = noticiaRepository.findByTituloContainingIgnoreCaseAndStatus(palavraChave, Status.APROVADO);
        if (noticias.isEmpty()) {
            throw new InvalidProjetoException("Nenhum projeto aprovado encontrado com a palavra-chave: " + palavraChave);
        }
        return noticias.stream()
                .map(noticiaDTOConverter::converterModelParaDto)
                .collect(Collectors.toList());
    }

    public List<NoticiaDTO> buscarPorCategoria(String categoria) {
        List<Noticia> noticias = noticiaRepository.findByCategoria(categoria);
        return noticias.stream()
                .map(noticiaDTOConverter::converterModelParaDto)
                .collect(Collectors.toList());
    }

    public List<NoticiaDTO> buscarPorDataPublicacao(LocalDateTime dataPublicacao) {
        List<Noticia> noticias = noticiaRepository.findByDataPublicacao(dataPublicacao);
        return noticias.stream()
                .map(noticiaDTOConverter::converterModelParaDto)
                .collect(Collectors.toList());
    }

    private void validateNoticia(Noticia noticia) {
        if (noticia.getTitulo() == null || noticia.getTitulo().isBlank() || noticia.getTitulo().length() > 255) {
            throw new IllegalArgumentException("O título da notícia não pode estar vazio ou ser maior que 255 caracteres.");
        }
        if (noticia.getConteudo() == null || noticia.getConteudo().isBlank() || noticia.getConteudo().length() > 500) {
            throw new IllegalArgumentException("O conteúdo da notícia não pode estar vazio ou ser maior que 500 caracteres.");
        }
        if (noticia.getCategoria() == null || noticia.getCategoria().isBlank()) {
            throw new IllegalArgumentException("A categoria da notícia não pode estar vazia.");
        }
    }
}