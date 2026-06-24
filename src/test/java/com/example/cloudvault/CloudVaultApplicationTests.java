package com.example.cloudvault;

import com.example.cloudvault.dto.*;
import com.example.cloudvault.model.*;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.Test;
import org.springframework.boot.test.context.SpringBootTest;

import java.time.LocalDateTime;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

@SpringBootTest
class CloudVaultApplicationTests {

    @Test
    void contextLoads() {
    }    
    // DTO Tests  

    @Nested
    @DisplayName("FileItemDTO")
    class FileItemDTOTests {

        @Test
        @DisplayName("No-args constructor creates object with null fields")
        void noArgsConstructor() {
            FileItemDTO dto = new FileItemDTO();
            assertNull(dto.getName());
            assertNull(dto.getPath());
            assertNull(dto.getSize());
            assertNull(dto.getMimeType());
        }

        @Test
        @DisplayName("All-args constructor populates all fields")
        void allArgsConstructor() {
            LocalDateTime now = LocalDateTime.now();
            FileItemDTO dto = new FileItemDTO(
                "report.pdf", "/docs/report.pdf", 1024L,
                "application/pdf", "DOCUMENT", "PDF Document",
                "pdf", now, now
            );

            assertEquals("report.pdf", dto.getName());
            assertEquals("/docs/report.pdf", dto.getPath());
            assertEquals(1024L, dto.getSize());
            assertEquals("application/pdf", dto.getMimeType());
            assertEquals("DOCUMENT", dto.getFileTypeCategory());
            assertEquals("PDF Document", dto.getFileTypeDescription());
            assertEquals("pdf", dto.getExtension());
            assertEquals(now, dto.getCreatedAt());
            assertEquals(now, dto.getUpdatedAt());
        }

        @Test
        @DisplayName("Setters update fields correctly")
        void settersWork() {
            FileItemDTO dto = new FileItemDTO();
            dto.setName("image.png");
            dto.setSize(4096L);
            dto.setFileTypeCategory("IMAGE");

            assertEquals("image.png", dto.getName());
            assertEquals(4096L, dto.getSize());
            assertEquals("IMAGE", dto.getFileTypeCategory());
        }
    }

    @Nested
    @DisplayName("FolderDTO")
    class FolderDTOTests {

        @Test
        @DisplayName("No-args constructor creates empty DTO")
        void noArgsConstructor() {
            FolderDTO dto = new FolderDTO();
            assertNull(dto.getName());
            assertNull(dto.getPath());
        }

        @Test
        @DisplayName("Setters populate folder info")
        void settersWork() {
            LocalDateTime now = LocalDateTime.now();
            FolderDTO dto = new FolderDTO();
            dto.setName("Documents");
            dto.setPath("Documents");
            dto.setCreatedAt(now);
            dto.setUpdatedAt(now);

            assertEquals("Documents", dto.getName());
            assertEquals("Documents", dto.getPath());
            assertEquals(now, dto.getCreatedAt());
        }
    }

    @Nested
    @DisplayName("FolderContentsDTO")
    class FolderContentsDTOTests {

        @Test
        @DisplayName("Can hold lists of folders and files")
        void holdsLists() {
            FolderDTO folder = new FolderDTO();
            folder.setName("Photos");

            FileItemDTO file = new FileItemDTO();
            file.setName("cat.jpg");

            FolderContentsDTO contents = new FolderContentsDTO();
            contents.setFolders(List.of(folder));
            contents.setFiles(List.of(file));

            assertEquals(1, contents.getFolders().size());
            assertEquals("Photos", contents.getFolders().get(0).getName());
            assertEquals(1, contents.getFiles().size());
            assertEquals("cat.jpg", contents.getFiles().get(0).getName());
        }

        @Test
        @DisplayName("Empty contents")
        void emptyContents() {
            FolderContentsDTO contents = new FolderContentsDTO(List.of(), List.of());
            assertTrue(contents.getFolders().isEmpty());
            assertTrue(contents.getFiles().isEmpty());
        }
    }

    @Nested
    @DisplayName("CreateFolderRequest")
    class CreateFolderRequestTests {

        @Test
        @DisplayName("parentPath field exists and is settable")
        void parentPathField() {
            CreateFolderRequest req = new CreateFolderRequest();
            req.setName("NewFolder");
            req.setParentPath("Documents");

            assertEquals("NewFolder", req.getName());
            assertEquals("Documents", req.getParentPath());
        }

