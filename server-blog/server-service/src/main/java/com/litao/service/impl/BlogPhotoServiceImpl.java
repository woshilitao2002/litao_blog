package com.litao.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.conditions.update.UpdateWrapper;
import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.litao.dto.PhotoDto;
import com.litao.entity.BlogPhoto;
import com.litao.mapper.BlogPhotoMapper;
import com.litao.service.BlogPhotoService;
import com.litao.utils.MinioUtil;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.multipart.MultipartFile;

import java.util.ArrayList;
import java.util.Date;
import java.util.List;
import java.util.Map;

/**
 * 照片Service实现类
 */
@Service
@Slf4j
public class BlogPhotoServiceImpl implements BlogPhotoService {

    @Autowired
    private BlogPhotoMapper photoMapper;

    @Autowired
    private MinioUtil minioUtil;

    @Value("${minio.bucket-name}")
    private String defaultBucketName;

    @Override
    public IPage<BlogPhoto> getPhotoList(Page<BlogPhoto> page, Integer albumId) {
        log.info("获取照片列表: albumId={}, pageNum={}, pageSize={}", albumId, page.getCurrent(), page.getSize());

        // 使用LambdaQueryWrapper提高类型安全性和可读性
        LambdaQueryWrapper<BlogPhoto> queryWrapper = new LambdaQueryWrapper<>();

        // 添加相册ID条件
        if (albumId != null) {
            queryWrapper.eq(BlogPhoto::getAlbumId, albumId);
        }

        // 只查询正常状态的照片
        queryWrapper.eq(BlogPhoto::getStatus, 1);

        // 按创建时间倒序
        queryWrapper.orderByDesc(BlogPhoto::getCreatedTime);

        // 执行分页查询
        return photoMapper.selectPage(page, queryWrapper);
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public boolean uploadPhotos(PhotoDto photoDto) {
        log.info("上传照片: albumId={}, filesCount={}",
                photoDto.getAlbumId(),
                photoDto.getFiles() != null ? photoDto.getFiles().size() : 0);

        // 存储已上传的MinIO文件路径，用于事务回滚时清理
        List<String> uploadedFilePaths = new ArrayList<>();

        try {
            if (photoDto.getAlbumId() == null) {
                log.error("上传照片失败: 相册ID为空");
                return false;
            }

            if (photoDto.getFiles() == null || photoDto.getFiles().isEmpty()) {
                log.error("上传照片失败: 文件列表为空");
                return false;
            }

            List<BlogPhoto> photoList = new ArrayList<>();

            for (MultipartFile file : photoDto.getFiles()) {
                try {
                    if (file.isEmpty()) {
                        log.warn("跳过空文件");
                        continue;
                    }

                    String originalFilename = file.getOriginalFilename();
                    if (originalFilename == null || originalFilename.isEmpty()) {
                        log.warn("跳过无文件名的文件");
                        continue;
                    }

                    // 获取文件扩展名
                    String fileExtension = getFileExtension(originalFilename);

                    // 上传文件到MinIO
                    Map<String, String> uploadResult = minioUtil.uploadFile(file);

                    if (uploadResult == null || !uploadResult.containsKey("url")) {
                        log.error("上传文件失败: {}", originalFilename);
                        throw new RuntimeException("文件上传到MinIO失败: " + originalFilename);
                    }

                    String fileUrl = uploadResult.get("url");
                    // 构建可用于删除的文件路径，格式为"bucketName/fileName"
                    String bucketName = defaultBucketName;
                    String fileName = uploadResult.get("fileName");
                    if (fileName != null) {
                        String deletePath = String.format("%s/%s", bucketName, fileName);
                        uploadedFilePaths.add(deletePath);
                    }

                    // 创建照片对象
                    BlogPhoto photo = new BlogPhoto();
                    photo.setAlbumId(photoDto.getAlbumId());
                    photo.setUrl(fileUrl);
                    photo.setStatus(1); // 正常状态
                    photo.setCreatedTime(new Date());
                    photo.setUpdateTime(new Date());

                    photoList.add(photo);
                    log.info("成功处理文件: {}, 大小: {}KB", originalFilename, file.getSize() / 1024);

                } catch (Exception e) {
                    log.error("处理文件失败: {}", file.getOriginalFilename(), e);
                    // 抛出异常触发事务回滚
                    throw new RuntimeException("文件处理失败: " + file.getOriginalFilename(), e);
                }
            }

            if (photoList.isEmpty()) {
                log.warn("没有有效的照片文件需要保存");
                return true;
            }

            // 批量插入数据库
            boolean result = photoMapper.insertBatch(photoList) > 0;
            if (!result) {
                log.error("批量插入照片记录失败");
                throw new RuntimeException("数据库插入失败");
            }

            log.info("照片上传成功, 共{}张", photoList.size());
            return true;
        } catch (Exception e) {
            log.error("上传照片失败", e);
            // 清理已上传的文件
            cleanupUploadedFiles(uploadedFilePaths);
            throw e; // 重新抛出以触发事务回滚
        }
    }

    /**
     * 获取文件扩展名
     */
    private String getFileExtension(String filename) {
        if (filename != null && filename.contains(".")) {
            return filename.substring(filename.lastIndexOf(".") + 1).toLowerCase();
        }
        return "";
    }

    /**
     * 清理已上传的文件
     */
    private void cleanupUploadedFiles(List<String> filePaths) {
        if (filePaths == null || filePaths.isEmpty()) {
            return;
        }

        log.info("开始清理已上传的文件，数量: {}", filePaths.size());

        for (String filePath : filePaths) {
            try {
                minioUtil.delete(filePath);
                log.info("成功删除文件: {}", filePath);
            } catch (Exception e) {
                log.error("删除文件失败: {}", filePath, e);
                // 记录错误但继续处理其他文件
            }
        }
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public boolean deletePhoto(Integer id) {
        log.info("删除照片: id={}", id);

        if (id == null) {
            return false;
        }

        // 先查询照片信息
        BlogPhoto photo = photoMapper.selectById(id);
        if (photo == null) {
            log.error("照片不存在: id={}", id);
            return false;
        }

        // 将照片状态改为回收站状态（status=2），而不是真正删除
        photo.setStatus(2);
        photo.setUpdateTime(new Date());

        return photoMapper.updateById(photo) > 0;
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public boolean restorePhoto(Integer id) {
        log.info("恢复照片: id={}", id);

        if (id == null) {
            return false;
        }

        // 先查询照片信息
        BlogPhoto photo = photoMapper.selectById(id);
        if (photo == null) {
            log.error("照片不存在: id={}", id);
            return false;
        }

        // 将照片状态改为正常状态（status=1）
        photo.setStatus(1);
        photo.setUpdateTime(new Date());

        return photoMapper.updateById(photo) > 0;
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public boolean permanentlyDeletePhoto(Integer id) {
        log.info("彻底删除照片: id={}", id);

        if (id == null) {
            return false;
        }

        // 先查询照片信息
        BlogPhoto photo = photoMapper.selectById(id);
        if (photo == null) {
            log.error("照片不存在: id={}", id);
            return false;
        }

        // 删除MinIO中的文件
        try {
            minioUtil.delete(photo.getUrl());
        } catch (Exception e) {
            log.error("删除MinIO文件失败: {}", photo.getUrl(), e);
            // 文件删除失败不影响数据库删除，后续可由清理任务处理
        }

        // 删除数据库记录
        return photoMapper.deleteById(id) > 0;
    }

    @Override
    public IPage<BlogPhoto> getTrashList(Page<BlogPhoto> page) {
        log.info("获取回收站照片列表: pageNum={}, pageSize={}",
                page.getCurrent(), page.getSize());

        // 使用LambdaQueryWrapper提高类型安全性和可读性
        LambdaQueryWrapper<BlogPhoto> queryWrapper = new LambdaQueryWrapper<>();

        // 只查询回收站状态的照片
        queryWrapper.eq(BlogPhoto::getStatus, 2);

        // 按更新时间倒序（删除时间）
        queryWrapper.orderByDesc(BlogPhoto::getUpdateTime);

        // 执行分页查询
        return photoMapper.selectPage(page, queryWrapper);
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public boolean emptyTrash() {
        log.info("清空回收站");

        try {
            // 查询所有回收站中的照片
            LambdaQueryWrapper<BlogPhoto> queryWrapper = new LambdaQueryWrapper<>();
            queryWrapper.eq(BlogPhoto::getStatus, 2);
            List<BlogPhoto> trashPhotos = photoMapper.selectList(queryWrapper);

            if (trashPhotos.isEmpty()) {
                return true;
            }

            // 删除MinIO中的所有文件
            for (BlogPhoto photo : trashPhotos) {
                try {
                    minioUtil.delete(photo.getUrl());
                } catch (Exception e) {
                    log.error("删除MinIO文件失败: {}", photo.getUrl(), e);
                    // 文件删除失败不影响数据库删除，后续可由清理任务处理
                }
            }

            // 删除所有回收站中的照片
            LambdaQueryWrapper<BlogPhoto> deleteWrapper = new LambdaQueryWrapper<>();
            deleteWrapper.eq(BlogPhoto::getStatus, 2);

            return photoMapper.delete(deleteWrapper) > 0;
        } catch (Exception e) {
            log.error("清空回收站失败", e);
            return false;
        }
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public boolean batchDeletePhotos(List<Integer> ids) {
        log.info("批量删除照片: ids={}", ids);

        if (ids == null || ids.isEmpty()) {
            log.warn("批量删除照片失败: ID列表为空");
            return false;
        }

        try {
            // 使用MyBatis-Plus的UpdateWrapper直接更新，一步操作完成
            UpdateWrapper<BlogPhoto> updateWrapper = new UpdateWrapper<>();
            updateWrapper.in("id", ids);

            // 构建更新实体，设置状态为回收站状态(2)和更新时间
            BlogPhoto updateEntity = new BlogPhoto();
            updateEntity.setStatus(2);
            updateEntity.setUpdateTime(new Date());

            // 执行批量更新
            int affectedRows = photoMapper.update(updateEntity, updateWrapper);

            if (affectedRows == 0) {
                log.warn("未找到需要删除的照片或更新失败");
                return false;
            }

            log.info("批量删除照片成功: 共更新{}张照片", affectedRows);
            return true;
        } catch (Exception e) {
            log.error("批量删除照片失败", e);
            return false;
        }
    }

    @Override
    public long count() {
        return photoMapper.selectCount(
            new LambdaQueryWrapper<BlogPhoto>().ne(BlogPhoto::getStatus, 2));
    }
}