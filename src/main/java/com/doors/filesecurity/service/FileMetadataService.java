package com.doors.filesecurity.service;

import com.doors.filesecurity.model.FileInfo;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

import java.util.*;
import java.util.concurrent.ConcurrentHashMap;

@Slf4j
@Service
public class FileMetadataService {

    // In-memory storage for file metadata
    private final Map<String, FileInfo> fileMetadata = new ConcurrentHashMap<>();

    /**
     * Store file metadata
     */
    public void storeMetadata(FileInfo fileInfo) {
        fileMetadata.put(fileInfo.getFilename(), fileInfo);
        log.info("Stored metadata for file: {} owned by: {}", fileInfo.getFilename(), fileInfo.getOwner());
    }

    /**
     * Get file metadata
     */
    public Optional<FileInfo> getMetadata(String filename) {
        return Optional.ofNullable(fileMetadata.get(filename));
    }

    /**
     * Update file metadata
     */
    public void updateMetadata(FileInfo fileInfo) {
        fileMetadata.put(fileInfo.getFilename(), fileInfo);
        log.info("Updated metadata for file: {}", fileInfo.getFilename());
    }

    /**
     * Delete file metadata
     */
    public void deleteMetadata(String filename) {
        fileMetadata.remove(filename);
        log.info("Deleted metadata for file: {}", filename);
    }

    /**
     * Get all file metadata
     */
    public List<FileInfo> getAllMetadata() {
        return new ArrayList<>(fileMetadata.values());
    }

    /**
     * Check if user has access to file
     */
    public boolean hasAccess(String filename, String username, boolean isAdmin) {
        // Admins have access to all files
        if (isAdmin) {
            return true;
        }

        Optional<FileInfo> metadata = getMetadata(filename);
        if (metadata.isEmpty()) {
            return false;
        }

        FileInfo fileInfo = metadata.get();
        
        // Check if user is the owner
        if (username.equals(fileInfo.getOwner())) {
            return true;
        }

        // Check if file is shared with user
        if (fileInfo.getSharedWith() != null && fileInfo.getSharedWith().contains(username)) {
            return true;
        }

        // Check if file has public access
        return fileInfo.isPublicAccess();
    }

    /**
     * Get files accessible by user
     */
    public List<FileInfo> getAccessibleFiles(String username, boolean isAdmin) {
        if (isAdmin) {
            // Admins see all files
            return getAllMetadata();
        }

        // Users see only their own files and files shared with them
        return fileMetadata.values().stream()
                .filter(file -> username.equals(file.getOwner()) 
                        || (file.getSharedWith() != null && file.getSharedWith().contains(username))
                        || file.isPublicAccess())
                .toList();
    }

    /**
     * Share file with user (admin only)
     */
    public void shareFile(String filename, String targetUsername) {
        Optional<FileInfo> metadata = getMetadata(filename);
        if (metadata.isPresent()) {
            FileInfo fileInfo = metadata.get();
            if (fileInfo.getSharedWith() == null) {
                fileInfo.setSharedWith(new HashSet<>());
            }
            fileInfo.getSharedWith().add(targetUsername);
            updateMetadata(fileInfo);
            log.info("File '{}' shared with user '{}'", filename, targetUsername);
        }
    }

    /**
     * Unshare file with user (admin only)
     */
    public void unshareFile(String filename, String targetUsername) {
        Optional<FileInfo> metadata = getMetadata(filename);
        if (metadata.isPresent()) {
            FileInfo fileInfo = metadata.get();
            if (fileInfo.getSharedWith() != null) {
                fileInfo.getSharedWith().remove(targetUsername);
                updateMetadata(fileInfo);
                log.info("File '{}' unshared with user '{}'", filename, targetUsername);
            }
        }
    }

    /**
     * Set public access for file (admin only)
     */
    public void setPublicAccess(String filename, boolean publicAccess) {
        Optional<FileInfo> metadata = getMetadata(filename);
        if (metadata.isPresent()) {
            FileInfo fileInfo = metadata.get();
            fileInfo.setPublicAccess(publicAccess);
            updateMetadata(fileInfo);
            log.info("File '{}' public access set to: {}", filename, publicAccess);
        }
    }
}
