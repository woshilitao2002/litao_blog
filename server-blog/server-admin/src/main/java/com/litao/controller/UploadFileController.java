package com.litao.controller;

import com.litao.Result;
import com.litao.utils.MinioUtil;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.multipart.MultipartFile;
import org.springframework.web.multipart.MultipartException;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/upload")
public class UploadFileController {
    private static final Logger logger = LoggerFactory.getLogger(UploadFileController.class);
    
    @Autowired
    private MinioUtil minioUtil;
    
    @RequestMapping("/img")
    public Result uploadImg(@RequestParam("file") MultipartFile[] files) {
        logger.info("接收到文件上传请求，文件数量：{}", files != null ? files.length : 0);
            
        // 参数校验
        if (files == null || files.length == 0) {
            logger.warn("文件上传失败：未选择任何文件");
            return Result.error("请选择要上传的文件");
        }
            
        try {
            // 单文件上传的兼容处理
            if (files.length == 1) {
                return handleSingleFileUpload(files[0]);
            }
                
            // 多文件上传处理
            return handleMultiFileUpload(files);
        } catch (MultipartException e) {
            logger.error("文件上传异常：文件解析失败", e);
            return Result.error("文件上传失败：文件解析错误，请检查文件格式");
        } catch (Exception e) {
            logger.error("文件上传系统异常", e);
            return Result.error("系统内部错误，请稍后重试");
        }
    }
        
    /**
     * 上传图片（可指定最大大小）
     * @param file 上传的文件
     * @param maxSize 最大文件大小（单位：MB），默认为 5MB
     * @return 上传结果
     */
    @RequestMapping("/image")
    public Result uploadImage(@RequestParam("file") MultipartFile file,
                              @RequestParam(value = "maxSize", defaultValue = "5") Integer maxSize) {
        logger.info("接收到图片上传请求，文件名：{}, 最大大小限制：{}MB", 
                    file.getOriginalFilename(), maxSize);
            
        // 参数校验
        if (file == null || file.isEmpty()) {
            logger.warn("图片上传失败：文件为空");
            return Result.error("请选择要上传的图片");
        }
            
        // 验证 maxSize 参数
        if (maxSize <= 0 || maxSize > 20) {
            logger.warn("图片上传参数错误：maxSize 超出范围，值：{}", maxSize);
            return Result.error("最大大小限制必须在 1-20MB 之间");
        }
            
        try {
            // 验证文件大小和类型
            if (!validateImageFile(file, maxSize)) {
                return Result.error("图片验证失败，请检查图片大小和格式");
            }
                
            Map<String, String> resultMap = minioUtil.uploadFile(file);
            if (resultMap == null || !resultMap.containsKey("url")) {
                logger.error("图片上传失败：Minio 处理异常，返回结果为空或不包含 URL");
                return Result.error("上传失败，文件处理异常");
            }
                
            // 返回与前端 customUpload 方法兼容的格式
            Map<String, String> responseData = new HashMap<>();
            String filePath = resultMap.get("url");
            responseData.put("filePath", filePath);
            responseData.put("fileName", file.getOriginalFilename());
            responseData.put("fileSize", String.valueOf(file.getSize()));
            responseData.put("fileType", file.getContentType());
                
            logger.info("图片上传成功，文件名：{}, 存储路径：{}, 大小：{}KB", 
                        file.getOriginalFilename(), filePath, file.getSize() / 1024);
            return Result.sccuess("图片上传成功", responseData);
        } catch (Exception e) {
            logger.error("图片上传失败，文件名：{}", file.getOriginalFilename(), e);
            return Result.error("上传失败：" + e.getMessage());
        }
    }
    
