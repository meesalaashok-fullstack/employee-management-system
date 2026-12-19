package com.example.employeemanagement.controller;

import com.example.employeemanagement.dto.EmployeeDocumentResponse;
import com.example.employeemanagement.entity.EmployeeDocument;
import com.example.employeemanagement.service.EmployeeDocumentService;
import com.example.employeemanagement.service.FileStorageService;

import jakarta.validation.constraints.Pattern;

import org.springframework.core.io.FileSystemResource;
import org.springframework.core.io.Resource;
import org.springframework.http.*;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.List;

@RestController
@RequestMapping("/api")
@Validated
public class EmployeeDocumentController {

    private final EmployeeDocumentService documentService;
    private final FileStorageService fileStorageService;

    public EmployeeDocumentController(
            EmployeeDocumentService documentService,
            FileStorageService fileStorageService) {

        this.documentService = documentService;
        this.fileStorageService = fileStorageService;
    }

    // 1. Upload Employee Document
    @PostMapping(
            value = "/employees/{employeeId}/documents",
            consumes = MediaType.MULTIPART_FORM_DATA_VALUE
    )
    public ResponseEntity<EmployeeDocumentResponse> uploadDocument(

            @PathVariable Long employeeId,

            @RequestParam
            @Pattern(
                    regexp = "RESUME|ID_PROOF|OFFER_LETTER",
                    message = "Invalid document type"
            )
            String documentType,

            @RequestParam("file") MultipartFile file
    ) throws IOException {

        EmployeeDocumentResponse response =
                documentService.uploadDocument(
                        employeeId,
                        documentType,
                        file
                );

        return ResponseEntity.status(HttpStatus.CREATED).body(response);
    }

    // 2. Get Employee Documents
    @GetMapping("/employees/{employeeId}/documents")
    public ResponseEntity<List<EmployeeDocumentResponse>>
    getEmployeeDocuments(@PathVariable Long employeeId) {

        return ResponseEntity.ok(
                documentService.getEmployeeDocuments(employeeId)
        );
    }

    // 3. Download Document
    @GetMapping("/documents/{documentId}/download")
    public ResponseEntity<Resource> downloadDocument(
            @PathVariable Long documentId) throws IOException {

        EmployeeDocument document =
                documentService.getDocumentById(documentId);

        Path filePath =
                fileStorageService.loadFile(document.getFilePath());

        if (!Files.isRegularFile(filePath)) {
            return ResponseEntity.notFound().build();
        }

        Resource resource = new FileSystemResource(filePath);

        MediaType mediaType =
                MediaType.parseMediaType(document.getContentType());

        return ResponseEntity.ok()
                .contentType(mediaType)
                .header(
                        HttpHeaders.CONTENT_DISPOSITION,
                        ContentDisposition.attachment()
                                .filename(document.getFileName())
                                .build()
                                .toString()
                )
                .body(resource);
    }

    @DeleteMapping("/documents/{documentId}")
    public ResponseEntity<Void> deleteDocument(
            @PathVariable Long documentId) throws IOException {

        documentService.deleteDocument(documentId);

        return ResponseEntity.noContent().build();
    }
}