        @Test
        @DisplayName("All-args constructor works")
        void allArgsConstructor() {
            CreateFolderRequest req = new CreateFolderRequest("SubDir", "Parent");
            assertEquals("SubDir", req.getName());
            assertEquals("Parent", req.getParentPath());
        }
    }

    @Nested
    @DisplayName("FileUploadTaskDTO")
    class FileUploadTaskDTOTests {

        @Test
        @DisplayName("fromTask() converts model to DTO correctly")
        void fromTaskConversion() {
            LocalDateTime start = LocalDateTime.of(2026, 6, 24, 10, 0, 0);
            LocalDateTime end = LocalDateTime.of(2026, 6, 24, 10, 0, 5);

            FileUploadTask task = new FileUploadTask();
            task.setTaskId("task-abc");
            task.setFileName("data.csv");
            task.setFolderPath("Reports");
            task.setStatus(FileUploadTask.TaskStatus.COMPLETED);
            task.setMessage("Upload complete");
            task.setFilePath("Reports/data.csv");
            task.setFileSize(2048L);
            task.setStartTime(start);
            task.setEndTime(end);
            task.setProgressPercent(100);

            FileUploadTaskDTO dto = FileUploadTaskDTO.fromTask(task);

            assertEquals("task-abc", dto.getTaskId());
            assertEquals("data.csv", dto.getFileName());
            assertEquals("Reports", dto.getFolderPath());
            assertEquals("COMPLETED", dto.getStatus());
            assertEquals("Upload complete", dto.getMessage());
            assertEquals("Reports/data.csv", dto.getFilePath());
            assertEquals(2048L, dto.getFileSize());
            assertEquals(start, dto.getStartTime());
            assertEquals(end, dto.getEndTime());
            assertEquals(100, dto.getProgressPercent());
            assertEquals(5000L, dto.getDurationMs()); // 5 seconds = 5000ms
        }

        @Test
        @DisplayName("fromTask() handles null status gracefully")
        void fromTaskNullStatus() {
            FileUploadTask task = new FileUploadTask();
            task.setTaskId("task-xyz");

            FileUploadTaskDTO dto = FileUploadTaskDTO.fromTask(task);

            assertEquals("task-xyz", dto.getTaskId());
            assertNull(dto.getStatus());
            assertNull(dto.getDurationMs());
        }

        @Test
        @DisplayName("durationMs is null when start or end is missing")
        void durationNullWhenTimeMissing() {
            FileUploadTask task = new FileUploadTask();
            task.setTaskId("task-001");
            task.setStartTime(LocalDateTime.now());
            // endTime is null

            FileUploadTaskDTO dto = FileUploadTaskDTO.fromTask(task);
            assertNull(dto.getDurationMs());
        }
    }

    
    // FileItem Factory Tests   

    @Nested
    @DisplayName("Document file extensions")
    class DocumentExtensions {

        @Test
        @DisplayName("PDF → DocumentFile")
        void pdfCreatesDocumentFile() {
            FileItem item = FileItemFactory.createFileItem("report.pdf", "/docs/report.pdf", 1024L, "application/pdf");
            assertInstanceOf(DocumentFile.class, item);
            assertEquals("report.pdf", item.getName());
            assertEquals("/docs/report.pdf", item.getPath());
            assertEquals(1024L, item.getSize());
            assertEquals("application/pdf", item.getMimeType());
        }

        @Test
        @DisplayName("DOCX → DocumentFile")
        void docxCreatesDocumentFile() {
            FileItem item = FileItemFactory.createFileItem("resume.docx", "/resume.docx", 2048L, "application/vnd.openxmlformats-officedocument.wordprocessingml.document");
            assertInstanceOf(DocumentFile.class, item);
        }

        @Test
        @DisplayName("TXT → DocumentFile")
        void txtCreatesDocumentFile() {
            FileItem item = FileItemFactory.createFileItem("notes.txt", "/notes.txt", 256L, "text/plain");
            assertInstanceOf(DocumentFile.class, item);
        }

        @Test
        @DisplayName("CSV → DocumentFile")
        void csvCreatesDocumentFile() {
            FileItem item = FileItemFactory.createFileItem("data.csv", "/data.csv", 512L, "text/csv");
            assertInstanceOf(DocumentFile.class, item);
        }
    }

