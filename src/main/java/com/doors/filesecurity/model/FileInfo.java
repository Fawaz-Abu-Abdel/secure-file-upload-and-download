package com.doors.filesecurity.model;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDateTime;
import java.util.HashSet;
import java.util.Set;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class FileInfo {
    private String filename;
    private long size;
    private String uploadedBy;
    private LocalDateTime timestamp;
    private String downloadUrl;
    
    // Ownership and permissions
    private String owner;
    @Builder.Default
    private Set<String> sharedWith = new HashSet<>();
    private boolean publicAccess;
}
