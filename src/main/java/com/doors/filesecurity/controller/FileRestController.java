package com.doors.filesecurity.controller;

import com.doors.filesecurity.exception.FileNotFoundException;
import com.doors.filesecurity.model.FileInfo;
import com.doors.filesecurity.service.FileService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.responses.ApiResponses;
import io.swagger.v3.oas.annotations.security.SecurityRequirement;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.core.io.Resource;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

import jakarta.servlet.http.HttpServletRequest;
import java.io.IOException;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

@Slf4j
@RestController
@RequestMapping("/api/v1/files")
@RequiredArgsConstructor
@Tag(name = "File Management API", description = "RESTful API for secure file upload, download, and management")
@SecurityRequirement(name = "basicAuth")
public class FileRestController {

    private final FileService fileService;

    @Operation(summary = "Upload single file", description = "Upload a single file to the server")
    @ApiResponses(value = {
            @ApiResponse(responseCode = "200", description = "File uploaded successfully"),
            @ApiResponse(responseCode = "400", description = "Invalid file or request"),
            @ApiResponse(responseCode = "401", description = "Unauthorized"),
            @ApiResponse(responseCode = "500", description = "Internal server error")
    })
    @PostMapping(value = "/upload", consumes = MediaType.MULTIPART_FORM_DATA_VALUE)
    public ResponseEntity<?> uploadSingleFile(
            @Parameter(description = "File to upload") @RequestParam("file") MultipartFile file,
            Authentication authentication) {

        try {
            if (file.isEmpty()) {
                return ResponseEntity.badRequest()
                        .body(createErrorResponse("File is empty"));
            }

            String username = authentication.getName();
            FileInfo fileInfo = fileService.storeFile(file, username);

            Map<String, Object> response = new HashMap<>();
            response.put("success", true);
            response.put("message", "File uploaded successfully");
            response.put("file", fileInfo);

            return ResponseEntity.ok(response);

        } catch (Exception ex) {
            log.error("File upload failed", ex);
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
                    .body(createErrorResponse("Could not upload file: " + ex.getMessage()));
        }
    }

    @Operation(summary = "Upload multiple files", description = "Upload multiple files to the server")
    @ApiResponses(value = {
            @ApiResponse(responseCode = "200", description = "Files uploaded successfully"),
            @ApiResponse(responseCode = "400", description = "Invalid files or request"),
            @ApiResponse(responseCode = "401", description = "Unauthorized"),
            @ApiResponse(responseCode = "500", description = "Internal server error")
    })
    @PostMapping(value = "/upload/batch", consumes = MediaType.MULTIPART_FORM_DATA_VALUE)
    public ResponseEntity<?> uploadMultipleFiles(
            @Parameter(description = "Files to upload") @RequestParam("files") MultipartFile[] files,
            Authentication authentication) {

        try {
            if (files == null || files.length == 0) {
                return ResponseEntity.badRequest()
                        .body(createErrorResponse("Please select at least one file to upload"));
            }

            String username = authentication.getName();
            List<FileInfo> uploadedFiles = fileService.storeFiles(files, username);

            Map<String, Object> response = new HashMap<>();
            response.put("success", true);
            response.put("message", "Files uploaded successfully");
            response.put("files", uploadedFiles);
            response.put("count", uploadedFiles.size());

            return ResponseEntity.ok(response);

        } catch (Exception ex) {
            log.error("Batch file upload failed", ex);
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
                    .body(createErrorResponse("Could not upload files: " + ex.getMessage()));
        }
    }

