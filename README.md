# 🔐 Spring Boot Secured File Upload & Download

A complete Spring Boot application for secure file upload and download with role-based access control (RBAC). Users are managed in-memory without a database, and files are stored on disk.

## 📋 Features

- ✅ **In-Memory User Authentication** (No Database Required)
- ✅ **Role-Based Access Control** (ADMIN & USER roles)
- ✅ **File Ownership System** (Users own their uploaded files)
- ✅ **File Sharing** (Admins can share files with specific users)
- ✅ **Public File Access** (Admins can make files public)
- ✅ **Permission-Based File Listing** (Users see only accessible files)
- ✅ **Secure File Upload** (Multiple files support)
- ✅ **Secure File Download** (With access validation)
- ✅ **File Deletion** (Admin only)
- ✅ **Modern Thymeleaf UI** (Responsive design with ownership display)
- ✅ **RESTful API** (Complete REST API with Swagger documentation)
- ✅ **Swagger/OpenAPI Integration** (Interactive API documentation)
- ✅ **Comprehensive Logging** (All file operations and access attempts logged)
- ✅ **Exception Handling** (Custom error handling)

## 🛠️ Technologies Used

- **Spring Boot 3.5.6**
- **Spring Security 6**
- **Spring Web**
- **Thymeleaf** (with Spring Security integration)
- **Swagger/OpenAPI 3** (SpringDoc)
- **Lombok**
- **Java 17**
- **Maven**

## 👥 Default Users

| Username | Password   | Role       |
|----------|------------|------------|
| admin    | admin123   | ROLE_ADMIN |
| user1    | user123    | ROLE_USER  |

## 🚀 Getting Started

### Prerequisites

- Java 17 or higher
- Maven 3.6+

### Installation & Running

1. **Clone or navigate to the project directory**
   ```bash
   cd filesecurity
   ```

2. **Build the project**
   ```bash
   mvn clean install
   ```

   ```bash
   mvn spring-boot:run
   ```

4. **Access the application**
   - **Web UI:** `http://localhost:8080`
   - **Swagger API Docs:** `http://localhost:8080/swagger-ui.html`
   - **REST API:** `http://localhost:8080/api/v1/files`
   - Login with one of the default users

## 📁 Project Structure

```
src/main/java/com/doors/filesecurity/
├── config/
│   ├── SecurityConfig.java          # Security configuration with in-memory users
│   └── OpenApiConfig.java           # Swagger/OpenAPI configuration
├── controller/
│   ├── FileController.java          # Thymeleaf UI endpoints
│   └── FileRestController.java      # REST API endpoints
├── service/
│   ├── FileService.java             # File operations service
│   └── FileMetadataService.java     # File ownership and permissions
├── model/
│   └── FileInfo.java                # File information model with ownership
├── exception/
│   ├── FileStorageException.java    # Custom exception for storage errors
│   └── FileNotFoundException.java   # Custom exception for file not found
└── FilesecurityApplication.java     # Main application class

src/main/resources/
├── templates/
│   ├── login.html                   # Login page
│   ├── files.html                   # Main file manager with sharing
│   ├── user-dashboard.html          # User dashboard
│   └── admin-dashboard.html         # Admin dashboard
└── application.properties           # Application configuration
```

## 🔒 Security Configuration

### Role-Based Access Control

- **`/admin/**`** → ROLE_ADMIN only
- **`/user/**`** → ROLE_USER and ROLE_ADMIN
- **`/files/**`** → ROLE_USER and ROLE_ADMIN
- **`/api/v1/files/**`** → ROLE_USER and ROLE_ADMIN
- **`/`, `/login`** → Public access
- **`/swagger-ui/**`** → Public access

### Authentication

- **Form-based login** (Web UI)
- **HTTP Basic Auth** (REST API)
- **BCrypt password encoding**

### File Permission System

