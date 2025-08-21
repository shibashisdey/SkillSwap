package com.example.demo.service;

import com.example.demo.model.User;
import com.example.demo.exception.InvalidOperationException;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import org.springframework.web.multipart.MultipartFile;

import java.io.File;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.nio.file.StandardCopyOption;

@Service
public class FileStorageService {

    @Value("${file.upload-dir}")
    private String uploadDir;

    public String storeFile(MultipartFile file, Long userId) {
        // This method stores files to the local file system. For production, consider cloud storage solutions like AWS S3 or Google Cloud Storage.
        if (file.isEmpty()) {
            throw new InvalidOperationException("Cannot upload empty file.");
        }

        try {
            // Ensure directory exists
            new File(uploadDir).mkdirs();

            // Generate unique file name
            String fileName = userId + "_" + System.currentTimeMillis() + "_" + file.getOriginalFilename();
            Path filePath = Paths.get(uploadDir + fileName);

            // Save file to disk
            Files.copy(file.getInputStream(), filePath, StandardCopyOption.REPLACE_EXISTING);

            return fileName;

        } catch (IOException e) {
            throw new RuntimeException("Failed to store file: " + e.getMessage(), e);
        }
    }

    // Placeholder for cloud storage integration
    public String storeFileToCloud(MultipartFile file, Long userId) {
        // In a real application, this is where you would integrate with AWS S3, Google Cloud Storage, etc.
        // Example:
        // String cloudUrl = s3Client.putObject(bucketName, fileName, file.getInputStream(), metadata);
        // return cloudUrl;
        throw new UnsupportedOperationException("Cloud storage not implemented for this demo.");
    }
}