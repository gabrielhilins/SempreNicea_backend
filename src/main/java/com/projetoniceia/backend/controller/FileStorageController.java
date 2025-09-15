package com.projetoniceia.backend.controller;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.*;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.stereotype.Controller;
import org.springframework.util.StringUtils;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.client.RestTemplate;
import org.springframework.web.multipart.MultipartFile;

import javax.imageio.ImageIO;
import javax.imageio.ImageWriter;
import javax.imageio.stream.ImageOutputStream;
import java.awt.image.BufferedImage;
import java.io.*;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.*;

@Controller
@RequestMapping("/api/files")
public class FileStorageController {

    private static final Logger logger = LoggerFactory.getLogger(FileStorageController.class);
    private final RestTemplate restTemplate;
    private final String supabaseUrl;
    private final String supabaseKey;
    private final String bucketName = "uploads";
    private final String baseUrl;

    public FileStorageController(
            @Value("${supabase.url}") String supabaseUrl,
            @Value("${supabase.key}") String supabaseKey,
            @Value("${app.base-url}") String baseUrl,
            RestTemplate restTemplate) {
        this.supabaseUrl = supabaseUrl;
        this.supabaseKey = supabaseKey;
        this.baseUrl = baseUrl;
        this.restTemplate = restTemplate;
    }

    // Upload imagem para eventos com suporte a recorte
    @PreAuthorize("hasAnyRole('ADMIN', 'MEMBRO')")
    @PostMapping("/upload-evento-imagem")
    public ResponseEntity<Map<String, String>> uploadImagemEvento(
            @RequestParam("file") MultipartFile file,
            @RequestParam(value = "cropX", defaultValue = "0") int cropX,
            @RequestParam(value = "cropY", defaultValue = "0") int cropY,
            @RequestParam(value = "cropWidth", defaultValue = "0") int cropWidth,
            @RequestParam(value = "cropHeight", defaultValue = "0") int cropHeight) {
        return uploadImagem(file, "evento", cropX, cropY, cropWidth, cropHeight);
    }

    // Upload imagem para área temática com suporte a recorte
    @PreAuthorize("hasAnyRole('ADMIN')")
    @PostMapping("/upload-area-tematica-imagem")
    public ResponseEntity<Map<String, String>> uploadImagemAreaTematica(
            @RequestParam("file") MultipartFile file,
            @RequestParam(value = "cropX", defaultValue = "0") int cropX,
            @RequestParam(value = "cropY", defaultValue = "0") int cropY,
            @RequestParam(value = "cropWidth", defaultValue = "0") int cropWidth,
            @RequestParam(value = "cropHeight", defaultValue = "0") int cropHeight) {
        return uploadImagem(file, "area-tematica", cropX, cropY, cropWidth, cropHeight);
    }

    // Upload imagem para notícias com suporte a recorte
    @PreAuthorize("hasAnyRole('ADMIN', 'MEMBRO')")
    @PostMapping("/upload-noticia-imagem")
    public ResponseEntity<Map<String, String>> uploadImagemNoticia(
            @RequestParam("file") MultipartFile file,
            @RequestParam(value = "cropX", defaultValue = "0") int cropX,
            @RequestParam(value = "cropY", defaultValue = "0") int cropY,
            @RequestParam(value = "cropWidth", defaultValue = "0") int cropWidth,
            @RequestParam(value = "cropHeight", defaultValue = "0") int cropHeight) {
        return uploadImagem(file, "noticia", cropX, cropY, cropWidth, cropHeight);
    }

    // Upload imagem para projetos com suporte a recorte
    @PreAuthorize("hasAnyRole('ADMIN', 'MEMBRO')")
    @PostMapping("/upload-projeto-imagem")
    public ResponseEntity<Map<String, String>> uploadImagemProjeto(
            @RequestParam("file") MultipartFile file,
            @RequestParam(value = "cropX", defaultValue = "0") int cropX,
            @RequestParam(value = "cropY", defaultValue = "0") int cropY,
            @RequestParam(value = "cropWidth", defaultValue = "0") int cropWidth,
            @RequestParam(value = "cropHeight", defaultValue = "0") int cropHeight) {
        return uploadImagem(file, "projeto", cropX, cropY, cropWidth, cropHeight);
    }

