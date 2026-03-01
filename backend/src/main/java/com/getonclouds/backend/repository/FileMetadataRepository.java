package com.getonclouds.backend.repository;

import com.getonclouds.backend.entity.FileMetadata;
import com.getonclouds.backend.entity.User;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface FileMetadataRepository extends JpaRepository<FileMetadata, Long> {

    List<FileMetadata> findByUser(User user);

    long countByUser(User user);
}