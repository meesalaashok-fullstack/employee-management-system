package com.example.employeemanagement.service;

import com.example.employeemanagement.dto.EmployeeDocumentResponse;
import com.example.employeemanagement.entity.Employee;
import com.example.employeemanagement.entity.EmployeeDocument;
import com.example.employeemanagement.exception.ResourceNotFoundException;
import com.example.employeemanagement.repository.EmployeeDocumentRepository;
import com.example.employeemanagement.repository.EmployeeRepository;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.multipart.MultipartFile;

import java.io.IOException;
import java.time.LocalDateTime;
import java.util.List;

@Service
public class EmployeeDocumentService {

    private final EmployeeDocumentRepository documentRepository;
    private final EmployeeRepository employeeRepository;
    private final FileStorageService fileStorageService;
    private final CurrentUserService currentUserService;

    public EmployeeDocumentService(
            EmployeeDocumentRepository documentRepository,
            EmployeeRepository employeeRepository,
            FileStorageService fileStorageService, CurrentUserService currentUserService) {

        this.documentRepository = documentRepository;
        this.employeeRepository = employeeRepository;
        this.fileStorageService = fileStorageService;
        this.currentUserService = currentUserService;
    }

    @PreAuthorize("hasRole('ADMIN')")
    @Transactional
    public EmployeeDocumentResponse uploadDocument(
            Long employeeId,
            String documentType,
            MultipartFile file) throws IOException {

        Employee employee = employeeRepository.findById(employeeId)
                .orElseThrow(() -> new ResourceNotFoundException(
                        "Employee not found with id: " + employeeId));

        String storedFileName = fileStorageService.storeFile(file);

        try {
            EmployeeDocument document = new EmployeeDocument(
                    employee,
                    file.getOriginalFilename(),
                    storedFileName,
                    documentType,
                    file.getContentType(),
                    file.getSize(),
                    LocalDateTime.now()
            );

            EmployeeDocument saved =
                    documentRepository.save(document);

            return mapToResponse(saved);

        } catch (RuntimeException ex) {
            fileStorageService.deleteFile(storedFileName);
            throw ex;
        }
    }

    @PreAuthorize("hasAnyRole('ADMIN', 'USER')")
    @Transactional(readOnly = true)
    public List<EmployeeDocumentResponse> getEmployeeDocuments(
            Long employeeId) {

        if (!employeeRepository.existsById(employeeId)) {
            throw new ResourceNotFoundException(
                    "Employee not found with id: " + employeeId);
        }

        return documentRepository.findByEmployeeId(employeeId)
                .stream()
                .map(this::mapToResponse)
                .toList();
    }

    @PreAuthorize("hasAnyRole('ADMIN', 'USER')")
    @Transactional(readOnly = true)
    public EmployeeDocument getDocumentById(Long documentId) {

        return documentRepository.findById(documentId)
                .orElseThrow(() -> new ResourceNotFoundException(
                        "Document not found with id: " + documentId));
    }

    private EmployeeDocumentResponse mapToResponse(
            EmployeeDocument document) {

        return new EmployeeDocumentResponse(
                document.getId(),
                document.getEmployee().getId(),
                document.getFileName(),
                document.getDocumentType(),
                document.getContentType(),
                document.getFileSize(),
                document.getUploadedAt()
        );
    }

    @PreAuthorize("hasRole('ADMIN')")
    @Transactional
    public void deleteDocument(Long documentId) throws IOException {

        EmployeeDocument document = getDocumentById(documentId);

        fileStorageService.deleteFile(document.getFilePath());

        documentRepository.delete(document);
    }

    private void validateEmployeeAccess(Long employeeId) {

        boolean isAdmin = org.springframework.security.core.context
                .SecurityContextHolder.getContext()
                .getAuthentication()
                .getAuthorities()
                .stream()
                .anyMatch(authority ->
                        authority.getAuthority().equals("ROLE_ADMIN"));

        if (!isAdmin) {
            Long currentEmployeeId =
                    currentUserService.getCurrentEmployeeId();

            if (!currentEmployeeId.equals(employeeId)) {
                throw new org.springframework.security.access.AccessDeniedException(
                        "You are not allowed to access another employee's documents");
            }
        }
    }
}