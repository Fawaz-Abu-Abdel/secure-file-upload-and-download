package com.doors.filesecurity.service;

import com.doors.filesecurity.exception.FileNotFoundException;
import com.doors.filesecurity.exception.FileStorageException;
import com.doors.filesecurity.model.FileInfo;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.core.io.Resource;
import org.springframework.core.io.UrlResource;
import org.springframework.stereotype.Service;
import org.springframework.util.StringUtils;
import org.springframework.web.multipart.MultipartFile;

import jakarta.annotation.PostConstruct;
import java.io.IOException;
import java.net.MalformedURLException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.nio.file.StandardCopyOption;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Optional;
import java.util.stream.Collectors;

@Slf4j
@Service
@RequiredArgsConstructor
public class FileService {

    private final FileMetadataService metadataService;

    @Value("${file.upload-dir:uploads}")
    private String uploadDir;

    private Path fileStorageLocation;

    @PostConstruct
    public void init() {
        this.fileStorageLocation = Paths.get(uploadDir).toAbsolutePath().normalize();
        try {
            Files.createDirectories(this.fileStorageLocation);
            log.info("File storage directory created at: {}", this.fileStorageLocation);
        } catch (Exception ex) {
            throw new FileStorageException("Could not create the directory where the uploaded files will be stored.", ex);
        }
    }

    public List<FileInfo> storeFiles(MultipartFile[] files, String username) {
        List<FileInfo> fileInfoList = new ArrayList<>();
        
        for (MultipartFile file : files) {
            FileInfo fileInfo = storeFile(file, username);
            fileInfoList.add(fileInfo);
        }
        
        return fileInfoList;
    }

    public FileInfo storeFile(MultipartFile file, String username) {
        String fileName = StringUtils.cleanPath(file.getOriginalFilename());

        try {
            if (fileName.contains("..")) {
                throw new FileStorageException("Invalid path sequence in filename: " + fileName);
            }

            Path targetLocation = this.fileStorageLocation.resolve(fileName);
            Files.copy(file.getInputStream(), targetLocation, StandardCopyOption.REPLACE_EXISTING);

            log.info("File '{}' uploaded by user '{}'", fileName, username);

            FileInfo fileInfo = FileInfo.builder()
                    .filename(fileName)
                    .size(file.getSize())
                    .uploadedBy(username)
                    .owner(username)
                    .timestamp(LocalDateTime.now())
                    .downloadUrl("/files/download/" + fileName)
                    .sharedWith(new HashSet<>())
                    .publicAccess(false)
                    .build();

            // Store metadata
            metadataService.storeMetadata(fileInfo);

            return fileInfo;

        } catch (IOException ex) {
            throw new FileStorageException("Could not store file " + fileName, ex);
        }
    }

    public Resource loadFileAsResource(String fileName, String username) {
        try {
            Path filePath = this.fileStorageLocation.resolve(fileName).normalize();
            Resource resource = new UrlResource(filePath.toUri());
            
            if (resource.exists()) {
                log.info("File '{}' downloaded by user '{}'", fileName, username);
                return resource;
            } else {
                throw new FileNotFoundException("File not found: " + fileName);
            }
        } catch (MalformedURLException ex) {
            throw new FileNotFoundException("File not found: " + fileName, ex);
        }
    }

    public void deleteFile(String fileName, String username) {
        try {
            Path filePath = this.fileStorageLocation.resolve(fileName).normalize();
            Files.deleteIfExists(filePath);
            
            // Delete metadata
            metadataService.deleteMetadata(fileName);
            
            log.info("File '{}' deleted by admin '{}'", fileName, username);
        } catch (IOException ex) {
            throw new FileStorageException("Could not delete file " + fileName, ex);
        }
    }

    public List<FileInfo> listAllFiles() {
        // Return all files with metadata (admin view)
        return metadataService.getAllMetadata();
    }

    public List<FileInfo> listFilesForUser(String username, boolean isAdmin) {
        // Return files accessible by the user
        return metadataService.getAccessibleFiles(username, isAdmin);
    }

    public boolean canAccessFile(String filename, String username, boolean isAdmin) {
        return metadataService.hasAccess(filename, username, isAdmin);
    }

    public void shareFileWithUser(String filename, String targetUsername) {
        metadataService.shareFile(filename, targetUsername);
    }

    public void unshareFileWithUser(String filename, String targetUsername) {
        metadataService.unshareFile(filename, targetUsername);
    }

    public void setFilePublicAccess(String filename, boolean publicAccess) {
        metadataService.setPublicAccess(filename, publicAccess);
    }

    public Optional<FileInfo> getFileMetadata(String filename) {
        return metadataService.getMetadata(filename);
    }
}
