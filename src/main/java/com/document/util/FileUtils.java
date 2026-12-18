package com.document.util;

import org.springframework.web.multipart.MultipartFile;

import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.nio.file.StandardCopyOption;
import java.security.MessageDigest;
import java.util.HexFormat;
import java.util.Locale;
import java.util.UUID;

public final class FileUtils {

    private FileUtils() {}

    public static String sanitizeFilename(String original) {
        if (original == null || original.isBlank()) {
            return "document.bin";
        }
        String base = Paths.get(original).getFileName().toString();
        return base.replaceAll("[^a-zA-Z0-9._-]", "_");
    }

    public static String storeFile(Path uploadRoot, MultipartFile file) throws IOException {
        Files.createDirectories(uploadRoot);
        String safeName = sanitizeFilename(file.getOriginalFilename());
        String uniqueName = UUID.randomUUID().toString().substring(0, 8) + "_" + safeName;
        Path target = uploadRoot.resolve(uniqueName).normalize();
        Files.copy(file.getInputStream(), target, StandardCopyOption.REPLACE_EXISTING);
        return target.toString();
    }

    public static String storeTextSample(Path uploadRoot, String fileName, String content) throws IOException {
        Files.createDirectories(uploadRoot);
        String safeName = sanitizeFilename(fileName);
        String uniqueName = UUID.randomUUID().toString().substring(0, 8) + "_" + safeName;
        Path target = uploadRoot.resolve(uniqueName).normalize();
        Files.writeString(target, content, StandardCharsets.UTF_8);
        return target.toString();
    }

    public static String formatFileSize(long bytes) {
        if (bytes < 1024) return bytes + " B";
        double kb = bytes / 1024.0;
        if (kb < 1024) return String.format(Locale.US, "%.1f KB", kb);
        double mb = kb / 1024.0;
        if (mb < 1024) return String.format(Locale.US, "%.2f MB", mb);
        return String.format(Locale.US, "%.2f GB", mb / 1024.0);
    }

    public static String detectFileType(String fileName, String contentType) {
        if (contentType != null && !contentType.isBlank() && !contentType.equals("application/octet-stream")) {
            return contentType;
        }
        String lower = (fileName == null ? "" : fileName.toLowerCase(Locale.ROOT));
        if (lower.endsWith(".pdf")) return "application/pdf";
        if (lower.endsWith(".txt") || lower.endsWith(".md")) return "text/plain";
        if (lower.endsWith(".csv")) return "text/csv";
        if (lower.endsWith(".json")) return "application/json";
        if (lower.endsWith(".docx")) return "application/vnd.openxmlformats-officedocument.wordprocessingml.document";
        if (lower.endsWith(".xlsx")) return "application/vnd.openxmlformats-officedocument.spreadsheetml.sheet";
        if (lower.endsWith(".png")) return "image/png";
        if (lower.endsWith(".jpg") || lower.endsWith(".jpeg")) return "image/jpeg";
        return "application/octet-stream";
    }

    public static boolean isTextPreviewable(String fileType, String fileName) {
        String lowerType = fileType == null ? "" : fileType.toLowerCase(Locale.ROOT);
        String lowerName = fileName == null ? "" : fileName.toLowerCase(Locale.ROOT);
        return lowerType.startsWith("text/")
                || lowerType.contains("json")
                || lowerType.contains("xml")
                || lowerName.endsWith(".md")
                || lowerName.endsWith(".txt")
                || lowerName.endsWith(".csv")
                || lowerName.endsWith(".json");
    }

    public static String readPreviewText(String filePath, int maxChars) {
        try {
            Path p = Paths.get(filePath);
            if (!Files.exists(p)) return "[File not found on disk]";
            String text = Files.readString(p, StandardCharsets.UTF_8);
            return text.length() > maxChars ? text.substring(0, maxChars) + "\n... [truncated]" : text;
        } catch (Exception e) {
            return "[Binary or unreadable preview]";
        }
    }

    public static String sha256Short(String filePath) {
        try {
            Path p = Paths.get(filePath);
            if (!Files.exists(p)) return "N/A";
            byte[] bytes = Files.readAllBytes(p);
            byte[] digest = MessageDigest.getInstance("SHA-256").digest(bytes);
            return HexFormat.of().formatHex(digest).substring(0, 12);
        } catch (Exception e) {
            return "N/A";
        }
    }
}
