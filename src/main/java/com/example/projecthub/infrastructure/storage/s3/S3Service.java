package com.example.projecthub.infrastructure.storage.s3;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import org.springframework.web.multipart.MultipartFile;
import software.amazon.awssdk.core.ResponseInputStream;
import software.amazon.awssdk.core.sync.RequestBody;
import software.amazon.awssdk.services.s3.S3Client;
import software.amazon.awssdk.services.s3.model.*;
import software.amazon.awssdk.services.s3.presigner.S3Presigner;
import software.amazon.awssdk.services.s3.presigner.model.GetObjectPresignRequest;

import java.io.IOException;
import java.io.InputStream;
import java.net.URL;
import java.time.Duration;
import java.time.LocalDate;
import java.util.UUID;

@Service
public class S3Service {

    private S3Client s3Client;
    private final String bucketName;

    public S3Service(S3Client s3Client, @Value("${app.s3.bucket}") String bucketName) {
        this.s3Client = s3Client;
        this.bucketName = bucketName;
    }

    public String buildObjectKey(Long taskId, String fileName) {
        String date = LocalDate.now().toString();
        String uuid = UUID.randomUUID().toString();
        String cleanFileName = fileName.replaceAll(" ", "_");

        return "tasks/" + taskId + "/attachments/" + date + "/" + uuid + "_" + cleanFileName;
    }

    public String uploadFile(Long taskId, MultipartFile file) throws IOException {
        String fileName = file.getOriginalFilename();
        String key = buildObjectKey(taskId, fileName);

        PutObjectRequest putObjectRequest = PutObjectRequest.builder()
                .bucket(bucketName)
                .key(key)
                .contentType(file.getContentType())
                .build();

        s3Client.putObject(putObjectRequest, RequestBody.fromInputStream(file.getInputStream(), file.getSize()));

        return key;
    }

    public String generatePresignedDownloadUrl(String key, String filename, int minutes) {
        try (S3Presigner presigner = S3Presigner.create()) {
            GetObjectRequest getObjectRequest = GetObjectRequest.builder()
                    .bucket(bucketName)
                    .key(key)
                    .responseContentDisposition("attachment; filename=\"" + filename + "\"")
                    .build();

            GetObjectPresignRequest getObjectPresignRequest = GetObjectPresignRequest.builder()
                    .signatureDuration(Duration.ofMinutes(minutes))
                    .getObjectRequest(getObjectRequest)
                    .build();

            URL presignURL = presigner.presignGetObject(getObjectPresignRequest).url();

            return presignURL.toString();
        }
    }

    public InputStream downloadFile(String key) {
        if (key == null) {
            throw new IllegalArgumentException("key is null");
        }
        GetObjectRequest getObjectRequest = GetObjectRequest.builder()
                .bucket(bucketName)
                .key(key)
                .build();

        ResponseInputStream<GetObjectResponse> responseInputStream = s3Client.getObject(getObjectRequest);
        return responseInputStream;
    }

    public void deleteFile(String key) {
        if (key == null) {
            throw new IllegalArgumentException("key is null");
        }

        DeleteObjectRequest deleteObjectRequest = DeleteObjectRequest.builder()
                .bucket(bucketName)
                .key(key)
                .build();

        s3Client.deleteObject(deleteObjectRequest);
    }

    public boolean exists(String key) {
        if (key == null) {
            throw new IllegalArgumentException("key is null");
        }

        try {
            HeadObjectRequest headObjectRequest = HeadObjectRequest.builder()
                    .bucket(bucketName)
                    .key(key)
                    .build();

            s3Client.headObject(headObjectRequest);
            return true;
        } catch (S3Exception e) {
            if (e.statusCode() == 404) {
                return false;
            }

            throw e;
        }
    }
}
