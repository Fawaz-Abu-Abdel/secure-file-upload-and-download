# 🔐 File Ownership and Permission System

## Overview

The application now implements a comprehensive file ownership and permission system where:
- **Users** can only see and access their own files and files shared with them
- **Admins** can see all files and manage sharing permissions
- Files can be shared with specific users or made public

---

## 🎯 Key Features

### 1. File Ownership
- Every uploaded file has an **owner** (the user who uploaded it)
- Owner information is stored in the file metadata
- Owners have full access to their files

### 2. File Sharing (Admin Only)
- Admins can share files with specific users
- Files can be shared with multiple users
- Shared users can download the files but cannot delete them

### 3. Public Access (Admin Only)
- Admins can make files publicly accessible
- Public files are visible to all authenticated users
- Public files are marked with a 🌐 icon in the UI

### 4. Access Control
- Download requests are validated against user permissions
- Unauthorized access attempts are logged and blocked
- Users see only files they have access to in the file list

---

## 📊 Permission Matrix

| Action | Owner | Shared User | Admin | Other Users |
|--------|-------|-------------|-------|-------------|
| View in list | ✅ | ✅ | ✅ | ❌ |
| Download | ✅ | ✅ | ✅ | ❌ |
| Delete | ❌ | ❌ | ✅ | ❌ |
| Share with others | ❌ | ❌ | ✅ | ❌ |
| Set public access | ❌ | ❌ | ✅ | ❌ |

---

## 🏗️ Architecture

### Components

#### 1. **FileInfo Model**
```java
public class FileInfo {
    private String filename;
    private String owner;              // File owner username
    private Set<String> sharedWith;    // Users with access
    private boolean publicAccess;      // Public flag
    // ... other fields
}
```

#### 2. **FileMetadataService**
- In-memory storage for file metadata
- Methods:
  - `storeMetadata()` - Store file ownership info
  - `hasAccess()` - Check if user can access file
  - `getAccessibleFiles()` - Get files user can see
  - `shareFile()` - Share file with user
  - `unshareFile()` - Remove sharing
  - `setPublicAccess()` - Toggle public access

#### 3. **FileService**
- Integrates with FileMetadataService
- Methods:
  - `storeFile()` - Upload and set owner
  - `listFilesForUser()` - Get user's accessible files
  - `canAccessFile()` - Validate access
  - `shareFileWithUser()` - Admin sharing
  - `setFilePublicAccess()` - Admin public toggle

#### 4. **Controllers**
- **FileController** - Thymeleaf UI endpoints
- **FileRestController** - REST API endpoints
- Both enforce permission checks on downloads

---

## 🔧 API Endpoints

### Share File (Admin Only)
```http
POST /files/share/{filename}?targetUsername=user1
POST /api/v1/files/share/{filename}?targetUsername=user1
```

**Response:**
```json
{
  "success": true,
  "message": "File shared successfully",
  "filename": "document.pdf",
  "sharedWith": "user1"
}
```

### Unshare File (Admin Only)
```http
POST /files/unshare/{filename}?targetUsername=user1
POST /api/v1/files/unshare/{filename}?targetUsername=user1
```

### Set Public Access (Admin Only)
```http
POST /files/public/{filename}?publicAccess=true
POST /api/v1/files/public/{filename}?publicAccess=true
```

### List Files
```http
GET /files/list
GET /api/v1/files/list
```

Returns only files the authenticated user can access.

---

## 💻 Usage Examples

### Admin Sharing a File

**Web UI:**
1. Login as admin
2. Click "Share" button next to a file
3. Enter username to share with
4. File is now visible to that user

**REST API:**
```bash
# Share file with user1
curl -X POST "http://localhost:8080/api/v1/files/share/document.pdf?targetUsername=user1" \
  -u admin:admin123

# Make file public
curl -X POST "http://localhost:8080/api/v1/files/public/document.pdf?publicAccess=true" \
  -u admin:admin123
```

### User Accessing Files

**As user1:**
```bash
# List accessible files (only owned + shared + public)
curl -X GET http://localhost:8080/api/v1/files/list \
  -u user1:user123

# Download owned file
curl -X GET http://localhost:8080/api/v1/files/download/myfile.txt \
  -u user1:user123 -O

# Download shared file
curl -X GET http://localhost:8080/api/v1/files/download/shared-doc.pdf \
  -u user1:user123 -O
```

