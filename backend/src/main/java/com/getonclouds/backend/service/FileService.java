package com.getonclouds.backend.service;

import com.getonclouds.backend.dto.StorageResponse;
import com.getonclouds.backend.entity.FileMetadata;
import com.getonclouds.backend.entity.User;
import com.getonclouds.backend.exception.ResourceNotFoundException;
import com.getonclouds.backend.exception.StorageLimitExceededException;
import com.getonclouds.backend.repository.FileMetadataRepository;
import com.getonclouds.backend.repository.UserRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.core.io.InputStreamResource;
import org.springframework.http.*;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.multipart.MultipartFile;
import software.amazon.awssdk.core.ResponseInputStream;
import software.amazon.awssdk.services.s3.model.GetObjectResponse;

import java.io.IOException;
import java.time.LocalDateTime;
import java.util.List;

@Service
@RequiredArgsConstructor
public class FileService {

    private final S3Service s3Service;
    private final FileMetadataRepository fileRepository;
    private final UserRepository userRepository;

    // ================= UPLOAD =================
    @Transactional
    public void uploadFile(MultipartFile file, String email) throws IOException {
        User user = getUserByEmail(email);

        if (user.getStorageUsed() + file.getSize() > user.getStorageLimit()) {
            throw new StorageLimitExceededException("Storage limit exceeded");
        }

        String key = null;

        try {
            key = s3Service.uploadFile(
                    file.getBytes(),
                    file.getOriginalFilename(),
                    file.getContentType()
            );

            FileMetadata metadata = FileMetadata.builder()
                    .fileName(file.getOriginalFilename())
                    .s3Key(key)
                    .size(file.getSize())
                    .contentType(file.getContentType())
                    .user(user)
                    .build();

            fileRepository.save(metadata);

            user.setStorageUsed(user.getStorageUsed() + file.getSize());
            userRepository.save(user);

        } catch (Exception e) {
            if (key != null) {
                s3Service.deleteFile(key);
            }
            throw e;
        }
    }

    // ================= LIST =================
    public List<FileMetadata> listFiles(String email) {
        User user = getUserByEmail(email);
        return fileRepository.findByUser(user);
    }

    // ================= DELETE =================
    @Transactional
    public void deleteFile(Long id, String email) {
        User user = getUserByEmail(email);

        FileMetadata file = fileRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("File not found"));

        if (!file.getUser().getId().equals(user.getId())) {
            throw new ResourceNotFoundException("Unauthorized access");
        }

        try {
            s3Service.deleteFile(file.getS3Key());

            user.setStorageUsed(user.getStorageUsed() - file.getSize());
            userRepository.save(user);

            fileRepository.delete(file);

        } catch (Exception e) {
            throw new RuntimeException("File deletion failed", e);
        }
    }

    // ================= DOWNLOAD =================
    public ResponseEntity<InputStreamResource> downloadFile(Long id, String email) {
        User user = getUserByEmail(email);

        FileMetadata file = fileRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("File not found"));

        if (!file.getUser().getId().equals(user.getId())) {
            throw new ResourceNotFoundException("Unauthorized access");
        }

        try {
            // Get S3 object with proper response handling
            ResponseInputStream<GetObjectResponse> s3Object = s3Service.downloadFile(file.getS3Key());

            // Create InputStreamResource from the response input stream
            InputStreamResource resource = new InputStreamResource(s3Object);

            HttpHeaders headers = new HttpHeaders();
            headers.add(HttpHeaders.CONTENT_DISPOSITION,
                    "attachment; filename=\"" + file.getFileName() + "\"");
            headers.add(HttpHeaders.CONTENT_LENGTH, String.valueOf(file.getSize()));
            headers.add(HttpHeaders.CACHE_CONTROL, "no-cache, no-store, must-revalidate");
            headers.add(HttpHeaders.PRAGMA, "no-cache");
            headers.add(HttpHeaders.EXPIRES, "0");

            return ResponseEntity.ok()
                    .headers(headers)
                    .contentType(MediaType.parseMediaType(file.getContentType()))
                    .body(resource);

        } catch (Exception e) {
            throw new RuntimeException("File download failed", e);
        }
    }

    // ================= PREVIEW =================
    public ResponseEntity<InputStreamResource> previewFile(Long id, String email) {
        User user = getUserByEmail(email);

        FileMetadata file = fileRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("File not found"));

        if (!file.getUser().getId().equals(user.getId())) {
            throw new ResourceNotFoundException("Unauthorized access");
        }

        try {
            ResponseInputStream<GetObjectResponse> s3Object = s3Service.downloadFile(file.getS3Key());
            InputStreamResource resource = new InputStreamResource(s3Object);

            HttpHeaders headers = new HttpHeaders();
            headers.add(HttpHeaders.CONTENT_DISPOSITION, "inline; filename=\"" + file.getFileName() + "\"");
            headers.add(HttpHeaders.CONTENT_LENGTH, String.valueOf(file.getSize()));
            headers.add(HttpHeaders.CACHE_CONTROL, "public, max-age=3600");

            return ResponseEntity.ok()
                    .headers(headers)
                    .contentType(MediaType.parseMediaType(file.getContentType()))
                    .body(resource);

        } catch (Exception e) {
            throw new RuntimeException("File preview failed", e);
        }
    }

    // ================= STORAGE =================
    public StorageResponse getStorageUsage(String email) {
        User user = getUserByEmail(email);

        long used = user.getStorageUsed();
        long limit = user.getStorageLimit();
        long remaining = limit - used;

        double percentage = (limit == 0)
                ? 0
                : ((double) used / limit) * 100;

        return new StorageResponse(
                used,
                limit,
                remaining,
                Math.round(percentage * 100.0) / 100.0
        );
    }

    // ================= HELPER =================
    private User getUserByEmail(String email) {
        return userRepository.findByEmail(email)
                .orElseThrow(() -> new ResourceNotFoundException("User not found"));
    }
}