    @Nested
    @DisplayName("Image file extensions")
    class ImageExtensions {

        @Test
        @DisplayName("PNG → ImageFile")
        void pngCreatesImageFile() {
            FileItem item = FileItemFactory.createFileItem("logo.png", "/images/logo.png", 4096L, "image/png");
            assertInstanceOf(ImageFile.class, item);
        }

        @Test
        @DisplayName("JPG → ImageFile")
        void jpgCreatesImageFile() {
            FileItem item = FileItemFactory.createFileItem("photo.jpg", "/photo.jpg", 8192L, "image/jpeg");
            assertInstanceOf(ImageFile.class, item);
        }

        @Test
        @DisplayName("GIF → ImageFile")
        void gifCreatesImageFile() {
            FileItem item = FileItemFactory.createFileItem("animation.gif", "/animation.gif", 1500L, "image/gif");
            assertInstanceOf(ImageFile.class, item);
        }

        @Test
        @DisplayName("SVG → ImageFile")
        void svgCreatesImageFile() {
            FileItem item = FileItemFactory.createFileItem("icon.svg", "/icon.svg", 300L, "image/svg+xml");
            assertInstanceOf(ImageFile.class, item);
        }
    }

    @Nested
    @DisplayName("Video file extensions")
    class VideoExtensions {

        @Test
        @DisplayName("MP4 → VideoFile")
        void mp4CreatesVideoFile() {
            FileItem item = FileItemFactory.createFileItem("clip.mp4", "/videos/clip.mp4", 50000L, "video/mp4");
            assertInstanceOf(VideoFile.class, item);
        }

        @Test
        @DisplayName("AVI → VideoFile")
        void aviCreatesVideoFile() {
            FileItem item = FileItemFactory.createFileItem("movie.avi", "/movie.avi", 100000L, "video/x-msvideo");
            assertInstanceOf(VideoFile.class, item);
        }

        @Test
        @DisplayName("MKV → VideoFile")
        void mkvCreatesVideoFile() {
            FileItem item = FileItemFactory.createFileItem("film.mkv", "/film.mkv", 200000L, "video/x-matroska");
            assertInstanceOf(VideoFile.class, item);
        }
    }

    @Nested
    @DisplayName("Audio file extensions")
    class AudioExtensions {

        @Test
        @DisplayName("MP3 → AudioFile")
        void mp3CreatesAudioFile() {
            FileItem item = FileItemFactory.createFileItem("song.mp3", "/music/song.mp3", 5000L, "audio/mpeg");
            assertInstanceOf(AudioFile.class, item);
        }

        @Test
        @DisplayName("WAV → AudioFile")
        void wavCreatesAudioFile() {
            FileItem item = FileItemFactory.createFileItem("sound.wav", "/sound.wav", 30000L, "audio/wav");
            assertInstanceOf(AudioFile.class, item);
        }

        @Test
        @DisplayName("FLAC → AudioFile")
        void flacCreatesAudioFile() {
            FileItem item = FileItemFactory.createFileItem("track.flac", "/track.flac", 25000L, "audio/flac");
            assertInstanceOf(AudioFile.class, item);
        }
    }

    @Nested
    @DisplayName("Archive file extensions")
    class ArchiveExtensions {

        @Test
        @DisplayName("ZIP → ArchiveFile")
        void zipCreatesArchiveFile() {
            FileItem item = FileItemFactory.createFileItem("backup.zip", "/backup.zip", 10000L, "application/zip");
            assertInstanceOf(ArchiveFile.class, item);
        }

        @Test
        @DisplayName("RAR → ArchiveFile")
        void rarCreatesArchiveFile() {
            FileItem item = FileItemFactory.createFileItem("archive.rar", "/archive.rar", 15000L, "application/vnd.rar");
            assertInstanceOf(ArchiveFile.class, item);
        }

        @Test
        @DisplayName("7Z → ArchiveFile")
        void sevenZCreatesArchiveFile() {
            FileItem item = FileItemFactory.createFileItem("data.7z", "/data.7z", 8000L, "application/x-7z-compressed");
            assertInstanceOf(ArchiveFile.class, item);
        }

        @Test
        @DisplayName("TAR → ArchiveFile")
        void tarCreatesArchiveFile() {
            FileItem item = FileItemFactory.createFileItem("release.tar", "/release.tar", 20000L, "application/x-tar");
            assertInstanceOf(ArchiveFile.class, item);
        }
    }