**Attempting unauthorized access:**
```bash
# This will return 403 Forbidden
curl -X GET http://localhost:8080/api/v1/files/download/other-user-file.txt \
  -u user1:user123
```

---

## 🎨 UI Features

### File List Display

The file table now shows:
- **Filename** - with 🌐 icon for public files
- **Owner** - username of file owner
- **Size** - file size in KB
- **Shared With** - comma-separated list of shared users
- **Actions** - Download, Delete (admin), Share (admin)

### Admin Controls

Admins see additional buttons:
- **Delete** - Remove file completely
- **Share** - Share with specific users

### User View

Regular users see:
- Their own uploaded files
- Files shared with them by admins
- Public files
- Download button only (no delete/share)

---

## 🔍 Access Validation Flow

```
User requests file download
        ↓
Is user an admin?
    ├─ Yes → Allow access
    └─ No → Check ownership
            ↓
        Is user the owner?
            ├─ Yes → Allow access
            └─ No → Check sharing
                    ↓
                Is file shared with user?
                    ├─ Yes → Allow access
                    └─ No → Check public
                            ↓
                        Is file public?
                            ├─ Yes → Allow access
                            └─ No → Deny (403 Forbidden)
```

---

## 📝 Logging

All access control events are logged:

```
INFO  - File 'document.pdf' uploaded by user 'user1'
INFO  - File 'document.pdf' shared with user 'admin'
INFO  - File 'document.pdf' downloaded by user 'admin'
WARN  - User 'user1' attempted to access unauthorized file 'secret.txt'
INFO  - File 'document.pdf' deleted by admin 'admin'
```

---

## 🔐 Security Considerations

### Current Implementation
- ✅ In-memory metadata storage (fast, simple)
- ✅ Permission checks on every download
- ✅ Audit logging of access attempts
- ✅ Role-based admin controls
- ✅ Owner-based access control

### Production Recommendations
1. **Persist metadata** - Use database instead of in-memory storage
2. **Add file encryption** - Encrypt files at rest
3. **Implement audit trail** - Store all access logs in database
4. **Add expiration dates** - Time-limited sharing
5. **Add download limits** - Restrict number of downloads
6. **Implement file versioning** - Track file changes
7. **Add email notifications** - Notify users when files are shared

---

## 🚀 Future Enhancements

### Planned Features
- [ ] **Group-based sharing** - Share with user groups
- [ ] **Permission levels** - Read-only vs. read-write
- [ ] **Share links** - Generate temporary download links
- [ ] **File comments** - Add notes to files
- [ ] **File tags** - Categorize files
- [ ] **Advanced search** - Search by owner, tags, etc.
- [ ] **Bulk operations** - Share/delete multiple files
- [ ] **Activity dashboard** - View file access history

---

## 📚 Testing Scenarios

### Test Case 1: User Isolation
1. Login as `user1`, upload `file1.txt`
2. Login as `admin`, upload `file2.txt`
3. Login as `user1` again
4. **Expected:** Only see `file1.txt` in list

### Test Case 2: File Sharing
1. Login as `admin`, upload `shared.pdf`
2. Share `shared.pdf` with `user1`
3. Login as `user1`
4. **Expected:** See and download `shared.pdf`

### Test Case 3: Public Access
1. Login as `admin`, upload `public.txt`
2. Set `public.txt` as public
3. Login as `user1`
4. **Expected:** See and download `public.txt`

### Test Case 4: Access Denial
1. Login as `user1`, upload `private.txt`
2. Logout, login as different user
3. Try to access `/files/download/private.txt`
4. **Expected:** 403 Forbidden

---

## 🎓 Summary

The file permission system provides:
- **Complete isolation** between users
- **Flexible sharing** controlled by admins
- **Public file** support for common resources
- **Secure access control** with validation
- **Audit logging** for compliance
- **RESTful API** for integration

All features work seamlessly in both the web UI and REST API!

---

**For more information, see:**
- [README.md](README.md) - General project documentation
- [API_DOCUMENTATION.md](API_DOCUMENTATION.md) - Complete API reference
