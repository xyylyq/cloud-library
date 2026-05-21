package com.liuyuqi.cloudlibrary.manager;

import com.liuyuqi.cloudlibrary.config.MinioConfig;
import io.minio.BucketExistsArgs;
import io.minio.GetObjectArgs;
import io.minio.GetObjectResponse;
import io.minio.MakeBucketArgs;
import io.minio.MinioClient;
import io.minio.PutObjectArgs;
import io.minio.RemoveObjectArgs;
import org.springframework.stereotype.Component;

import javax.annotation.Resource;
import java.io.File;
import java.io.FileInputStream;

@Component
public class MinioManager {

    @Resource
    private MinioConfig minioConfig;

    @Resource
    private MinioClient minioClient;

    public void putObject(String key, File file) throws Exception {
        ensureBucket();
        String objectName = normalizeKey(key);
        try (FileInputStream inputStream = new FileInputStream(file)) {
            minioClient.putObject(PutObjectArgs.builder()
                    .bucket(minioConfig.getBucket())
                    .object(objectName)
                    .stream(inputStream, file.length(), -1)
                    .contentType("application/octet-stream")
                    .build());
        }
    }

    public GetObjectResponse getObject(String key) throws Exception {
        return minioClient.getObject(GetObjectArgs.builder()
                .bucket(minioConfig.getBucket())
                .object(normalizeKey(key))
                .build());
    }

    public void deleteObject(String key) {
        try {
            minioClient.removeObject(RemoveObjectArgs.builder()
                    .bucket(minioConfig.getBucket())
                    .object(normalizeKey(key))
                    .build());
        } catch (Exception e) {
            throw new RuntimeException("delete MinIO object failed: " + key, e);
        }
    }

    public String buildObjectUrl(String key) {
        String host = minioConfig.getHost();
        if (host.endsWith("/")) {
            host = host.substring(0, host.length() - 1);
        }
        return host + "/" + normalizeKey(key);
    }

    private void ensureBucket() throws Exception {
        boolean exists = minioClient.bucketExists(BucketExistsArgs.builder()
                .bucket(minioConfig.getBucket())
                .build());
        if (!exists) {
            minioClient.makeBucket(MakeBucketArgs.builder()
                    .bucket(minioConfig.getBucket())
                    .build());
        }
    }

    private String normalizeKey(String key) {
        if (key == null) {
            return "";
        }
        String host = minioConfig.getHost();
        if (host != null && key.startsWith(host)) {
            key = key.substring(host.length());
        }
        while (key.startsWith("/")) {
            key = key.substring(1);
        }
        return key;
    }
}