    @Operation(summary = "Download file", description = "Download a file by filename")
    @ApiResponses(value = {
            @ApiResponse(responseCode = "200", description = "File downloaded successfully"),
            @ApiResponse(responseCode = "404", description = "File not found"),
            @ApiResponse(responseCode = "401", description = "Unauthorized")
    })
    @GetMapping("/download/{filename:.+}")
    public ResponseEntity<Resource> downloadFile(
            @Parameter(description = "Name of the file to download") @PathVariable String filename,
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

    @Operation(summary = "Get file information", description = "Get metadata of a specific file")
    @ApiResponses(value = {
            @ApiResponse(responseCode = "200", description = "File information retrieved successfully"),
            @ApiResponse(responseCode = "404", description = "File not found"),
            @ApiResponse(responseCode = "401", description = "Unauthorized")
    })
    @GetMapping("/info/{filename:.+}")
    public ResponseEntity<?> getFileInfo(
            @Parameter(description = "Name of the file") @PathVariable String filename,
            Authentication authentication) {

        try {
            List<FileInfo> allFiles = fileService.listAllFiles();
            FileInfo fileInfo = allFiles.stream()
                    .filter(f -> f.getFilename().equals(filename))
                    .findFirst()
                    .orElseThrow(() -> new FileNotFoundException("File not found: " + filename));

            Map<String, Object> response = new HashMap<>();
            response.put("success", true);
            response.put("file", fileInfo);

            return ResponseEntity.ok(response);

        } catch (FileNotFoundException ex) {
            return ResponseEntity.status(HttpStatus.NOT_FOUND)
                    .body(createErrorResponse(ex.getMessage()));
        }
    }

    @Operation(summary = "List all files", description = "Get a list of all uploaded files")
    @ApiResponses(value = {
            @ApiResponse(responseCode = "200", description = "Files retrieved successfully"),
            @ApiResponse(responseCode = "401", description = "Unauthorized")
    })
    @GetMapping("/list")
    public ResponseEntity<?> listAllFiles(Authentication authentication) {
        try {
            String username = authentication.getName();
            boolean isAdmin = authentication.getAuthorities().stream()
                    .anyMatch(a -> a.getAuthority().equals("ROLE_ADMIN"));
            
            // Users see only their files and shared files, admins see all
            List<FileInfo> files = fileService.listFilesForUser(username, isAdmin);

            Map<String, Object> response = new HashMap<>();
            response.put("success", true);
            response.put("files", files);
            response.put("count", files.size());

            return ResponseEntity.ok(response);

        } catch (Exception ex) {
            log.error("Failed to list files", ex);
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
                    .body(createErrorResponse("Could not list files: " + ex.getMessage()));
        }
    }

    @Operation(summary = "Delete file", description = "Delete a file by filename (Admin only)")
    @ApiResponses(value = {
            @ApiResponse(responseCode = "200", description = "File deleted successfully"),
            @ApiResponse(responseCode = "403", description = "Forbidden - Admin access required"),
            @ApiResponse(responseCode = "404", description = "File not found"),
            @ApiResponse(responseCode = "401", description = "Unauthorized")
    })
    @DeleteMapping("/delete/{filename:.+}")
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<?> deleteFile(
            @Parameter(description = "Name of the file to delete") @PathVariable String filename,
            Authentication authentication) {

        try {
            String username = authentication.getName();
            fileService.deleteFile(filename, username);

            Map<String, Object> response = new HashMap<>();
            response.put("success", true);
            response.put("message", "File deleted successfully");
            response.put("filename", filename);

            return ResponseEntity.ok(response);

        } catch (Exception ex) {
            log.error("File deletion failed", ex);
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
                    .body(createErrorResponse("Could not delete file: " + ex.getMessage()));
        }
    }

    @Operation(summary = "Check if file exists", description = "Check if a file exists on the server")
    @ApiResponses(value = {
            @ApiResponse(responseCode = "200", description = "Check completed"),
            @ApiResponse(responseCode = "401", description = "Unauthorized")
    })
    @GetMapping("/exists/{filename:.+}")
    public ResponseEntity<?> checkFileExists(
            @Parameter(description = "Name of the file to check") @PathVariable String filename) {

        try {
            List<FileInfo> allFiles = fileService.listAllFiles();
            boolean exists = allFiles.stream()
                    .anyMatch(f -> f.getFilename().equals(filename));

            Map<String, Object> response = new HashMap<>();
            response.put("success", true);
            response.put("filename", filename);
            response.put("exists", exists);

            return ResponseEntity.ok(response);

        } catch (Exception ex) {
            log.error("File existence check failed", ex);
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
                    .body(createErrorResponse("Could not check file existence: " + ex.getMessage()));
        }
    }

    @Operation(summary = "Get current user info", description = "Get information about the currently authenticated user")
    @ApiResponses(value = {
            @ApiResponse(responseCode = "200", description = "User info retrieved successfully"),
            @ApiResponse(responseCode = "401", description = "Unauthorized")
    })
    @GetMapping("/user/info")
    public ResponseEntity<?> getCurrentUserInfo(Authentication authentication) {
        Map<String, Object> response = new HashMap<>();
        response.put("success", true);
        response.put("username", authentication.getName());
        response.put("roles", authentication.getAuthorities());
        response.put("isAdmin", authentication.getAuthorities().stream()
                .anyMatch(a -> a.getAuthority().equals("ROLE_ADMIN")));

        return ResponseEntity.ok(response);
    }

    @Operation(summary = "Share file with user", description = "Share a file with another user (Admin only)")
    @ApiResponses(value = {
            @ApiResponse(responseCode = "200", description = "File shared successfully"),
            @ApiResponse(responseCode = "403", description = "Forbidden - Admin access required"),
            @ApiResponse(responseCode = "401", description = "Unauthorized")
    })
    @PostMapping("/share/{filename:.+}")
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<?> shareFile(
            @Parameter(description = "Name of the file to share") @PathVariable String filename,
            @Parameter(description = "Username to share with") @RequestParam String targetUsername) {
        
        try {
            fileService.shareFileWithUser(filename, targetUsername);
            
            Map<String, Object> response = new HashMap<>();
            response.put("success", true);
            response.put("message", "File shared successfully");
            response.put("filename", filename);
            response.put("sharedWith", targetUsername);
            
            return ResponseEntity.ok(response);

        } catch (Exception ex) {
            log.error("File sharing failed", ex);
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
                    .body(createErrorResponse("Could not share file: " + ex.getMessage()));
        }
    }

    @Operation(summary = "Unshare file with user", description = "Remove file sharing with a user (Admin only)")
    @ApiResponses(value = {
            @ApiResponse(responseCode = "200", description = "File unshared successfully"),
            @ApiResponse(responseCode = "403", description = "Forbidden - Admin access required"),
            @ApiResponse(responseCode = "401", description = "Unauthorized")
    })
    @PostMapping("/unshare/{filename:.+}")
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<?> unshareFile(
            @Parameter(description = "Name of the file to unshare") @PathVariable String filename,
            @Parameter(description = "Username to unshare with") @RequestParam String targetUsername) {
        
        try {
            fileService.unshareFileWithUser(filename, targetUsername);
            
            Map<String, Object> response = new HashMap<>();
            response.put("success", true);
            response.put("message", "File unshared successfully");
            response.put("filename", filename);
            response.put("unsharedWith", targetUsername);
            
            return ResponseEntity.ok(response);

        } catch (Exception ex) {
            log.error("File unsharing failed", ex);
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
                    .body(createErrorResponse("Could not unshare file: " + ex.getMessage()));
        }
    }

    @Operation(summary = "Set file public access", description = "Make a file public or private (Admin only)")
    @ApiResponses(value = {
            @ApiResponse(responseCode = "200", description = "Public access updated successfully"),
            @ApiResponse(responseCode = "403", description = "Forbidden - Admin access required"),
            @ApiResponse(responseCode = "401", description = "Unauthorized")
    })
    @PostMapping("/public/{filename:.+}")
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<?> setPublicAccess(
            @Parameter(description = "Name of the file") @PathVariable String filename,
            @Parameter(description = "Public access flag") @RequestParam boolean publicAccess) {
        
        try {
            fileService.setFilePublicAccess(filename, publicAccess);
            
            Map<String, Object> response = new HashMap<>();
            response.put("success", true);
            response.put("message", "File public access updated");
            response.put("filename", filename);
            response.put("publicAccess", publicAccess);
            
            return ResponseEntity.ok(response);

        } catch (Exception ex) {
            log.error("Setting public access failed", ex);
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
                    .body(createErrorResponse("Could not set public access: " + ex.getMessage()));
        }
    }

    @Operation(summary = "Health check", description = "Check if the API is running")
    @ApiResponses(value = {
            @ApiResponse(responseCode = "200", description = "API is healthy")
    })
    @GetMapping("/health")
    public ResponseEntity<?> healthCheck() {
        Map<String, Object> response = new HashMap<>();
        response.put("success", true);
        response.put("status", "UP");
        response.put("message", "File Management API is running");
        response.put("timestamp", System.currentTimeMillis());

        return ResponseEntity.ok(response);
    }

    // Helper method to create error responses
    private Map<String, Object> createErrorResponse(String message) {
        Map<String, Object> error = new HashMap<>();
        error.put("success", false);
        error.put("error", message);
        error.put("timestamp", System.currentTimeMillis());
        return error;
    }

    // Global exception handlers for REST API
    @ExceptionHandler(FileNotFoundException.class)
    public ResponseEntity<?> handleFileNotFoundException(FileNotFoundException ex) {
        return ResponseEntity.status(HttpStatus.NOT_FOUND)
                .body(createErrorResponse(ex.getMessage()));
    }

    @ExceptionHandler(Exception.class)
    public ResponseEntity<?> handleException(Exception ex) {
        log.error("Error occurred in REST API", ex);
        return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
                .body(createErrorResponse("An error occurred: " + ex.getMessage()));
    }
}
