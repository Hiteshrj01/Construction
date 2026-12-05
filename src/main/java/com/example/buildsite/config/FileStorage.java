package com.example.buildsite.config;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import org.springframework.web.multipart.MultipartFile;

import java.io.IOException;
import java.net.URI;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;
import java.nio.file.*;
import java.util.List;
import java.util.UUID;

@Service
public class FileStorage {
    private final Path dir;
    private final String supabaseUrl;
    private final String bucket;
    private final String serviceRoleKey;
    private final HttpClient http = HttpClient.newHttpClient();

    public FileStorage(@Value("${app.upload-dir:uploads}") String uploadDir,
                       @Value("${app.storage.supabase-url:}") String supabaseUrl,
                       @Value("${app.storage.supabase-bucket:}") String bucket,
                       @Value("${app.storage.supabase-service-role-key:}") String serviceRoleKey) throws IOException {
        this.dir = Paths.get(uploadDir).toAbsolutePath();
        Files.createDirectories(dir);
        this.supabaseUrl = supabaseUrl == null ? "" : supabaseUrl.replaceAll("/+$", "");
        this.bucket = bucket == null ? "" : bucket;
        this.serviceRoleKey = serviceRoleKey == null ? "" : serviceRoleKey;
    }

    public Path getDir() { return dir; }

    /** Saves an image to Supabase Storage when configured, otherwise to local disk. */
    public String save(MultipartFile file) throws IOException {
        if (file == null || file.isEmpty()) return null;

        String original = file.getOriginalFilename() == null ? "" : file.getOriginalFilename().toLowerCase();
        String ext = original.contains(".") ? original.substring(original.lastIndexOf('.') + 1) : "";
        if (!List.of("jpg", "jpeg", "png", "webp", "gif", "svg").contains(ext))
            throw new IllegalArgumentException("Only image files (jpg, png, webp, gif) are allowed");

        String name = UUID.randomUUID() + "." + ext;
        if (isSupabaseConfigured()) {
            return saveToSupabase(file, name);
        }

        file.transferTo(dir.resolve(name));
        return "/uploads/" + name;
    }

    private boolean isSupabaseConfigured() {
        return !supabaseUrl.isBlank() && !bucket.isBlank() && !serviceRoleKey.isBlank();
    }

    private String saveToSupabase(MultipartFile file, String name) throws IOException {
        String contentType = file.getContentType() == null ? "application/octet-stream" : file.getContentType();
        String endpoint = supabaseUrl + "/storage/v1/object/" + bucket + "/" + name;
        HttpRequest request = HttpRequest.newBuilder(URI.create(endpoint))
                .header("Authorization", "Bearer " + serviceRoleKey)
                .header("apikey", serviceRoleKey)
                .header("Content-Type", contentType)
                .header("x-upsert", "false")
                .POST(HttpRequest.BodyPublishers.ofByteArray(fileBytes(file)))
                .build();

        try {
            HttpResponse<String> response = http.send(request, HttpResponse.BodyHandlers.ofString());
            if (response.statusCode() < 200 || response.statusCode() >= 300) {
                throw new IOException("Supabase image upload failed (HTTP " + response.statusCode() + "): " + response.body());
            }
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
            throw new IOException("Image upload was interrupted", e);
        }

        return supabaseUrl + "/storage/v1/object/public/" + bucket + "/" + name;
    }

    private byte[] fileBytes(MultipartFile file) throws IOException {
        return file.getBytes();
    }
}
