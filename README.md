# Cloud-Vault

**Cloud-Vault** is a Spring Boot backend application that provides basic web-based file and folder management like Google Drive. This project was developed as a clean, educational codebase to demonstrate core **Object-Oriented Programming (OOP)** concepts, RESTful API design, and asynchronous request handling in Java.

Instead of relying on a database, **Cloud-Vault** uses the local filesystem directly as its storage layer. It scans file extensions to dynamically instantiate concrete file models (such as `DocumentFile`, `ImageFile`, `VideoFile`, etc.) using the Factory Design Pattern, and implements asynchronous file processing with real-time task progress tracking.

---

## 📋 Table of Contents

- [Overview](#-overview)
- [Core Capabilities](#-core-capabilities)
- [Features](#-features)
- [Tech Stack](#-tech-stack)
- [Instructions to Run](#-instructions-to-run)
- [Testing Suite](#-testing-suite)
- [API Endpoints](#-api-endpoints)
- [Project Structure](#-project-structure)
- [OOP Concepts Demonstrated](#-oop-concepts-demonstrated)
- [License](#-license)

---

## 🎯 Overview

This file management system allows users to:
- Create and manage folders (nested structure supported)
- Upload, download, and delete files
- Process files asynchronously with progress tracking
- Organize files by type automatically

**Key Highlights:**
- **Pre-seeded Storage:** The application comes with a pre-seeded `storage/` directory containing default files and directories (e.g., `Default_Folder/Default_File.pdf` and `Test/` directory) to demonstrate application features immediately without manual uploads.
- No database required — uses pure file system storage
- RESTful API design with both sync and async endpoints
- Thread-safe operations with concurrent processing

---

## 🔑 Core Capabilities

The application exposes seven fundamental operations:

| # | Operation | Description |
|---|-----------|-------------|
| 1 | Upload a file | Uploads a file to a specific folder |
| 2 | Download a file | Downloads a file by its path |
| 3 | Delete a file | Deletes a file by its path |
| 4 | Create a folder | Creates a new folder (supports nesting) |
| 5 | List folder contents | Retrieves all files and subfolders in a specific folder |
| 6 | List root contents | Retrieves all files and folders at the root level |
| 7 | Delete a folder | Deletes a folder and all its contents recursively |

---

## ✨ Features

| Feature | Description |
|---------|-------------|
| 📁 Folder Management | Create, list, and delete folders with nested support |
| 📤 File Upload | Upload single or multiple files with original names |
| 📥 File Download | Download files with proper MIME types |
| ⚡ Async Processing | Non-blocking uploads with real-time progress tracking |
| 🏷️ Auto File Typing | Automatic categorization (Document, Image, Video, Audio, Archive) |
| 🗑️ Delete Operations | Remove files and folders with cascade delete |

---

## 🖥️ Frontend

The application includes a web interface for managing files and folders.

![File Management System Frontend](images/frontend-screenshot.png)

**Frontend Features:**
- File Browser with folder navigation
- Upload Files (sync and async modes)
- Task Monitor for tracking async uploads
- Create/Delete folders and files

---

## 🛠️ Tech Stack

- **Java 21**
- **Spring Boot 4.0.0**
- **Spring Web** — REST API
- **Spring Security** — Security configuration
- **Lombok** — Boilerplate reduction
- **Maven** — Build tool
- **JUnit 5 + Spring Boot Test** — Testing framework

---

## 🚀 Instructions to Run

### Prerequisites

- **Java 21** or higher
- **Maven 3.6+** (or use the included Maven wrapper `./mvnw`)

### Clone & Navigate

```bash
git clone <repository-url>
cd Cloud-Vault
```

### Build the Project

```bash
# Compile all source files
./mvnw clean compile
```

### Run the Application

```bash
# Start Spring Boot (default port 8080)
./mvnw spring-boot:run
```

The application starts at: **http://localhost:8080**

### Verify Installation

Open a new terminal and run:

```bash
curl http://localhost:8080/api/folders/root
```

Expected response:
```json
{"folders":[],"files":[]}
```

### Stop the Application

Press `Ctrl + C` in the terminal where the server is running.

---

## 🧪 Testing Suite

All 63 unit and integration tests are consolidated into a single entry point to keep execution fast, clean, and unified.

### Run All Tests

```bash
# Bash / Linux / macOS
./mvnw clean test

# Windows (Command Prompt or PowerShell)
.\mvnw.cmd clean test
```

### Run the Consolidated Test Class

```bash
# Run the entire consolidated test suite (all 63 tests)
./mvnw test -Dtest=CloudVaultApplicationTests
```

### Test Coverage Detail

All tests are implemented as `@Nested` JUnit 5 test suites inside [CloudVaultApplicationTests](src/test/java/com/example/cloudvault/CloudVaultApplicationTests.java).

<details>
<summary><b>Click to expand/collapse the full list of 63 unit and integration tests</b></summary>

| Nested Test Suite Class | What It Tests |
|-------------------------|---------------|
| `contextLoads()` | Verifies that the Spring Boot context boots up successfully. |
| `FileItemDTOTests` | Verifies no-args/all-args constructors, Lombok getters/setters for FileItemDTO. |
| `FolderDTOTests` | Verifies no-args constructors, custom getters/setters for FolderDTO. |
| `FolderContentsDTOTests` | Verifies structural storage of folders/files inside FolderContentsDTO. |
| `CreateFolderRequestTests` | Verifies request binding, constructor parameters, and field verification. |
| `FileUploadTaskDTOTests` | Verifies task status updates, duration calculation, and conversion logic from domain models. |
| `DocumentExtensions` | Verifies PDF, DOCX, TXT, and CSV file extension categorization. |
| `ImageExtensions` | Verifies PNG, JPG, GIF, and SVG image file extension categorization. |
| `VideoExtensions` | Verifies MP4, AVI, and MKV video file extension categorization. |
| `AudioExtensions` | Verifies MP3, WAV, and FLAC audio file extension categorization. |
| `ArchiveExtensions` | Verifies ZIP, RAR, 7Z, and TAR archive file extension categorization. |
| `GenericExtensions` | Verifies EXE, Makefile, and other unsupported extensions fallback to GenericFile. |
| `CaseSensitivity` | Verifies that file extension categorization is case-insensitive (e.g., .PDF or .JpG). |
| `FileItemBase` | Verifies base file properties, extension parsing, and Lombok annotation logic. |
| `Polymorphism` | Verifies correct polymorphic behavior when fetching file descriptions and categories. |
| `DocumentFileTests` | Verifies page count getters, editability properties, and type descriptions. |
| `ImageFileTests` | Verifies image dimension formatting, transparency defaults, and model properties. |
| `VideoFileTests` | Verifies duration seconds formatting, audio defaults, and video specifics. |
| `AudioFileTests` | Verifies MP3/WAV duration formatting, artist/album metadata extraction. |
| `ArchiveFileTests` | Verifies encryption defaults, uncompressed size checks, and compression ratio logic. |
| `GenericFileTests` | Verifies unknown extension descriptions and fallback defaults. |
| `FileUploadTaskTests` | Verifies tracking fields, task progress percent, and TaskStatus enum states. |
| `FolderTests` | Verifies subfolder nested lists, directory paths, and folder model logic. |

</details>

---

## 📡 API Endpoints

### Base URL: `http://localhost:8080`

---

### 📁 Folder Endpoints

#### 1. Get Root Folder Contents
Returns all folders and files in the root directory.

```bash
GET /api/folders/root
```

**Example:**
```bash
curl http://localhost:8080/api/folders/root
```

---

#### 2. Get Folder Contents
Returns contents of a specific folder.

```bash
GET /api/folders/contents?path={folderPath}
```

**Example:**
```bash
curl "http://localhost:8080/api/folders/contents?path=Documents"
```

---

#### 3. Create Folder
Creates a new folder (supports nested paths).

```bash
POST /api/folders
Content-Type: application/json

{
  "name": "folder-name",
  "parentPath": "optional/parent/path"
}
```

**Example:**
```bash
curl -X POST http://localhost:8080/api/folders \
  -H "Content-Type: application/json" \
  -d '{"name": "MyFolder", "parentPath": ""}'
```

**Create nested folder:**
```bash
curl -X POST http://localhost:8080/api/folders \
  -H "Content-Type: application/json" \
  -d '{"name": "SubFolder", "parentPath": "MyFolder"}'
```

---

#### 4. Delete Folder
Deletes a folder and all its contents.

```bash
DELETE /api/folders?path={folderPath}
```

**Example:**
```bash
curl -X DELETE "http://localhost:8080/api/folders?path=MyFolder"
```

---

### 📄 File Endpoints (Synchronous)

#### 1. Upload File
Uploads a single file to a specified folder.

```bash
POST /api/files/upload
Content-Type: multipart/form-data

file: (binary)
folderPath: (optional) target folder path
```

**Example:**
```bash
curl -X POST http://localhost:8080/api/files/upload \
  -F "file=@/path/to/your/file.pdf" \
  -F "folderPath=Documents"
```

---

#### 2. Download File
Downloads a file from the storage.

```bash
GET /api/files/download?path={filePath}
```

**Example:**
```bash
curl -O "http://localhost:8080/api/files/download?path=Documents/file.pdf"
```

---

#### 3. Delete File
Removes a file from storage.

```bash
DELETE /api/files?path={filePath}
```

**Example:**
```bash
curl -X DELETE "http://localhost:8080/api/files?path=Documents/file.pdf"
```

---

### ⚡ Async File Endpoints

#### 1. Upload File Asynchronously
Starts an async upload and returns immediately with a task ID.

```bash
POST /api/async/files/upload
Content-Type: multipart/form-data

file: (binary)
folderPath: (optional) target folder path
```

**Example:**
```bash
curl -X POST http://localhost:8080/api/async/files/upload \
  -F "file=@/path/to/your/file.pdf" \
  -F "folderPath=Documents"
```

**Response:**
```json
{
  "taskId": "abc123-uuid",
  "message": "File upload started",
  "statusUrl": "/api/async/files/status/abc123-uuid"
}
```

---

#### 2. Upload File Async (Wait for Result)
Uploads asynchronously but waits for completion before responding.

```bash
POST /api/async/files/upload-sync
Content-Type: multipart/form-data

file: (binary)
folderPath: (optional) target folder path
```

**Example:**
```bash
curl -X POST http://localhost:8080/api/async/files/upload-sync \
  -F "file=@/path/to/your/file.pdf" \
  -F "folderPath=Documents"
```

---

#### 3. Batch Upload Files
Upload multiple files at once asynchronously.

```bash
POST /api/async/files/batch-upload
Content-Type: multipart/form-data

files: (multiple binary files)
folderPath: (optional) target folder path
```

**Example:**
```bash
curl -X POST http://localhost:8080/api/async/files/batch-upload \
  -F "files=@file1.pdf" \
  -F "files=@file2.jpg" \
  -F "files=@file3.mp3" \
  -F "folderPath=Documents"
```

**Response:**
```json
{
  "totalFiles": 3,
  "taskIds": {
    "file1.pdf": "task-id-1",
    "file2.jpg": "task-id-2",
    "file3.mp3": "task-id-3"
  },
  "message": "Batch upload started"
}
```

---

#### 4. Check Upload Status
Get the current status of an upload task.

```bash
GET /api/async/files/status/{taskId}
```

**Example:**
```bash
curl http://localhost:8080/api/async/files/status/abc123-uuid
```

**Response:**
```json
{
  "taskId": "abc123-uuid",
  "fileName": "file.pdf",
  "status": "COMPLETED",
  "progress": 100,
  "createdAt": "2025-12-10T10:30:00",
  "completedAt": "2025-12-10T10:30:05"
}
```

---

#### 5. Delete Task Record
Remove a completed task from tracking.

```bash
DELETE /api/async/files/status/{taskId}
```

**Example:**
```bash
curl -X DELETE http://localhost:8080/api/async/files/status/abc123-uuid
```

---

### 📝 Quick Verification Commands (via curl)

You can quickly test and verify the REST API endpoints using the following `curl` command sequence:

```bash
# 1. Create a folder
curl -X POST http://localhost:8080/api/folders \
  -H "Content-Type: application/json" \
  -d '{"name": "TestFolder", "parentPath": ""}'

# 2. Upload a file to the folder (runs synchronously)
curl -X POST http://localhost:8080/api/files/upload \
  -F "file=@README.md" \
  -F "folderPath=TestFolder"

# 3. List folder contents
curl "http://localhost:8080/api/folders/contents?path=TestFolder"

# 4. Download the file
curl -O "http://localhost:8080/api/files/download?path=TestFolder/README.md"

# 5. Delete the file
curl -X DELETE "http://localhost:8080/api/files?path=TestFolder/README.md"

# 6. Delete the folder
curl -X DELETE "http://localhost:8080/api/folders?path=TestFolder"
```

---

## 📂 Project Structure

```
cloud-vault/
├── src/
│   ├── main/java/com/example/cloudvault/
│   │   ├── CloudVaultApplication.java       # Application entry point (@EnableAsync)
│   │   ├── config/
│   │   │   ├── AsyncConfig.java             # Thread pool configuration
│   │   │   └── SecurityConfig.java          # Security settings
│   │   ├── controller/
│   │   │   ├── FileController.java          # Sync file operations
│   │   │   ├── FolderController.java        # Folder management
│   │   │   └── AsyncFileController.java     # Async file operations
│   │   ├── service/
│   │   │   ├── FileItemService.java         # File business logic
│   │   │   ├── FolderService.java           # Folder business logic
│   │   │   ├── FileStorageService.java      # Physical storage operations
│   │   │   └── AsyncFileProcessingService.java  # Async engine + task store
│   │   ├── model/
│   │   │   ├── FileItem.java                # Abstract base class
│   │   │   ├── DocumentFile.java            # PDF, DOCX, TXT files
│   │   │   ├── ImageFile.java               # JPG, PNG, GIF files
│   │   │   ├── VideoFile.java               # MP4, AVI, MOV files
│   │   │   ├── AudioFile.java               # MP3, WAV, FLAC files
│   │   │   ├── ArchiveFile.java             # ZIP, RAR, 7Z files
│   │   │   ├── GenericFile.java             # Other file types
│   │   │   ├── FileItemFactory.java         # Factory pattern impl
│   │   │   ├── Folder.java                  # Folder model
│   │   │   └── FileUploadTask.java          # Async task tracking DTO
│   │   └── dto/
│   │       ├── FileItemDTO.java
│   │       ├── FolderDTO.java
│   │       ├── FolderContentsDTO.java
│   │       ├── CreateFolderRequest.java
│   │       └── FileUploadTaskDTO.java
│   ├── main/resources/
│   │   ├── application.properties           # Server and storage config
│   │   └── static/index.html                # Single-page UI
│   └── test/java/com/example/cloudvault/
│       └── CloudVaultApplicationTests.java  # Consolidated test suite containing all 63 unit and integration tests
├── storage/                                  # Runtime file storage directory
├── pom.xml                                   # Maven configuration
└── README.md
```

---

## 🎓 OOP Concepts Demonstrated

### 1. Inheritance
```
FileItem (Abstract Base Class)
    ├── DocumentFile
    ├── ImageFile
    ├── VideoFile
    ├── AudioFile
    ├── ArchiveFile
    └── GenericFile
```

### 2. Abstraction
- `FileItem` is an abstract class defining common file properties
- Abstract methods `getFileTypeCategory()` and `getFileTypeDescription()` implemented by subclasses

### 3. Polymorphism
- Different file types respond uniquely to the same method calls
- Factory pattern creates appropriate subclass instances based on file extension

### 4. Encapsulation
- Private fields with Lombok-generated getters/setters (`@Data`, `@Getter`, `@Setter`)
- Service layer encapsulates business logic
- DTOs separate internal models from API responses

### 5. Design Patterns
- **Factory Pattern** — `FileItemFactory` creates appropriate file type instances
- **Strategy Pattern** — Different file type implementations handle type-specific logic

### 6. Multithreading
- `AsyncConfig` configures thread pools for concurrent file processing
- `CompletableFuture` enables non-blocking async operations
- `ConcurrentHashMap` ensures thread-safe task tracking



---

## 📄 License

This project is for educational purposes.