    /**
     * 处理单文件上传
     */
    public Result handleSingleFileUpload(MultipartFile file) {
        logger.info("处理单文件上传，文件名: {}", file.getOriginalFilename());
        
        if (file.isEmpty()) {
            logger.warn("单文件上传失败：文件为空");
            return Result.error("上传失败，文件为空");
        }
        
        // 验证文件大小和类型
        if (!validateFile(file)) {
            return Result.error("文件验证失败，请检查文件大小和格式");
        }
        
        try {
            Map<String, String> resultMap = minioUtil.uploadFile(file);
            if (resultMap == null || !resultMap.containsKey("url")) {
                logger.error("单文件上传失败：Minio处理异常，返回结果为空或不包含URL");
                return Result.error("上传失败，文件处理异常");
            }
            
            // 返回与前端customUpload方法兼容的格式
            Map<String, String> responseData = new HashMap<>();
            String filePath = resultMap.get("url");
            responseData.put("filePath", filePath);
            
            logger.info("单文件上传成功，文件名: {}，存储路径: {}", file.getOriginalFilename(), filePath);
            return Result.sccuess("上传成功", responseData);
        } catch (Exception e) {
            logger.error("单文件上传失败，文件名: {}", file.getOriginalFilename(), e);
            return Result.error("上传失败：" + e.getMessage());
        }
    }
    
    /**
     * 处理多文件上传
     */
    private Result handleMultiFileUpload(MultipartFile[] files) {
        logger.info("开始处理多文件上传，总文件数: {}", files.length);
        
        List<String> filePaths = new ArrayList<>();
        List<String> failedFiles = new ArrayList<>();
        List<Map<String, String>> fileDetails = new ArrayList<>();
        
        for (MultipartFile file : files) {
            String originalFilename = file.getOriginalFilename();
            logger.info("正在处理文件: {}", originalFilename);
            
            if (file.isEmpty()) {
                logger.warn("文件处理失败，文件名: {}，原因: 空文件", originalFilename);
                failedFiles.add("空文件");
                continue;
            }
            
            // 验证文件大小和类型
            if (!validateFile(file)) {
                logger.warn("文件验证失败，文件名: {}", originalFilename);
                failedFiles.add(originalFilename + "(文件格式或大小不允许)");
                continue;
            }
            
            try {
                Map<String, String> resultMap = minioUtil.uploadFile(file);
                if (resultMap != null && resultMap.containsKey("url")) {
                    String filePath = resultMap.get("url");
                    filePaths.add(filePath);
                    
                    // 添加文件详情信息
                    Map<String, String> fileDetail = new HashMap<>();
                    fileDetail.put("fileName", originalFilename);
                    fileDetail.put("filePath", filePath);
                    fileDetail.put("fileSize", String.valueOf(file.getSize()));
                    fileDetail.put("fileType", file.getContentType());
                    fileDetails.add(fileDetail);
                    
                    logger.info("文件上传成功，文件名: {}，存储路径: {}", originalFilename, filePath);
                } else {
                    logger.error("文件上传失败，文件名: {}，原因: Minio处理异常", originalFilename);
                    failedFiles.add(originalFilename);
                }
            } catch (Exception e) {
                logger.error("文件上传异常，文件名: {}", originalFilename, e);
                failedFiles.add(originalFilename + "(错误: " + e.getMessage() + ")");
            }
        }
        
        // 构建统一的响应格式
        Map<String, Object> responseData = new HashMap<>();
        responseData.put("filePaths", filePaths);
        responseData.put("fileDetails", fileDetails);
        responseData.put("successCount", filePaths.size());
        responseData.put("totalCount", files.length);
        
        // 保持兼容性：如果只有一个文件成功，同时提供filePath字段
        if (filePaths.size() == 1) {
            responseData.put("filePath", filePaths.get(0));
        }
        
        logger.info("多文件上传处理完成，成功: {}个，失败: {}个", filePaths.size(), failedFiles.size());
        
        if (!failedFiles.isEmpty()) {
            responseData.put("failedFiles", failedFiles);
            responseData.put("failedCount", failedFiles.size());
            
            if (filePaths.isEmpty()) {
                logger.warn("多文件上传全部失败");
                return Result.error("所有文件上传失败", responseData);
            } else {
                logger.info("多文件上传部分成功");
                return Result.sccuess("部分文件上传成功", responseData);
            }
        }
        
        logger.info("多文件上传全部成功");
        return Result.sccuess("全部文件上传成功", responseData);
    }
    
