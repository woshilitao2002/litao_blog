package com.litao.utils;

import com.litao.exception.MinioConnectException;
import io.minio.BucketExistsArgs;
import io.minio.MakeBucketArgs;
import io.minio.MinioClient;
import io.minio.PutObjectArgs;
import io.minio.errors.*;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;
import org.springframework.web.multipart.MultipartFile;

import java.io.IOException;
import java.net.ConnectException;
import java.security.InvalidKeyException;
import java.security.NoSuchAlgorithmException;
import java.util.HashMap;
import java.util.Map;
import java.util.UUID;

@Component
@Slf4j
public class MinioUtil {
    @Autowired
    private MinioClient minioClient;

    @Value("${minio.bucket-name}")
    private String defaultBucketName;

    /**
     * 检查MinIO服务是否可用
     */
    public boolean isMinioAvailable() {
        try {
            minioClient.listBuckets();
            return true;
        } catch (Exception e) {
            log.warn("MinIO服务连接检查失败: {}", e.getMessage());
            return false;
        }
    }

    /**
     * 简单文件上传（使用默认存储桶）
     */
    public Map<String, String> uploadFile(MultipartFile file) {
        return uploadFile(file, defaultBucketName);
    }

    public Map<String, String> uploadFile(MultipartFile file, String bucketName) {
        // 前置检查
        if (file == null || file.isEmpty()) {
            throw new RuntimeException("文件不能为空");
        }

        // 检查MinIO服务是否可用
        if (!isMinioAvailable()) {
            throw new MinioConnectException("文件服务不可用，请联系管理员");
        }

        try {
            // 检查并创建存储桶
            if (!bucketExists(bucketName)) {
                makeBucket(bucketName);
            }

            // 获取原始文件名并生成新文件名
            String originalFilename = file.getOriginalFilename();
            String fileExtension = "";
            if (originalFilename != null && originalFilename.contains(".")) {
                fileExtension = originalFilename.substring(originalFilename.lastIndexOf("."));
            }
            String fileName = UUID.randomUUID().toString() + fileExtension;

            // 上传文件
            minioClient.putObject(PutObjectArgs.builder()
                    .bucket(bucketName)
                    .object(fileName)
                    .contentType(file.getContentType())
                    .stream(file.getInputStream(), file.getSize(), -1)
                    .build());

            // 返回文件信息
            Map<String, String> resultMap = new HashMap<>();
            resultMap.put("fileName", fileName);
            resultMap.put("originalFilename", originalFilename);
            resultMap.put("url", getFileUrl(bucketName, fileName));

            log.info("文件上传成功: {}", fileName);
            return resultMap;

        } catch (Exception e) {
            log.error("文件上传失败: {}", e.getMessage());
            // 如果是连接异常，抛出特定的MinioConnectException
            if (isConnectionException(e)) {
                throw new MinioConnectException("文件服务连接失败，请联系管理员");
            }
            throw new RuntimeException("文件上传失败: " + e.getMessage(), e);
        }
    }

    /**
     * 判断是否为连接异常
     */
    private boolean isConnectionException(Exception e) {
        String message = e.getMessage().toLowerCase();
        return e instanceof ConnectException ||
                message.contains("connect") ||
                message.contains("connection") ||
                message.contains("timeout") ||
                message.contains("refused");
    }

    /**
     * 判断桶是否存在
     */
    public boolean bucketExists(String bucketName) {
        try {
            return minioClient.bucketExists(BucketExistsArgs.builder().bucket(bucketName).build());
        } catch (Exception e) {
            log.error("检查存储桶是否存在失败: {}", e.getMessage());
            throw new RuntimeException("检查存储桶失败", e);
        }
    }

    /**
     * 创建存储桶
     */
    public void makeBucket(String bucketName) {
        try {
            if (!bucketExists(bucketName)) {
                minioClient.makeBucket(MakeBucketArgs.builder().bucket(bucketName).build());
                log.info("创建存储桶成功: {}", bucketName);
            }
        } catch (Exception e) {
            log.error("创建存储桶失败: {}", e.getMessage());
            throw new RuntimeException("创建存储桶失败", e);
        }
    }

    /**
     * 获取文件访问URL（根据您的实际配置调整）
     */
    public String getFileUrl(String bucketName, String fileName) {
        // 这里需要根据您的MinIO配置返回完整的文件访问URL
        // 例如: http://your-minio-endpoint/bucketName/fileName
        return String.format("/%s/%s", bucketName, fileName);
    }
    
    /**
     * 删除文件
     */
    public void delete(String fileUrl) {
        try {
            // 从URL中提取bucketName和fileName
            String[] parts = fileUrl.split("/");
            if (parts.length < 2) {
                log.error("文件URL格式不正确: {}", fileUrl);
                return;
            }
            
            String bucketName = parts[0];
            String fileName = parts[1];
            
            // 如果URL以斜杠开头，去除第一个斜杠
            if (bucketName.isEmpty() && parts.length > 2) {
                bucketName = parts[1];
                fileName = parts[2];
            }
            
            // 如果没有指定bucketName，使用默认bucket
            if (bucketName.isEmpty()) {
                bucketName = defaultBucketName;
                fileName = parts[1];
            }
            
            minioClient.removeObject(
                io.minio.RemoveObjectArgs.builder()
                    .bucket(bucketName)
                    .object(fileName)
                    .build()
            );
            
            log.info("文件删除成功: {}/{}", bucketName, fileName);
        } catch (Exception e) {
            log.error("删除文件失败: {}", fileUrl, e);
            throw new RuntimeException("删除文件失败", e);
        }
    }
}