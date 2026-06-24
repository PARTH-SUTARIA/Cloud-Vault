package com.example.cloudvault.model;

import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

// Represents audio files like MP3, WAV, FLAC, etc.
@Getter
@Setter
@NoArgsConstructor
public class AudioFile extends FileItem {

    private Integer durationSeconds;
    private String bitrate;
    private Integer sampleRate;
    private String artist;
    private String album;
    private String genre;

    public AudioFile(String name, String path, Long size, String mimeType) {
        super(name, path, size, mimeType, null, null);
    }

    @Override
    public String getFileTypeCategory() {
        return "AUDIO";
    }

    @Override
    public String getFileTypeDescription() {
        String ext = getExtension();
        return switch (ext) {
            case "mp3" -> "MP3 Audio";
            case "wav" -> "WAV Audio";
            case "flac" -> "FLAC Audio";
            case "aac" -> "AAC Audio";
            case "ogg" -> "Ogg Vorbis Audio";
            case "m4a" -> "M4A Audio";
            case "wma" -> "Windows Media Audio";
            default -> "Audio File";
        };
    }

    public String getFormattedDuration() {
        if (durationSeconds == null) {
            return "Unknown";
        }
        int minutes = durationSeconds / 60;
        int seconds = durationSeconds % 60;
        return String.format("%d:%02d", minutes, seconds);
    }
}
