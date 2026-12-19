package com.example.employeemanagement.config;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

import java.nio.file.Path;
import java.nio.file.Paths;

@Configuration
public class FileStorageConfig {

    @Value("${app.file.upload-dir}")
    private String uploadDir;

    @Bean
    public Path documentStoragePath() {
        return Paths.get(uploadDir)
                .toAbsolutePath()
                .normalize();
    }
}