package com.example.employeemanagement.service;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import org.springframework.web.multipart.MultipartFile;

import java.io.IOException;
import java.io.InputStream;
import java.nio.file.*;
import java.util.Map;
import java.util.UUID;

@Service
public class FileStorageService {

    private final Path storagePath;

    private static final long MAX_FILE_SIZE = 5 * 1024 * 1024;

    private static final Map<String, String> ALLOWED_TYPES = Map.of(
            "pdf", "application/pdf",
            "jpg", "image/jpeg",
            "jpeg", "image/jpeg",
            "png", "image/png"
    );

    public FileStorageService(
            @Value("${app.file.upload-dir}") String uploadDir) {

        this.storagePath = Paths.get(uploadDir)
                .toAbsolutePath()
                .normalize();
    }

    public String storeFile(MultipartFile file) throws IOException {

        if (file == null || file.isEmpty()) {
            throw new IllegalArgumentException("File cannot be empty");
        }

        if (file.getSize() > MAX_FILE_SIZE) {
            throw new IllegalArgumentException(
                    "File size cannot exceed 5 MB");
        }

        String originalFileName = file.getOriginalFilename();

        if (originalFileName == null ||
                originalFileName.isBlank() ||
                originalFileName.contains("/") ||
                originalFileName.contains("\\")) {

            throw new IllegalArgumentException("Invalid file name");
        }

        String extension = getExtension(originalFileName);

        String expectedContentType = ALLOWED_TYPES.get(extension);

        if (expectedContentType == null ||
                !expectedContentType.equalsIgnoreCase(file.getContentType())) {

            throw new IllegalArgumentException(
                    "Only PDF, JPG, JPEG and PNG files are allowed");
        }

        validateFileSignature(file, extension);

        Files.createDirectories(storagePath);

        String storedFileName = UUID.randomUUID() + "." + extension;

        Path targetPath = storagePath.resolve(storedFileName)
                .normalize();

        if (!targetPath.startsWith(storagePath)) {
            throw new IllegalArgumentException("Invalid file path");
        }

        try (InputStream inputStream = file.getInputStream()) {
            Files.copy(inputStream, targetPath);
        }

        return storedFileName;
    }

    private String getExtension(String fileName) {

        int dotIndex = fileName.lastIndexOf('.');

        if (dotIndex <= 0 || dotIndex == fileName.length() - 1) {
            throw new IllegalArgumentException(
                    "File extension is missing");
        }

        return fileName.substring(dotIndex + 1)
                .toLowerCase();
    }

    private void validateFileSignature(
            MultipartFile file, String extension) throws IOException {

        byte[] bytes;

        try (InputStream inputStream = file.getInputStream()) {
            bytes = inputStream.readNBytes(8);
        }

        boolean valid = switch (extension) {
            case "pdf" -> bytes.length >= 5 &&
                    bytes[0] == '%' &&
                    bytes[1] == 'P' &&
                    bytes[2] == 'D' &&
                    bytes[3] == 'F' &&
                    bytes[4] == '-';

            case "jpg", "jpeg" -> bytes.length >= 3 &&
                    (bytes[0] & 0xFF) == 0xFF &&
                    (bytes[1] & 0xFF) == 0xD8 &&
                    (bytes[2] & 0xFF) == 0xFF;

            case "png" -> bytes.length >= 8 &&
                    (bytes[0] & 0xFF) == 0x89 &&
                    bytes[1] == 'P' &&
                    bytes[2] == 'N' &&
                    bytes[3] == 'G';

            default -> false;
        };

        if (!valid) {
            throw new IllegalArgumentException(
                    "File content does not match its extension");
        }
    }

    public Path loadFile(String storedFileName) {

        Path filePath = storagePath.resolve(storedFileName)
                .normalize();

        if (!filePath.startsWith(storagePath) ||
                storedFileName.contains("/") ||
                storedFileName.contains("\\")) {

            throw new IllegalArgumentException("Invalid file path");
        }

        return filePath;
    }

    public void deleteFile(String storedFileName) throws IOException {

        Path filePath = loadFile(storedFileName);

        Files.deleteIfExists(filePath);
    }
}