    @Nested
    @DisplayName("Unknown file extensions → GenericFile")
    class GenericExtensions {

        @Test
        @DisplayName("Unknown extension → GenericFile")
        void unknownExtensionCreatesGenericFile() {
            FileItem item = FileItemFactory.createFileItem("config.xyz", "/config.xyz", 100L, "application/octet-stream");
            assertInstanceOf(GenericFile.class, item);
        }

        @Test
        @DisplayName("No extension → GenericFile")
        void noExtensionCreatesGenericFile() {
            FileItem item = FileItemFactory.createFileItem("Makefile", "/Makefile", 50L, "application/octet-stream");
            assertInstanceOf(GenericFile.class, item);
        }

        @Test
        @DisplayName(".exe → GenericFile")
        void exeCreatesGenericFile() {
            FileItem item = FileItemFactory.createFileItem("setup.exe", "/setup.exe", 5000L, "application/x-msdownload");
            assertInstanceOf(GenericFile.class, item);
        }
    }

    @Nested
    @DisplayName("Case-insensitive extension handling")
    class CaseSensitivity {

        @Test
        @DisplayName("UPPERCASE .PDF → DocumentFile")
        void uppercasePdfHandled() {
            FileItem item = FileItemFactory.createFileItem("FILE.PDF", "/FILE.PDF", 1024L, "application/pdf");
            assertInstanceOf(DocumentFile.class, item);
        }

        @Test
        @DisplayName("MixedCase .JpG → ImageFile")
        void mixedCaseJpgHandled() {
            FileItem item = FileItemFactory.createFileItem("photo.JpG", "/photo.JpG", 2048L, "image/jpeg");
            assertInstanceOf(ImageFile.class, item);
        }
    }

    
    // FileItem Model Tests  
    
    @Nested
    @DisplayName("FileItem base class")
    class FileItemBase {

        @Test
        @DisplayName("getExtension() parses extension from filename")
        void getExtensionFromFilename() {
            DocumentFile doc = new DocumentFile("report.pdf", "/report.pdf", 1024L, "application/pdf");
            assertEquals("pdf", doc.getExtension());
        }

        @Test
        @DisplayName("getExtension() returns empty string for no-extension files")
        void getExtensionWhenNoExtension() {
            GenericFile file = new GenericFile("Makefile", "/Makefile", 100L, "application/octet-stream");
            assertEquals("", file.getExtension());
        }

        @Test
        @DisplayName("getExtension() returns last segment after last dot")
        void getExtensionMultipleDots() {
            GenericFile file = new GenericFile("archive.tar.gz", "/archive.tar.gz", 5000L, "application/gzip");
            assertEquals("gz", file.getExtension());
        }

        @Test
        @DisplayName("Lombok @Data generates setters/getters for base fields")
        void lombokAccessors() {
            DocumentFile doc = new DocumentFile();
            LocalDateTime now = LocalDateTime.now();

            doc.setName("test.pdf");
            doc.setPath("/test.pdf");
            doc.setSize(999L);
            doc.setMimeType("application/pdf");
            doc.setCreatedAt(now);
            doc.setUpdatedAt(now);

            assertEquals("test.pdf", doc.getName());
            assertEquals("/test.pdf", doc.getPath());
            assertEquals(999L, doc.getSize());
            assertEquals("application/pdf", doc.getMimeType());
            assertEquals(now, doc.getCreatedAt());
            assertEquals(now, doc.getUpdatedAt());
        }
    }

    @Nested
    @DisplayName("Polymorphic behavior across file types")
    class Polymorphism {

        @Test
        @DisplayName("Each subclass returns its own file type category")
        void eachSubclassReturnsCategory() {
            assertEquals("DOCUMENT", new DocumentFile("a.pdf", "/a.pdf", 1L, "application/pdf").getFileTypeCategory());
            assertEquals("IMAGE", new ImageFile("a.png", "/a.png", 1L, "image/png").getFileTypeCategory());
            assertEquals("VIDEO", new VideoFile("a.mp4", "/a.mp4", 1L, "video/mp4").getFileTypeCategory());
            assertEquals("AUDIO", new AudioFile("a.mp3", "/a.mp3", 1L, "audio/mpeg").getFileTypeCategory());
            assertEquals("ARCHIVE", new ArchiveFile("a.zip", "/a.zip", 1L, "application/zip").getFileTypeCategory());
            assertEquals("GENERIC", new GenericFile("a.xyz", "/a.xyz", 1L, "application/octet-stream").getFileTypeCategory());
        }