    // Upload arquivo para eventos
    @PreAuthorize("hasAnyRole('ADMIN', 'MEMBRO')")
    @PostMapping("/upload-evento-arquivo")
    public ResponseEntity<Map<String, String>> uploadArquivoEvento(@RequestParam("file") MultipartFile file) {
        return uploadArquivo(file, "evento");
    }

    // Upload arquivo para notícias
    @PreAuthorize("hasAnyRole('ADMIN', 'MEMBRO')")
    @PostMapping("/upload-noticia-arquivo")
    public ResponseEntity<Map<String, String>> uploadArquivoNoticia(@RequestParam("file") MultipartFile file) {
        return uploadArquivo(file, "noticia");
    }

    // Upload arquivo para projetos
    @PreAuthorize("hasAnyRole('ADMIN', 'MEMBRO')")
    @PostMapping("/upload-projeto-arquivo")
    public ResponseEntity<Map<String, String>> uploadArquivoProjeto(@RequestParam("file") MultipartFile file) {
        return uploadArquivo(file, "projeto");
    }

    // Upload arquivo para veritas in caritate
    @PreAuthorize("hasAnyRole('ADMIN')")
    @PostMapping("/upload-veritas-arquivo")
    public ResponseEntity<Map<String, String>> uploadArquivoVeritas(@RequestParam("file") MultipartFile file) {
        return uploadArquivo(file, "veritas");
    }

    // Upload arquivo para bibliografia
    @PreAuthorize("hasAnyRole('ADMIN')")
    @PostMapping("/upload-bibliografia-arquivo")
    public ResponseEntity<Map<String, String>> uploadArquivoBibliografia(@RequestParam("file") MultipartFile file) {
        return uploadArquivo(file, "bibliografia");
    }

    // Upload imagem de perfil para membros com suporte a recorte
    @PreAuthorize("hasAnyRole('ADMIN', 'MEMBRO')")
    @PostMapping("/upload-membro-perfil")
    public ResponseEntity<Map<String, String>> uploadImagemMembroPerfil(
            @RequestParam("file") MultipartFile file,
            @RequestParam(value = "cropX", defaultValue = "0") int cropX,
            @RequestParam(value = "cropY", defaultValue = "0") int cropY,
            @RequestParam(value = "cropWidth", defaultValue = "0") int cropWidth,
            @RequestParam(value = "cropHeight", defaultValue = "0") int cropHeight) {
        return uploadImagem(file, "membro-perfil", cropX, cropY, cropWidth, cropHeight);
    }

    // Upload imagem de fundo para membros com suporte a recorte
    @PreAuthorize("hasAnyRole('ADMIN', 'MEMBRO')")
    @PostMapping("/upload-membro-fundo")
    public ResponseEntity<Map<String, String>> uploadImagemMembroFundo(
            @RequestParam("file") MultipartFile file,
            @RequestParam(value = "cropX", defaultValue = "0") int cropX,
            @RequestParam(value = "cropY", defaultValue = "0") int cropY,
            @RequestParam(value = "cropWidth", defaultValue = "0") int cropWidth,
            @RequestParam(value = "cropHeight", defaultValue = "0") int cropHeight) {
        return uploadImagem(file, "membro-fundo", cropX, cropY, cropWidth, cropHeight);
    }

    // Upload imagem de perfil para usuários com suporte a recorte
    @PreAuthorize("hasAnyRole('ADMIN', 'USUARIO')")
    @PostMapping("/upload-usuario-perfil")
    public ResponseEntity<Map<String, String>> uploadImagemUsuarioPerfil(
            @RequestParam("file") MultipartFile file,
            @RequestParam(value = "cropX", defaultValue = "0") int cropX,
            @RequestParam(value = "cropY", defaultValue = "0") int cropY,
            @RequestParam(value = "cropWidth", defaultValue = "0") int cropWidth,
            @RequestParam(value = "cropHeight", defaultValue = "0") int cropHeight) {
        return uploadImagem(file, "usuario-perfil", cropX, cropY, cropWidth, cropHeight);
    }

