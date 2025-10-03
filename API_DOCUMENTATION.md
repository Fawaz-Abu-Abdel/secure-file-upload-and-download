# 📡 REST API Documentation

## Base URL
```
http://localhost:8080/api/v1/files
```

## Authentication
All API endpoints (except `/health`) require **HTTP Basic Authentication**.

**Default Credentials:**
- Admin: `admin` / `admin123`
- User: `user1` / `user123`

## Swagger UI
Interactive API documentation is available at:
```
http://localhost:8080/swagger-ui.html
```

---

## 📋 API Endpoints

### 1. Health Check
Check if the API is running.

**Endpoint:** `GET /api/v1/files/health`

**Authentication:** Not required

**Response:**
```json
{
  "success": true,
  "status": "UP",
  "message": "File Management API is running",
  "timestamp": 1696358400000
}
```

**cURL Example:**
```bash
curl -X GET http://localhost:8080/api/v1/files/health
```

---

### 2. Upload Single File
Upload a single file to the server.

**Endpoint:** `POST /api/v1/files/upload`

**Authentication:** Required (USER or ADMIN)

**Content-Type:** `multipart/form-data`

**Parameters:**
- `file` (required): The file to upload

**Response:**
```json
{
  "success": true,
  "message": "File uploaded successfully",
  "file": {
    "filename": "document.pdf",
    "size": 102400,
    "uploadedBy": "user1",
    "timestamp": "2025-10-03T20:00:00",
    "downloadUrl": "/files/download/document.pdf"
  }
}
```

**cURL Example:**
```bash
curl -X POST http://localhost:8080/api/v1/files/upload \
  -u user1:user123 \
  -F "file=@/path/to/document.pdf"
```

---

### 3. Upload Multiple Files
Upload multiple files in a single request.

**Endpoint:** `POST /api/v1/files/upload/batch`

**Authentication:** Required (USER or ADMIN)

**Content-Type:** `multipart/form-data`

**Parameters:**
- `files` (required): Array of files to upload

**Response:**
```json
{
  "success": true,
  "message": "Files uploaded successfully",
  "count": 3,
  "files": [
    {
      "filename": "file1.txt",
      "size": 1024,
      "uploadedBy": "user1",
      "timestamp": "2025-10-03T20:00:00",
      "downloadUrl": "/files/download/file1.txt"
    },
    {
      "filename": "file2.pdf",
      "size": 2048,
      "uploadedBy": "user1",
      "timestamp": "2025-10-03T20:00:00",
      "downloadUrl": "/files/download/file2.pdf"
    }
  ]
}
```

**cURL Example:**
```bash
curl -X POST http://localhost:8080/api/v1/files/upload/batch \
  -u user1:user123 \
  -F "files=@/path/to/file1.txt" \
  -F "files=@/path/to/file2.pdf" \
  -F "files=@/path/to/file3.jpg"
```

---

### 4. Download File
Download a file by filename.

**Endpoint:** `GET /api/v1/files/download/{filename}`

**Authentication:** Required (USER or ADMIN)

**Path Parameters:**
- `filename`: Name of the file to download

**Response:** Binary file data with appropriate Content-Type header

**cURL Example:**
```bash
curl -X GET http://localhost:8080/api/v1/files/download/document.pdf \
  -u user1:user123 \
  -O
```

---

### 5. Get File Information
Get metadata about a specific file.

**Endpoint:** `GET /api/v1/files/info/{filename}`

**Authentication:** Required (USER or ADMIN)

**Path Parameters:**
- `filename`: Name of the file

**Response:**
```json
{
  "success": true,
  "file": {
    "filename": "document.pdf",
    "size": 102400,
    "uploadedBy": "user1",
    "timestamp": "2025-10-03T20:00:00",
    "downloadUrl": "/files/download/document.pdf"
  }
}
```

**cURL Example:**
```bash
curl -X GET http://localhost:8080/api/v1/files/info/document.pdf \
  -u user1:user123
```

---

### 6. List All Files
Get a list of all uploaded files.

**Endpoint:** `GET /api/v1/files/list`

**Authentication:** Required (USER or ADMIN)

**Response:**
```json
{
  "success": true,
  "count": 5,
  "files": [
    {
      "filename": "file1.txt",
      "size": 1024,
      "timestamp": "2025-10-03T20:00:00",
      "downloadUrl": "/files/download/file1.txt"
    },
    {
      "filename": "file2.pdf",
      "size": 2048,
      "timestamp": "2025-10-03T20:00:00",
      "downloadUrl": "/files/download/file2.pdf"
    }
  ]
}
```

**cURL Example:**
```bash
curl -X GET http://localhost:8080/api/v1/files/list \
  -u user1:user123
```

---

### 7. Delete File
Delete a file by filename (Admin only).

**Endpoint:** `DELETE /api/v1/files/delete/{filename}`

**Authentication:** Required (ADMIN only)

**Path Parameters:**
- `filename`: Name of the file to delete

**Response:**
```json
{
  "success": true,
  "message": "File deleted successfully",
  "filename": "document.pdf"
}
```

**cURL Example:**
```bash
curl -X DELETE http://localhost:8080/api/v1/files/delete/document.pdf \
  -u admin:admin123
```

---

### 8. Check File Exists
Check if a file exists on the server.

**Endpoint:** `GET /api/v1/files/exists/{filename}`

**Authentication:** Required (USER or ADMIN)

**Path Parameters:**
- `filename`: Name of the file to check

**Response:**
```json
{
  "success": true,
  "filename": "document.pdf",
  "exists": true
}
```

