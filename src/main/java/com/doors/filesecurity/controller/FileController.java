package com.doors.filesecurity.controller;

import com.doors.filesecurity.exception.FileNotFoundException;
import com.doors.filesecurity.model.FileInfo;
import com.doors.filesecurity.service.FileService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.core.io.Resource;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.Authentication;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

import jakarta.servlet.http.HttpServletRequest;
import java.io.IOException;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

@Slf4j
@Controller
@RequiredArgsConstructor
public class FileController {

    private final FileService fileService;

    @GetMapping("/")
    public String home() {
        return "redirect:/files";
    }

    @GetMapping("/login")
    public String login() {
        return "login";
    }

    @GetMapping("/files")
    public String filesPage(Model model, Authentication authentication) {
        String username = authentication.getName();
        boolean isAdmin = authentication.getAuthorities().stream()
                .anyMatch(a -> a.getAuthority().equals("ROLE_ADMIN"));
        
        // Users see only their files and shared files, admins see all
        List<FileInfo> files = fileService.listFilesForUser(username, isAdmin);
        
        model.addAttribute("files", files);
        model.addAttribute("username", username);
        model.addAttribute("isAdmin", isAdmin);
        return "files";
    }

    @PostMapping("/files/upload")
    @ResponseBody
    public ResponseEntity<?> uploadFiles(
            @RequestParam("files") MultipartFile[] files,
            Authentication authentication) {
        
        try {
            if (files == null || files.length == 0) {
                return ResponseEntity.badRequest()
                        .body(Map.of("error", "Please select at least one file to upload"));
            }

            String username = authentication.getName();
            List<FileInfo> uploadedFiles = fileService.storeFiles(files, username);

            Map<String, Object> response = new HashMap<>();
            response.put("message", "Files uploaded successfully");
            response.put("files", uploadedFiles);
            response.put("count", uploadedFiles.size());

            return ResponseEntity.ok(response);

        } catch (Exception ex) {
            log.error("File upload failed", ex);
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
                    .body(Map.of("error", "Could not upload files: " + ex.getMessage()));
        }
    }

    @GetMapping("/files/download/{filename:.+}")
    public ResponseEntity<Resource> downloadFile(
            @PathVariable String filename,
            Authentication authentication,
            HttpServletRequest request) {
        
        try {
            String username = authentication.getName();
            boolean isAdmin = authentication.getAuthorities().stream()
                    .anyMatch(a -> a.getAuthority().equals("ROLE_ADMIN"));
            
            // Check if user has access to this file
            if (!fileService.canAccessFile(filename, username, isAdmin)) {
                log.warn("User '{}' attempted to access unauthorized file '{}'", username, filename);
                return ResponseEntity.status(HttpStatus.FORBIDDEN).build();
            }
            
            Resource resource = fileService.loadFileAsResource(filename, username);

            String contentType = null;
            try {
                contentType = request.getServletContext().getMimeType(resource.getFile().getAbsolutePath());
            } catch (IOException ex) {
                log.info("Could not determine file type.");
            }

            if (contentType == null) {
                contentType = "application/octet-stream";
            }

            return ResponseEntity.ok()
                    .contentType(MediaType.parseMediaType(contentType))
                    .header(HttpHeaders.CONTENT_DISPOSITION, 
                            "attachment; filename=\"" + resource.getFilename() + "\"")
                    .body(resource);

        } catch (FileNotFoundException ex) {
            return ResponseEntity.notFound().build();
        }
    }

    @DeleteMapping("/files/delete/{filename:.+}")
    @PreAuthorize("hasRole('ADMIN')")
    @ResponseBody
    public ResponseEntity<?> deleteFile(
            @PathVariable String filename,
            Authentication authentication) {
        
        try {
            String username = authentication.getName();
            fileService.deleteFile(filename, username);
            
            return ResponseEntity.ok(Map.of(
                    "message", "File deleted successfully",
                    "filename", filename
            ));

        } catch (Exception ex) {
            log.error("File deletion failed", ex);
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
                    .body(Map.of("error", "Could not delete file: " + ex.getMessage()));
        }
    }

    @GetMapping("/files/list")
    @ResponseBody
    public ResponseEntity<List<FileInfo>> listFiles(Authentication authentication) {
        String username = authentication.getName();
        boolean isAdmin = authentication.getAuthorities().stream()
                .anyMatch(a -> a.getAuthority().equals("ROLE_ADMIN"));
        
        List<FileInfo> files = fileService.listFilesForUser(username, isAdmin);
        return ResponseEntity.ok(files);
    }

    @PostMapping("/files/share/{filename:.+}")
    @PreAuthorize("hasRole('ADMIN')")
    @ResponseBody
    public ResponseEntity<?> shareFile(
            @PathVariable String filename,
            @RequestParam String targetUsername,
            Authentication authentication) {
        
        try {
            fileService.shareFileWithUser(filename, targetUsername);
            
            return ResponseEntity.ok(Map.of(
                    "message", "File shared successfully",
                    "filename", filename,
                    "sharedWith", targetUsername
            ));

        } catch (Exception ex) {
            log.error("File sharing failed", ex);
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
                    .body(Map.of("error", "Could not share file: " + ex.getMessage()));
        }
    }

    @PostMapping("/files/unshare/{filename:.+}")
    @PreAuthorize("hasRole('ADMIN')")
    @ResponseBody
    public ResponseEntity<?> unshareFile(
            @PathVariable String filename,
            @RequestParam String targetUsername,
            Authentication authentication) {
        
        try {
            fileService.unshareFileWithUser(filename, targetUsername);
            
            return ResponseEntity.ok(Map.of(
                    "message", "File unshared successfully",
                    "filename", filename,
                    "unsharedWith", targetUsername
            ));

        } catch (Exception ex) {
            log.error("File unsharing failed", ex);
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
                    .body(Map.of("error", "Could not unshare file: " + ex.getMessage()));
        }
    }

    @PostMapping("/files/public/{filename:.+}")
    @PreAuthorize("hasRole('ADMIN')")
    @ResponseBody
    public ResponseEntity<?> setPublicAccess(
            @PathVariable String filename,
            @RequestParam boolean publicAccess,
            Authentication authentication) {
        
        try {
            fileService.setFilePublicAccess(filename, publicAccess);
            
            return ResponseEntity.ok(Map.of(
                    "message", "File public access updated",
                    "filename", filename,
                    "publicAccess", publicAccess
            ));

        } catch (Exception ex) {
            log.error("Setting public access failed", ex);
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
                    .body(Map.of("error", "Could not set public access: " + ex.getMessage()));
        }
    }

    @GetMapping("/user/dashboard")
    public String userDashboard(Model model, Authentication authentication) {
        model.addAttribute("username", authentication.getName());
        return "user-dashboard";
    }

    @GetMapping("/admin/dashboard")
    @PreAuthorize("hasRole('ADMIN')")
    public String adminDashboard(Model model, Authentication authentication) {
        model.addAttribute("username", authentication.getName());
        List<FileInfo> files = fileService.listAllFiles();
        model.addAttribute("files", files);
        return "admin-dashboard";
    }

    @ExceptionHandler(FileNotFoundException.class)
    public ResponseEntity<?> handleFileNotFoundException(FileNotFoundException ex) {
        return ResponseEntity.status(HttpStatus.NOT_FOUND)
                .body(Map.of("error", ex.getMessage()));
    }

    @ExceptionHandler(Exception.class)
    public ResponseEntity<?> handleException(Exception ex) {
        log.error("Error occurred", ex);
        return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
                .body(Map.of("error", "An error occurred: " + ex.getMessage()));
    }
}
