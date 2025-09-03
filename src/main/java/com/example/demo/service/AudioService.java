package com.example.demo.service;

import com.azure.storage.blob.BlobClient;
import com.azure.storage.blob.BlobContainerClient;
import com.azure.storage.blob.BlobServiceClient;
import com.azure.storage.blob.sas.BlobSasPermission;
import com.azure.storage.blob.sas.BlobServiceSasSignatureValues;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;
import java.time.OffsetDateTime;
import java.time.format.DateTimeFormatter;

@Service
public class AudioService {

    private final BlobServiceClient blobServiceClient;
    private final String containerName;

    public AudioService(BlobServiceClient blobServiceClient,
                        @Value("${azure.storage.container-name}") String containerName) {
        this.blobServiceClient = blobServiceClient;
        this.containerName = containerName;
    }

    public String getAudioFileUrl(String audioId) {
        BlobContainerClient containerClient = blobServiceClient.getBlobContainerClient(containerName);
        String blobName = audioId + ".wav";  // 파일명 규칙
        BlobClient blobClient = containerClient.getBlobClient(blobName);

        if (!blobClient.exists()) {
            throw new RuntimeException("File not found in Blob Storage");
        }

        // SAS URL 생성 (1시간 유효)
        BlobSasPermission permission = new BlobSasPermission().setReadPermission(true);
        BlobServiceSasSignatureValues values = new BlobServiceSasSignatureValues(
                OffsetDateTime.now().plusHours(1),
                permission
        );

        String sasToken = blobClient.generateSas(values);
        return blobClient.getBlobUrl() + "?" + sasToken;
    }

    public boolean audioFileExists(String audioId) {
        BlobContainerClient containerClient = blobServiceClient.getBlobContainerClient(containerName);
        String blobName = audioId + ".wav";
        BlobClient blobClient = containerClient.getBlobClient(blobName);
        return blobClient.exists();
    }

    public String getCurrentTimestamp() {
        return LocalDateTime.now().format(DateTimeFormatter.ISO_LOCAL_DATE_TIME);
    }
}
