
package com.quickbite.storage;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Profile;
import org.springframework.stereotype.Service;
import org.springframework.web.multipart.MultipartFile;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.nio.file.StandardCopyOption;
import java.util.Set;
import java.util.UUID;

@Service
@Profile("!prod")
public class LocalImageStorageService implements ImageStorageService {

    private static final long MAX_FILE_SIZE = 5 * 1024 * 1024;

    private static final String IMAGE_URL_PREFIX = "/uploads/menu-items/";

    private static final Set<String> ALLOWED_CONTENT_TYPES = Set.of(
            "image/jpeg",
            "image/png",
            "image/webp"
    );

    @Value("${quickbite.upload-dir}")
    private String uploadDirectory;

    @Override
    public String store(MultipartFile image) {

        if (image == null || image.isEmpty()) {
            throw new IllegalArgumentException("Please select an image.");
        }

        if (image.getSize() > MAX_FILE_SIZE) {
            throw new IllegalArgumentException("Image size must not exceed 5 MB.");
        }

        String contentType = image.getContentType();

        if (contentType == null || !ALLOWED_CONTENT_TYPES.contains(contentType)) {
            throw new IllegalArgumentException(
                    "Invalid file type. Please upload JPEG, PNG, or WEBP."
            );
        }

        String fileExtension = switch (contentType) {
            case "image/jpeg" -> ".jpg";
            case "image/png" -> ".png";
            case "image/webp" -> ".webp";
            default -> throw new IllegalArgumentException("Unsupported image format.");
        };

        String fileName = UUID.randomUUID() + fileExtension;

        try {
            Path uploadPath = Paths.get(uploadDirectory);
            Files.createDirectories(uploadPath);

            Path targetPath = uploadPath.resolve(fileName);

            Files.copy(
                    image.getInputStream(),
                    targetPath,
                    StandardCopyOption.REPLACE_EXISTING
            );

            return "/uploads/menu-items/" + fileName;

        } catch (IOException exception) {
            throw new RuntimeException("Failed to store image.", exception);
        }
    }

    @Override
    public void delete(String imageUrl) {

        if (imageUrl == null || imageUrl.isBlank()) {
            return;
        }

        if (!imageUrl.startsWith(IMAGE_URL_PREFIX)) {
            throw new IllegalArgumentException("Invalid menu image URL.");
        }

        String fileName = imageUrl.substring(IMAGE_URL_PREFIX.length());

        // Only UUID-generated filenames with supported extensions are accepted.
        String[] parts = fileName.split("\\.", -1);

        if (parts.length != 2 ||
                !Set.of("jpg", "png", "webp").contains(parts[1])) {
            throw new IllegalArgumentException("Invalid image filename.");
        }

        try {
            UUID.fromString(parts[0]);
        } catch (IllegalArgumentException exception) {
            throw new IllegalArgumentException("Invalid image filename.");
        }

        try {
            Path uploadPath = Paths.get(uploadDirectory)
                    .toAbsolutePath()
                    .normalize();

            Path imagePath = uploadPath.resolve(fileName).normalize();

            if (!imagePath.startsWith(uploadPath)) {
                throw new IllegalArgumentException("Invalid image path.");
            }

            Files.deleteIfExists(imagePath);

        } catch (IOException exception) {
            throw new RuntimeException("Failed to delete image.", exception);
        }
    }
}