    /**
     * 验证文件大小和类型
     */
    private boolean validateFile(MultipartFile file) {
        try {
            // 验证文件大小（例如：限制10MB）
            long maxSize = 10 * 1024 * 1024;
            if (file.getSize() > maxSize) {
                logger.warn("文件大小超过限制，文件名: {}，大小: {}，限制: {}", 
                            file.getOriginalFilename(), file.getSize(), maxSize);
                return false;
            }
            
            // 验证文件类型
            String contentType = file.getContentType();
            String originalFilename = file.getOriginalFilename();
            
            if (contentType == null) {
                // 根据文件扩展名判断
                if (originalFilename != null) {
                    String extension = originalFilename.substring(originalFilename.lastIndexOf('.') + 1).toLowerCase();
                    String[] allowedExtensions = {"jpg", "jpeg", "png", "gif", "webp", "bmp"};
                    boolean allowed = false;
                    for (String ext : allowedExtensions) {
                        if (ext.equals(extension)) {
                            allowed = true;
                            break;
                        }
                    }
                    if (!allowed) {
                        logger.warn("不支持的文件类型(扩展名)，文件名: {}", originalFilename);
                        return false;
                    }
                }
            } else {
                // 根据MIME类型判断
                String[] allowedTypes = {"image/jpeg", "image/png", "image/gif", "image/webp", "image/bmp"};
                boolean allowed = false;
                for (String type : allowedTypes) {
                    if (type.equals(contentType)) {
                        allowed = true;
                        break;
                    }
                }
                if (!allowed) {
                    logger.warn("不支持的文件类型(MIME)，文件名: {}，类型: {}", 
                                originalFilename, contentType);
                    return false;
                }
            }
            
            return true;
        } catch (Exception e) {
            logger.error("文件验证异常", e);
            return false;
        }
    }
    
    /**
     * 验证图片文件（可指定最大大小）
     * @param file 上传的文件
     * @param maxSizeMB 最大文件大小（单位：MB）
     * @return 验证结果
     */
    private boolean validateImageFile(MultipartFile file, int maxSizeMB) {
        try {
            // 验证文件大小
            long maxSizeBytes = maxSizeMB * 1024 * 1024;
            if (file.getSize() > maxSizeBytes) {
                logger.warn("图片大小超过限制，文件名：{}，大小：{}KB，限制：{}MB", 
                            file.getOriginalFilename(), file.getSize() / 1024, maxSizeMB);
                return false;
            }
            
            // 验证文件类型 - 必须是图片
            String contentType = file.getContentType();
            String originalFilename = file.getOriginalFilename();
            
            if (contentType == null) {
                // 根据文件扩展名判断
                if (originalFilename != null) {
                    String extension = originalFilename.substring(originalFilename.lastIndexOf('.') + 1).toLowerCase();
                    String[] allowedExtensions = {"jpg", "jpeg", "png", "gif", "webp", "bmp", "svg"};
                    boolean allowed = false;
                    for (String ext : allowedExtensions) {
                        if (ext.equals(extension)) {
                            allowed = true;
                            break;
                        }
                    }
                    if (!allowed) {
                        logger.warn("不支持的图片类型 (扩展名)，文件名：{}，扩展名：{}", 
                                    originalFilename, extension);
                        return false;
                    }
                }
            } else {
                // 根据 MIME 类型判断 - 只允许 image/* 类型
                if (!contentType.startsWith("image/")) {
                    logger.warn("非图片文件类型，文件名：{}，类型：{}", 
                                originalFilename, contentType);
                    return false;
                }
                
                // 进一步验证具体的图片类型
                String[] allowedTypes = {
                    "image/jpeg", "image/png", "image/gif", 
                    "image/webp", "image/bmp", "image/svg+xml"
                };
                boolean allowed = false;
                for (String type : allowedTypes) {
                    if (type.equals(contentType)) {
                        allowed = true;
                        break;
                    }
                }
                if (!allowed) {
                    logger.warn("不支持的图片格式 (MIME)，文件名：{}，类型：{}", 
                                originalFilename, contentType);
                    return false;
                }
            }
            
            return true;
        } catch (Exception e) {
            logger.error("图片验证异常", e);
            return false;
        }
    }
}