    // Serve arquivos armazenados
    @GetMapping("/uploads/{tipo}/{fileName:.+}")
    public ResponseEntity<?> serveFile(@PathVariable String tipo, @PathVariable String fileName) {
        try {
            String filePath = tipo + "/" + fileName;
            String publicUrl = String.format("%s/storage/v1/object/public/%s/%s", supabaseUrl, bucketName, filePath);
            return ResponseEntity.ok()
                    .header(HttpHeaders.LOCATION, publicUrl)
                    .build();
        } catch (Exception e) {
            logger.error("Erro ao servir arquivo: {}", fileName, e);
            return ResponseEntity.status(500).body(Map.of("error", "Erro ao servir arquivo: " + e.getMessage()));
        }
    }

    // Upload de imagem com suporte a recorte
    private ResponseEntity<Map<String, String>> uploadImagem(MultipartFile file, String tipo, int cropX, int cropY, int cropWidth, int cropHeight) {
        try {
            if (file.isEmpty()) {
                return ResponseEntity.badRequest().body(Map.of("error", "Arquivo vazio"));
            }

            String originalFileName = file.getOriginalFilename();
            String fileName = generateUniqueFileName(originalFileName);
            if (!isImagemTypeAllowed(fileName)) {
                return ResponseEntity.badRequest().body(Map.of("error", "Tipo de imagem não permitido"));
            }

            String extension = fileName.substring(fileName.lastIndexOf(".") + 1).toLowerCase();
            String imageFormat = extension.equals("jpg") || extension.equals("jpeg") ? "JPEG" : "PNG";
            String filePath = tipo + "/" + fileName;
            String uploadUrl = String.format("%s/storage/v1/object/%s/%s", supabaseUrl, bucketName, filePath);

            HttpHeaders headers = new HttpHeaders();
            headers.set("Authorization", "Bearer " + supabaseKey);
            headers.setContentType(MediaType.parseMediaType("image/" + extension));

            byte[] fileBytes;
            if (cropWidth > 0 && cropHeight > 0) {
                BufferedImage originalImage = ImageIO.read(file.getInputStream());
                int originalWidth = originalImage.getWidth();
                int originalHeight = originalImage.getHeight();

                if (cropX < 0 || cropY < 0 || cropWidth <= 0 || cropHeight <= 0) {
                    return ResponseEntity.badRequest().body(Map.of("error", "Parâmetros de recorte inválidos: valores negativos ou zero"));
                }
                if (cropX + cropWidth > originalWidth || cropY + cropHeight > originalHeight) {
                    return ResponseEntity.badRequest().body(Map.of("error", "Parâmetros de recorte excedem as dimensões da imagem"));
                }

                if (cropX == 0 && cropY == 0 && cropWidth == originalWidth && cropHeight == originalHeight) {
                    fileBytes = file.getBytes();
                    logger.info("Recorte igual ao tamanho original, imagem salva sem recorte: {}", fileName);
                } else {
                    BufferedImage croppedImage = originalImage.getSubimage(cropX, cropY, cropWidth, cropHeight);
                    Path tempFile = Files.createTempFile("cropped_", "." + extension);
                    try {
                        if (imageFormat.equals("JPEG")) {
                            Iterator<ImageWriter> writers = ImageIO.getImageWritersByFormatName("JPEG");
                            if (writers.hasNext()) {
                                ImageWriter writer = writers.next();
                                try (ImageOutputStream ios = ImageIO.createImageOutputStream(tempFile.toFile())) {
                                    writer.setOutput(ios);
                                    writer.write(null, new javax.imageio.IIOImage(croppedImage, null, null), null);
                                } finally {
                                    writer.dispose();
                                }
                            }
                        } else {
                            ImageIO.write(croppedImage, imageFormat, tempFile.toFile());
                        }
                        fileBytes = Files.readAllBytes(tempFile);
                        Files.delete(tempFile);
                        logger.info("Imagem recortada e salva: {}", fileName);
                    } catch (IOException e) {
                        Files.deleteIfExists(tempFile);
                        throw e;
                    }
                }
            } else {
                fileBytes = file.getBytes();
                logger.info("Imagem original salva: {}", fileName);
            }

            HttpEntity<byte[]> requestEntity = new HttpEntity<>(fileBytes, headers);
            ResponseEntity<String> response = restTemplate.exchange(uploadUrl, HttpMethod.POST, requestEntity, String.class);

            if (!response.getStatusCode().is2xxSuccessful()) {
                logger.error("Erro ao fazer upload da imagem: {}", response.getStatusCode());
                return ResponseEntity.status(500).body(Map.of("error", "Erro ao fazer upload da imagem: " + response.getStatusCode()));
            }

            String fileUrl = String.format("%s/storage/v1/object/public/%s/%s", supabaseUrl, bucketName, filePath);
            logger.info("Imagem salva: {}", fileUrl);

            return ResponseEntity.ok(Map.of("mediaUrl", fileUrl));
        } catch (Exception e) {
            logger.error("Erro ao salvar imagem: {}", file.getOriginalFilename(), e);
            return ResponseEntity.badRequest().body(Map.of("error", "Erro ao salvar imagem: " + e.getMessage()));
        }
    }

