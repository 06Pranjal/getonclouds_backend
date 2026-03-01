package com.getonclouds.backend.dto;

import lombok.AllArgsConstructor;
import lombok.Data;

@Data
@AllArgsConstructor
public class StorageResponse {

    private Long used;
    private Long limit;
    private Long remaining;
    private double percentageUsed;
}