        @Test
        @DisplayName("Calling getFileTypeDescription() through a base reference works polymorphically")
        void polymorphicDescriptionCall() {
            FileItem item = FileItemFactory.createFileItem("song.mp3", "/song.mp3", 5000L, "audio/mpeg");
            assertEquals("MP3 Audio", item.getFileTypeDescription());
        }
    }

    @Nested
    @DisplayName("DocumentFile specifics")
    class DocumentFileTests {

        @Test
        @DisplayName("PDF → 'PDF Document' description")
        void pdfDescription() {
            DocumentFile doc = new DocumentFile("file.pdf", "/file.pdf", 1024L, "application/pdf");
            assertEquals("PDF Document", doc.getFileTypeDescription());
        }

        @Test
        @DisplayName("DOCX → 'Word Document' description")
        void docxDescription() {
            DocumentFile doc = new DocumentFile("file.docx", "/file.docx", 2048L, "application/vnd.openxmlformats-officedocument.wordprocessingml.document");
            assertEquals("Word Document", doc.getFileTypeDescription());
        }

        @Test
        @DisplayName("Lombok @Getter/@Setter for pageCount and isEditable")
        void subclassAccessors() {
            DocumentFile doc = new DocumentFile();
            doc.setPageCount(42);
            doc.setIsEditable(true);

            assertEquals(42, doc.getPageCount());
            assertTrue(doc.getIsEditable());
        }
    }

    @Nested
    @DisplayName("ImageFile specifics")
    class ImageFileTests {

        @Test
        @DisplayName("getDimensions() returns 'WxH' when set")
        void dimensionsWhenSet() {
            ImageFile img = new ImageFile();
            img.setWidth(1920);
            img.setHeight(1080);
            assertEquals("1920x1080", img.getDimensions());
        }

        @Test
        @DisplayName("getDimensions() returns 'Unknown' when not set")
        void dimensionsWhenNull() {
            ImageFile img = new ImageFile();
            assertEquals("Unknown", img.getDimensions());
        }

        @Test
        @DisplayName("PNG constructor sets hasTransparency = true")
        void pngHasTransparency() {
            ImageFile img = new ImageFile("logo.png", "/logo.png", 4096L, "image/png");
            assertTrue(img.getHasTransparency());
        }

        @Test
        @DisplayName("JPG constructor sets hasTransparency = false")
        void jpgNoTransparency() {
            ImageFile img = new ImageFile("photo.jpg", "/photo.jpg", 8192L, "image/jpeg");
            assertFalse(img.getHasTransparency());
        }
    }

    @Nested
    @DisplayName("VideoFile specifics")
    class VideoFileTests {

        @Test
        @DisplayName("getFormattedDuration() formats minutes:seconds")
        void formattedDurationMinutes() {
            VideoFile vid = new VideoFile();
            vid.setDurationSeconds(185); // 3:05
            assertEquals("3:05", vid.getFormattedDuration());
        }

        @Test
        @DisplayName("getFormattedDuration() formats hours:minutes:seconds")
        void formattedDurationHours() {
            VideoFile vid = new VideoFile();
            vid.setDurationSeconds(3661); // 1:01:01
            assertEquals("1:01:01", vid.getFormattedDuration());
        }

        @Test
        @DisplayName("getFormattedDuration() returns 'Unknown' when null")
        void formattedDurationNull() {
            VideoFile vid = new VideoFile();
            assertEquals("Unknown", vid.getFormattedDuration());
        }

        @Test
        @DisplayName("Constructor defaults hasAudio to true")
        void defaultHasAudio() {
            VideoFile vid = new VideoFile("clip.mp4", "/clip.mp4", 50000L, "video/mp4");
            assertTrue(vid.getHasAudio());
        }
    }

    @Nested
    @DisplayName("AudioFile specifics")
    class AudioFileTests {

        @Test
        @DisplayName("getFormattedDuration() formats correctly")
        void formattedDuration() {
            AudioFile audio = new AudioFile();
            audio.setDurationSeconds(245); // 4:05
            assertEquals("4:05", audio.getFormattedDuration());
        }