    // Upload de arquivo sem recorte
    private ResponseEntity<Map<String, String>> uploadArquivo(MultipartFile file, String tipo) {
        try {
            if (file.isEmpty()) {
                return ResponseEntity.badRequest().body(Map.of("error", "Arquivo vazio"));
            }

            String fileName = generateUniqueFileName(file.getOriginalFilename());
            if (!isArquivoTypeAllowed(fileName)) {
                return ResponseEntity.badRequest().body(Map.of("error", "Tipo de arquivo não permitido"));
            }

            String filePath = tipo + "/" + fileName;
            String uploadUrl = String.format("%s/storage/v1/object/%s/%s", supabaseUrl, bucketName, filePath);

            HttpHeaders headers = new HttpHeaders();
            headers.set("Authorization", "Bearer " + supabaseKey);
            headers.setContentType(MediaType.APPLICATION_PDF);

            HttpEntity<byte[]> requestEntity = new HttpEntity<>(file.getBytes(), headers);
            ResponseEntity<String> response = restTemplate.exchange(uploadUrl, HttpMethod.POST, requestEntity, String.class);

            if (!response.getStatusCode().is2xxSuccessful()) {
                logger.error("Erro ao fazer upload do arquivo: {}", response.getStatusCode());
                return ResponseEntity.status(500).body(Map.of("error", "Erro ao fazer upload do arquivo: " + response.getStatusCode()));
            }

            String fileUrl = String.format("%s/storage/v1/object/public/%s/%s", supabaseUrl, bucketName, filePath);
            logger.info("Arquivo salvo: {}", fileUrl);

            return ResponseEntity.ok(Map.of("mediaUrl", fileUrl));
        } catch (Exception e) {
            logger.error("Erro ao salvar arquivo: {}", file.getOriginalFilename(), e);
            return ResponseEntity.badRequest().body(Map.of("error", "Erro ao salvar arquivo: " + e.getMessage()));
        }
    }

    // Gera um nome de arquivo único
    private String generateUniqueFileName(String originalFileName) throws IOException {
        String sanitized = sanitizeFileName(originalFileName);
        String extension = sanitized.substring(sanitized.lastIndexOf("."));
        String uniqueName = UUID.randomUUID().toString();
        return uniqueName + extension;
    }

    // Sanitiza o nome do arquivo
    private String sanitizeFileName(String fileName) throws IOException {
        if (!StringUtils.hasText(fileName)) {
            throw new IOException("Nome do arquivo inválido");
        }
        String sanitized = StringUtils.cleanPath(fileName).replaceAll("[^a-zA-Z0-9._-]", "");
        if (sanitized.isBlank()) {
            throw new IOException("Nome do arquivo inválido após sanitização");
        }
        return sanitized;
    }

    // Verifica se o tipo de imagem é permitido
    private boolean isImagemTypeAllowed(String fileName) {
        String extension = fileName.substring(fileName.lastIndexOf(".") + 1).toLowerCase();
        return List.of("jpg", "jpeg", "png").contains(extension);
    }

    // Verifica se o tipo de arquivo é permitido
    private boolean isArquivoTypeAllowed(String fileName) {
        String extension = fileName.substring(fileName.lastIndexOf(".") + 1).toLowerCase();
        return List.of("pdf").contains(extension);
    }
}