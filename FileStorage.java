package com.example.buildsite.config;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import org.springframework.web.multipart.MultipartFile;
import java.io.IOException;
import java.nio.file.*;
import java.util.List;
import java.util.UUID;

@Service
public class FileStorage {
    private final Path dir;

    public FileStorage(@Value("${app.upload-dir}") String uploadDir) throws IOException {
        this.dir = Paths.get(uploadDir).toAbsolutePath();
        Files.createDirectories(dir);
    }

    public Path getDir() { return dir; }

    /** Saves an image and returns its public URL path, or null if no file was sent. */
    public String save(MultipartFile file) throws IOException {
        if (file == null || file.isEmpty()) return null;
        String original = file.getOriginalFilename() == null ? "" : file.getOriginalFilename().toLowerCase();
        String ext = original.contains(".") ? original.substring(original.lastIndexOf('.') + 1) : "";
        if (!List.of("jpg", "jpeg", "png", "webp", "gif").contains(ext))
            throw new IllegalArgumentException("Only image files (jpg, png, webp, gif) are allowed");
        String name = UUID.randomUUID() + "." + ext;
        file.transferTo(dir.resolve(name));
        return "/uploads/" + name;
    }
}