        @Test
        @DisplayName("Metadata fields can be set and read")
        void metadataFields() {
            AudioFile audio = new AudioFile();
            audio.setArtist("Pink Floyd");
            audio.setAlbum("The Wall");
            audio.setGenre("Rock");
            audio.setBitrate("320kbps");
            audio.setSampleRate(44100);

            assertEquals("Pink Floyd", audio.getArtist());
            assertEquals("The Wall", audio.getAlbum());
            assertEquals("Rock", audio.getGenre());
            assertEquals("320kbps", audio.getBitrate());
            assertEquals(44100, audio.getSampleRate());
        }
    }

    @Nested
    @DisplayName("ArchiveFile specifics")
    class ArchiveFileTests {

        @Test
        @DisplayName("Constructor defaults isEncrypted to false")
        void defaultNotEncrypted() {
            ArchiveFile archive = new ArchiveFile("backup.zip", "/backup.zip", 10000L, "application/zip");
            assertFalse(archive.getIsEncrypted());
        }

        @Test
        @DisplayName("getCompressionRatio() calculates correctly")
        void compressionRatio() {
            ArchiveFile archive = new ArchiveFile("data.zip", "/data.zip", 3000L, "application/zip");
            archive.setUncompressedSize(10000L);
            assertEquals("70.0%", archive.getCompressionRatio());
        }

        @Test
        @DisplayName("getCompressionRatio() returns 'Unknown' when size data missing")
        void compressionRatioUnknown() {
            ArchiveFile archive = new ArchiveFile();
            assertEquals("Unknown", archive.getCompressionRatio());
        }
    }

    @Nested
    @DisplayName("GenericFile specifics")
    class GenericFileTests {

        @Test
        @DisplayName("Known extension → 'EXT File' description")
        void knownExtensionDescription() {
            GenericFile file = new GenericFile("run.exe", "/run.exe", 1000L, "application/x-msdownload");
            assertEquals("EXE File", file.getFileTypeDescription());
        }

        @Test
        @DisplayName("No extension → 'Unknown File' description")
        void noExtensionDescription() {
            GenericFile file = new GenericFile("LICENSE", "/LICENSE", 500L, "application/octet-stream");
            assertEquals("Unknown File", file.getFileTypeDescription());
        }
    }

    @Nested
    @DisplayName("FileUploadTask model")
    class FileUploadTaskTests {

        @Test
        @DisplayName("All fields accessible via Lombok @Data")
        void allFieldsAccessible() {
            FileUploadTask task = new FileUploadTask();
            LocalDateTime now = LocalDateTime.now();

            task.setTaskId("task-123");
            task.setFileName("report.pdf");
            task.setFolderPath("Documents");
            task.setStatus(FileUploadTask.TaskStatus.IN_PROGRESS);
            task.setMessage("Processing...");
            task.setFilePath("Documents/report.pdf");
            task.setFileSize(2048L);
            task.setStartTime(now);
            task.setProgressPercent(50);

            assertEquals("task-123", task.getTaskId());
            assertEquals("report.pdf", task.getFileName());
            assertEquals(FileUploadTask.TaskStatus.IN_PROGRESS, task.getStatus());
            assertEquals(50, task.getProgressPercent());
        }

        @Test
        @DisplayName("TaskStatus enum has all four states")
        void taskStatusEnum() {
            FileUploadTask.TaskStatus[] statuses = FileUploadTask.TaskStatus.values();
            assertEquals(4, statuses.length);
            assertNotNull(FileUploadTask.TaskStatus.valueOf("PENDING"));
            assertNotNull(FileUploadTask.TaskStatus.valueOf("IN_PROGRESS"));
            assertNotNull(FileUploadTask.TaskStatus.valueOf("COMPLETED"));
            assertNotNull(FileUploadTask.TaskStatus.valueOf("FAILED"));
        }
    }

    @Nested
    @DisplayName("Folder model")
    class FolderTests {

        @Test
        @DisplayName("Lombok @Data generates accessors for Folder")
        void folderAccessors() {
            Folder folder = new Folder();
            folder.setName("Documents");
            folder.setPath("Documents");

            assertEquals("Documents", folder.getName());
            assertEquals("Documents", folder.getPath());
            assertNull(folder.getSubfolders());
            assertNull(folder.getFiles());
        }
    }
}
