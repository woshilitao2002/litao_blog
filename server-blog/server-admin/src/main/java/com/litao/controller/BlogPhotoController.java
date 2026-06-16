package com.litao.controller;

import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;
import com.litao.Result;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;
import com.litao.dto.PhotoDto;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;
import com.litao.entity.BlogPhoto;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;
import com.litao.service.BlogPhotoService;
import lombok.extern.slf4j.Slf4j;
import cn.dev33.satoken.annotation.SaCheckRole;
import org.springframework.beans.factory.annotation.Autowired;

import java.util.HashMap;
import java.util.List;
import java.util.Map;

/**
 * 照片管理控制器
 */
@RestController
@SaCheckRole("admin")
@RequestMapping("/photos")
@Slf4j
public class BlogPhotoController {
    
    @Autowired
    private BlogPhotoService photoService;
    
    /**
     * 分页查询照片列表
     */
    @GetMapping("/list")
    public Result getPhotoList(
            @RequestParam Integer albumId,
            @RequestParam(defaultValue = "1") Integer page,
            @RequestParam(defaultValue = "20") Integer size) {
        
        log.info("获取照片列表参数: albumId={}, page={}, size={}", albumId, page, size);
        
        if (albumId == null) {
            return Result.error("相册ID不能为空");
        }
        
        // 创建分页对象
        Page<BlogPhoto> pageParam = new Page<>(page, size);
        
        // 调用服务获取分页数据
        IPage<BlogPhoto> photoPage = photoService.getPhotoList(pageParam, albumId);
        
        // 直接返回分页结果
        Map<String, Object> result = new HashMap<>();
        result.put("total", photoPage.getTotal());
        result.put("records", photoPage.getRecords());
        
        return Result.sccuess("查询成功", result);
    }
    
    /**
     * 上传照片
     */
    @PostMapping("/upload")
    public Result uploadPhotos(PhotoDto photoDto) {
        log.info("上传照片: albumId={}, filesCount={}", 
                photoDto.getAlbumId(), 
                photoDto.getFiles() != null ? photoDto.getFiles().size() : 0);
        
        if (photoDto.getAlbumId() == null) {
            return Result.error("相册ID不能为空");
        }
        
        if (photoDto.getFiles() == null || photoDto.getFiles().isEmpty()) {
            return Result.error("请选择要上传的照片");
        }
        
        // 检查文件类型和大小
        for (MultipartFile file : photoDto.getFiles()) {
            if (file == null || file.isEmpty()) {
                return Result.error("上传文件不能为空");
            }
            
            // 检查文件类型
            String contentType = file.getContentType();
            if (contentType == null || (!contentType.equals("image/jpeg") && !contentType.equals("image/png"))) {
                return Result.error("照片只能是 JPG 或 PNG 格式");
            }
            
            // 检查文件大小
            if (file.getSize() / 1024 / 1024 > 5) {
                return Result.error("照片大小不能超过 5MB");
            }
        }
        
        boolean result = photoService.uploadPhotos(photoDto);
        
        if (result) {
            return Result.sccuess("上传成功");
        } else {
            return Result.error("上传失败");
        }
    }
    
    /**
     * 删除照片（移至回收站）
     */
    @DeleteMapping("/delete/{id}")
    public Result deletePhoto(@PathVariable Integer id) {
        log.info("删除照片: id={}", id);
        
        if (id == null) {
            return Result.error("照片ID不能为空");
        }
        
        boolean result = photoService.deletePhoto(id);
        
        if (result) {
            return Result.sccuess("删除成功，照片已移至回收站");
        } else {
            return Result.error("删除失败");
        }
    }
    
    /**
     * 恢复照片
     */
    @PutMapping("/restore/{id}")
    public Result restorePhoto(@PathVariable Integer id) {
        log.info("恢复照片: id={}", id);
        
        if (id == null) {
            return Result.error("照片ID不能为空");
        }
        
        boolean result = photoService.restorePhoto(id);
        
        if (result) {
            return Result.sccuess("恢复成功");
        } else {
            return Result.error("恢复失败");
        }
    }
    
    /**
     * 彻底删除照片
     */
    @DeleteMapping("/permanentlyDelete/{id}")
    public Result permanentlyDeletePhoto(@PathVariable Integer id) {
        log.info("彻底删除照片: id={}", id);
        
        if (id == null) {
            return Result.error("照片ID不能为空");
        }
        
        boolean result = photoService.permanentlyDeletePhoto(id);
        
        if (result) {
            return Result.sccuess("删除成功");
        } else {
            return Result.error("删除失败");
        }
    }
    
    /**
     * 获取回收站照片列表
     */
    @GetMapping("/trash/list")
    public Result getTrashList(
            @RequestParam(defaultValue = "1") Integer page,
            @RequestParam(defaultValue = "20") Integer size) {
        
        log.info("获取回收站照片列表: page={}, size={}", page, size);
        
        // 创建分页对象
        Page<BlogPhoto> pageParam = new Page<>(page, size);
        
        // 调用服务获取分页数据
        IPage<BlogPhoto> photoPage = photoService.getTrashList(pageParam);
        
        // 直接返回分页结果
        Map<String, Object> result = new HashMap<>();
        result.put("total", photoPage.getTotal());
        result.put("records", photoPage.getRecords());
        
        return Result.sccuess("查询成功", result);
    }
    
    /**
     * 批量删除照片（移至回收站）
     */
    @PostMapping("/batchDelete")
    public Result batchDeletePhotos(@RequestBody List<Integer> ids) {
        log.info("批量删除照片: ids={}", ids);
        
        if (ids == null || ids.isEmpty()) {
            return Result.error("请选择要删除的照片");
        }
        
        boolean result = photoService.batchDeletePhotos(ids);
        
        if (result) {
            return Result.sccuess("批量删除成功，照片已移至回收站");
        } else {
            return Result.error("批量删除失败");
        }
    }
    
    /**
     * 清空回收站
     */
    @DeleteMapping("/trash/empty")
    public Result emptyTrash() {
        log.info("清空回收站");
        
        boolean result = photoService.emptyTrash();
        
        if (result) {
            return Result.sccuess("清空回收站成功");
        } else {
            return Result.error("清空回收站失败");
        }
    }
}