**Users can:**
- ✅ Upload files (become owner)
- ✅ View their own files
- ✅ View files shared with them
- ✅ View public files
- ✅ Download accessible files
- ❌ Cannot see other users' private files

**Admins can:**
- ✅ View all files
- ✅ Delete any file
- ✅ Share files with specific users
- ✅ Make files public/private
- ✅ Full access to all operations

See [FILE_PERMISSIONS.md](FILE_PERMISSIONS.md) for detailed documentation.

## 📡 REST API Endpoints

### Upload Files
```http
POST /files/upload
Content-Type: multipart/form-data
Authorization: Basic <credentials>

Form Data:
- files: [file1, file2, ...]

Response:
{
  "message": "Files uploaded successfully",
  "files": [...],
  "count": 2
}
```

### Download File
```http
GET /files/download/{filename}
Authorization: Basic <credentials>

Response: File binary data
```

### Delete File (Admin Only)
```http
DELETE /files/delete/{filename}
Authorization: Basic <credentials>

Response:
{
  "message": "File deleted successfully",
  "filename": "example.txt"
}
```

### List All Files
```http
GET /files/list
Authorization: Basic <credentials>

Response:
[
  {
    "filename": "example.txt",
    "size": 1024,
    "uploadedBy": "user1",
    "timestamp": "2025-10-03T20:00:00",
    "downloadUrl": "/files/download/example.txt"
  }
]
```

## ⚙️ Configuration

Edit `src/main/resources/application.properties`:

```properties
# Server port
server.port=8080

# File upload settings
spring.servlet.multipart.max-file-size=10MB
spring.servlet.multipart.max-request-size=50MB
file.upload-dir=uploads

# Logging
logging.level.com.doors.filesecurity=INFO
```

## 📝 Usage Examples

### Using cURL

**Login and Upload:**
```bash
curl -u user1:user123 -F "files=@file1.txt" -F "files=@file2.pdf" http://localhost:8080/files/upload
```

**Download File:**
```bash
curl -u user1:user123 -O http://localhost:8080/files/download/file1.txt
```

**Delete File (Admin):**
```bash
curl -u admin:admin123 -X DELETE http://localhost:8080/files/delete/file1.txt
```

**List Files:**
```bash
curl -u user1:user123 http://localhost:8080/files/list
```

## 🎨 UI Features

- **Modern gradient design** with purple/blue theme
- **Responsive layout** (mobile-friendly)
- **Drag-and-drop file upload** interface
- **Real-time upload progress**
- **File management table** with download/delete actions
- **Role-based UI elements** (delete button only for admins)
- **Alert notifications** for success/error messages

## 📊 Logging

All file operations are logged with the following information:
- File upload: filename and username
- File download: filename and username
- File deletion: filename and admin username
- Errors: Full stack traces for debugging

## 🔧 Customization

### Adding New Users

Edit `SecurityConfig.java`:
```java
UserDetails newUser = User.builder()
    .username("newuser")
    .password(passwordEncoder().encode("password"))
    .roles("USER")
    .build();
```

### Changing Upload Directory

Edit `application.properties`:
```properties
file.upload-dir=C:/custom/path/uploads
```

### Adjusting File Size Limits

Edit `application.properties`:
```properties
spring.servlet.multipart.max-file-size=50MB
spring.servlet.multipart.max-request-size=100MB
```

## 🐛 Troubleshooting

**Issue: Files not uploading**
- Check file size limits in `application.properties`
- Verify upload directory permissions
- Check logs for detailed error messages

**Issue: Login fails**
- Verify username and password
- Check that Spring Security is properly configured
- Review security logs

**Issue: 403 Forbidden**
- Verify user has correct role for the endpoint
- Check CSRF token for form submissions

## 📄 License

This project is open source and available for educational purposes.

## 👨‍💻 Author

Created as a demonstration of Spring Boot Security with file management capabilities.

---

**Happy Coding! 🚀**
