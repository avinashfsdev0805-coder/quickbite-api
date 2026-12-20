
package com.quickbite.storage;

import java.io.IOException;
import java.util.Set;
import java.util.UUID;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Profile;
import org.springframework.stereotype.Service;
import org.springframework.web.multipart.MultipartFile;

import software.amazon.awssdk.core.sync.RequestBody;
import software.amazon.awssdk.services.s3.S3Client;
import software.amazon.awssdk.services.s3.model.DeleteObjectRequest;
import software.amazon.awssdk.services.s3.model.PutObjectRequest;

@Service
@Profile("prod")
public class R2ImageStorageService implements ImageStorageService {

    private static final long MAX_FILE_SIZE = 5 * 1024 * 1024;

    private static final Set<String> ALLOWED_CONTENT_TYPES = Set.of(
            "image/jpeg",
            "image/png",
            "image/webp"
    );

    private final S3Client s3Client;
    private final String bucketName;
    private final String publicUrl;

    public R2ImageStorageService(
            S3Client s3Client,
            @Value("${quickbite.r2.bucket}") String bucketName,
            @Value("${quickbite.r2.public-url}") String publicUrl) {

        this.s3Client = s3Client;
        this.bucketName = bucketName;
        this.publicUrl = publicUrl.replaceAll("/+$", "");
    }

    @Override
    public String store(MultipartFile image) {

        if (image == null || image.isEmpty()) {
            throw new IllegalArgumentException("Please select an image.");
        }

        if (image.getSize() > MAX_FILE_SIZE) {
            throw new IllegalArgumentException(
                    "Image size must not exceed 5 MB.");
        }

        String contentType = image.getContentType();

        if (contentType == null ||
                !ALLOWED_CONTENT_TYPES.contains(contentType)) {
            throw new IllegalArgumentException(
                    "Invalid file type. Please upload JPEG, PNG, or WEBP.");
        }

        String extension = switch (contentType) {
            case "image/jpeg" -> ".jpg";
            case "image/png" -> ".png";
            case "image/webp" -> ".webp";
            default -> throw new IllegalArgumentException(
                    "Unsupported image format.");
        };

        String fileName = UUID.randomUUID() + extension;

        try {
            PutObjectRequest request = PutObjectRequest.builder()
                    .bucket(bucketName)
                    .key(fileName)
                    .contentType(contentType)
                    .build();

            s3Client.putObject(
                    request,
                    RequestBody.fromInputStream(
                            image.getInputStream(),
                            image.getSize())
            );

            return publicUrl + "/" + fileName;

        } catch (IOException exception) {
            throw new RuntimeException(
                    "Failed to read uploaded image.", exception);
        } catch (RuntimeException exception) {
            throw new RuntimeException(
                    "Failed to upload image to Cloudflare R2.", exception);
        }
    }

    @Override
    public void delete(String imageUrl) {

        if (imageUrl == null || imageUrl.isBlank()) {
            return;
        }

        String prefix = publicUrl + "/";

        if (!imageUrl.startsWith(prefix)) {
            throw new IllegalArgumentException(
                    "Invalid R2 menu image URL.");
        }

        String fileName = imageUrl.substring(prefix.length());

        String[] parts = fileName.split("\\.", -1);

        if (parts.length != 2 ||
                !Set.of("jpg", "png", "webp").contains(parts[1])) {
            throw new IllegalArgumentException(
                    "Invalid image filename.");
        }

        try {
            UUID.fromString(parts[0]);
        } catch (IllegalArgumentException exception) {
            throw new IllegalArgumentException(
                    "Invalid image filename.");
        }

        DeleteObjectRequest request = DeleteObjectRequest.builder()
                .bucket(bucketName)
                .key(fileName)
                .build();

        s3Client.deleteObject(request);
    }
}