**cURL Example:**
```bash
curl -X GET http://localhost:8080/api/v1/files/exists/document.pdf \
  -u user1:user123
```

---

### 9. Get Current User Info
Get information about the currently authenticated user.

**Endpoint:** `GET /api/v1/files/user/info`

**Authentication:** Required (USER or ADMIN)

**Response:**
```json
{
  "success": true,
  "username": "user1",
  "roles": [
    {
      "authority": "ROLE_USER"
    }
  ],
  "isAdmin": false
}
```

**cURL Example:**
```bash
curl -X GET http://localhost:8080/api/v1/files/user/info \
  -u user1:user123
```

---

## 🔒 Authorization Matrix

| Endpoint | USER | ADMIN |
|----------|------|-------|
| Health Check | ✅ | ✅ |
| Upload Single File | ✅ | ✅ |
| Upload Multiple Files | ✅ | ✅ |
| Download File | ✅ | ✅ |
| Get File Info | ✅ | ✅ |
| List All Files | ✅ | ✅ |
| Delete File | ❌ | ✅ |
| Check File Exists | ✅ | ✅ |
| Get User Info | ✅ | ✅ |

---

## 📊 HTTP Status Codes

| Code | Description |
|------|-------------|
| 200 | Success |
| 400 | Bad Request (invalid input) |
| 401 | Unauthorized (authentication required) |
| 403 | Forbidden (insufficient permissions) |
| 404 | Not Found (file doesn't exist) |
| 500 | Internal Server Error |

---

## 🔧 Error Response Format

All error responses follow this format:

```json
{
  "success": false,
  "error": "Error message description",
  "timestamp": 1696358400000
}
```

**Examples:**

**401 Unauthorized:**
```json
{
  "success": false,
  "error": "Full authentication is required to access this resource",
  "timestamp": 1696358400000
}
```

**403 Forbidden:**
```json
{
  "success": false,
  "error": "Access Denied",
  "timestamp": 1696358400000
}
```

**404 Not Found:**
```json
{
  "success": false,
  "error": "File not found: document.pdf",
  "timestamp": 1696358400000
}
```

---

## 🧪 Testing with Postman

### Import Collection
You can test the API using Postman:

1. Create a new collection named "File Security API"
2. Set Authorization to "Basic Auth" at collection level
3. Add requests for each endpoint

### Environment Variables
```json
{
  "base_url": "http://localhost:8080/api/v1/files",
  "admin_username": "admin",
  "admin_password": "admin123",
  "user_username": "user1",
  "user_password": "user123"
}
```

---

## 🐍 Python Example

```python
import requests
from requests.auth import HTTPBasicAuth

# Configuration
BASE_URL = "http://localhost:8080/api/v1/files"
auth = HTTPBasicAuth('user1', 'user123')

# Upload file
with open('document.pdf', 'rb') as f:
    files = {'file': f}
    response = requests.post(f"{BASE_URL}/upload", files=files, auth=auth)
    print(response.json())

# List all files
response = requests.get(f"{BASE_URL}/list", auth=auth)
print(response.json())

# Download file
response = requests.get(f"{BASE_URL}/download/document.pdf", auth=auth)
with open('downloaded.pdf', 'wb') as f:
    f.write(response.content)

# Delete file (admin only)
admin_auth = HTTPBasicAuth('admin', 'admin123')
response = requests.delete(f"{BASE_URL}/delete/document.pdf", auth=admin_auth)
print(response.json())
```

---

## 🟢 JavaScript/Node.js Example

```javascript
const axios = require('axios');
const FormData = require('form-data');
const fs = require('fs');

const BASE_URL = 'http://localhost:8080/api/v1/files';
const auth = {
  username: 'user1',
  password: 'user123'
};

// Upload file
async function uploadFile() {
  const form = new FormData();
  form.append('file', fs.createReadStream('document.pdf'));
  
  const response = await axios.post(`${BASE_URL}/upload`, form, {
    auth: auth,
    headers: form.getHeaders()
  });
  
  console.log(response.data);
}

// List all files
async function listFiles() {
  const response = await axios.get(`${BASE_URL}/list`, { auth });
  console.log(response.data);
}

// Download file
async function downloadFile() {
  const response = await axios.get(`${BASE_URL}/download/document.pdf`, {
    auth: auth,
    responseType: 'stream'
  });
  
  response.data.pipe(fs.createWriteStream('downloaded.pdf'));
}

uploadFile();
listFiles();
downloadFile();
```

---

## 📱 Mobile Integration

The REST API can be easily integrated with mobile applications:

- **Android**: Use Retrofit or OkHttp with Basic Authentication
- **iOS**: Use URLSession or Alamofire with Basic Authentication
- **React Native**: Use axios or fetch API
- **Flutter**: Use http or dio package

---

## 🔐 Security Best Practices

1. **Always use HTTPS in production** - Never send credentials over HTTP
2. **Implement rate limiting** - Prevent abuse of upload endpoints
3. **Validate file types** - Check file extensions and MIME types
4. **Scan for malware** - Integrate virus scanning for uploaded files
5. **Use JWT tokens** - Consider JWT for stateless authentication in production
6. **Enable CORS properly** - Configure CORS for frontend applications
7. **Implement file size limits** - Already configured (10MB per file)

---

## 🚀 Next Steps

1. Access Swagger UI: `http://localhost:8080/swagger-ui.html`
2. Test endpoints with the interactive documentation
3. Integrate with your frontend application
4. Customize authentication mechanism if needed
5. Add additional endpoints as per requirements

---

**Happy API Testing! 🎉**
