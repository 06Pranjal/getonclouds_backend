package com.getonclouds.backend.controller;

import com.getonclouds.backend.dto.ApiResponse;
import com.getonclouds.backend.dto.StorageResponse;
import com.getonclouds.backend.entity.FileMetadata;
import com.getonclouds.backend.service.FileService;
import lombok.RequiredArgsConstructor;
import org.springframework.core.io.InputStreamResource;
import org.springframework.http.*;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

import java.io.IOException;
import java.time.LocalDateTime;
import java.util.List;

@RestController
@RequestMapping("/api/files")
@RequiredArgsConstructor
public class FileController {

    private final FileService fileService;

    // ================== UPLOAD ==================
    @PostMapping("/upload")
    public ResponseEntity<ApiResponse<Void>> uploadFile(
            @RequestParam("file") MultipartFile file,
            Authentication authentication) {

        try {
            fileService.uploadFile(file, authentication.getName());
            return ResponseEntity.ok(
                    new ApiResponse<>(
                            LocalDateTime.now(),
                            200,
                            "File uploaded successfully",
                            null
                    )
            );
        } catch (IOException e) {
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
                    .body(new ApiResponse<>(
                            LocalDateTime.now(),
                            500,
                            "File upload failed: " + e.getMessage(),
                            null
                    ));
        }
    }

    // ================== LIST ==================
    @GetMapping
    public ResponseEntity<ApiResponse<List<FileMetadata>>> listFiles(
            Authentication authentication) {

        List<FileMetadata> files = fileService.listFiles(authentication.getName());

        return ResponseEntity.ok(
                new ApiResponse<>(
                        LocalDateTime.now(),
                        200,
                        "Files fetched successfully",
                        files
                )
        );
    }

    // ================== DELETE ==================
    @DeleteMapping("/{id}")
    public ResponseEntity<ApiResponse<Void>> deleteFile(
            @PathVariable Long id,
            Authentication authentication) {

        fileService.deleteFile(id, authentication.getName());

        return ResponseEntity.ok(
                new ApiResponse<>(
                        LocalDateTime.now(),
                        200,
                        "File deleted successfully",
                        null
                )
        );
    }

    // ================== DOWNLOAD ==================
    @GetMapping("/download/{id}")
    public ResponseEntity<InputStreamResource> downloadFile(
            @PathVariable Long id,
            Authentication authentication) {

        return fileService.downloadFile(id, authentication.getName());
    }

    // ================== PREVIEW ==================
    @GetMapping("/preview/{id}")
    public ResponseEntity<InputStreamResource> previewFile(
            @PathVariable Long id,
            Authentication authentication) {

        return fileService.previewFile(id, authentication.getName());
    }

    // ================== STORAGE ==================
    @GetMapping("/storage")
    public ResponseEntity<ApiResponse<StorageResponse>> getStorageUsage(
            Authentication authentication) {

        StorageResponse response = fileService.getStorageUsage(authentication.getName());

        return ResponseEntity.ok(
                new ApiResponse<>(
                        LocalDateTime.now(),
                        200,
                        "Storage usage fetched",
                        response
                )
        );
    }
}