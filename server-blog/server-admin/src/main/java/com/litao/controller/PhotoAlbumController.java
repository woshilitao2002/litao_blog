package com.litao.controller;

import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;
import com.litao.Result;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;
import com.litao.annotation.Idempotent;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;
import com.litao.dto.PhotoAlbumDto;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;
import com.litao.entity.BlogPhotoAlbum;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;
import com.litao.service.PhotoAlbumService;
import lombok.extern.slf4j.Slf4j;
import cn.dev33.satoken.annotation.SaCheckRole;
import org.springframework.beans.factory.annotation.Autowired;

import java.util.HashMap;
import java.util.Map;

@RestController
@SaCheckRole("admin")
@RequestMapping("/albums")
@Slf4j
public class PhotoAlbumController {
    
    @Autowired
    private PhotoAlbumService photoAlbumService;
    
    /**
     * 分页查询相册列表
     */
    @GetMapping("/list")
    public Result getAlbumList(
            @RequestParam(required = false) String keyword,
            @RequestParam(defaultValue = "1") Integer page,
            @RequestParam(defaultValue = "10") Integer size) {
        
        log.info("获取相册列表参数: keyword={}, page={}, size={}", keyword, page, size);
        
        // 创建分页对象
        Page<BlogPhotoAlbum> pageParam = new Page<>(page, size);
        
        // 调用服务获取分页数据
        IPage<Map<String, Object>> albumPage = photoAlbumService.getAlbumList(pageParam, keyword);
        
        // 直接返回分页结果
        Map<String, Object> result = new HashMap<>();
        result.put("total", albumPage.getTotal());
        result.put("records", albumPage.getRecords());
        
        return Result.sccuess("查询成功", result);
    }
    
    /**
     * 创建相册
     */
    @PostMapping("/create")
    @Idempotent(timeout = 1)
    public Result createAlbum(@RequestParam("albumName") String albumName,
                          @RequestParam("description") String description,
                          @RequestParam("visibility") Integer visibility,
                          @RequestParam(value = "cover", required = false) MultipartFile cover) {
        log.info("创建相册: albumName={}, description={}, visibility={}", albumName, description, visibility);
        
        if (albumName == null || albumName.trim().isEmpty()) {
            return Result.error("相册名称不能为空");
        }
        
        // 检查相册名是否已存在
        if (photoAlbumService.isAlbumNameExists(albumName, null)) {
            return Result.error("相册名称已存在");
        }
        
        // 构建DTO对象
        PhotoAlbumDto photoAlbumDto = new PhotoAlbumDto();
        photoAlbumDto.setAlbumName(albumName);
        photoAlbumDto.setDescription(description);
        photoAlbumDto.setVisibility(visibility);
        photoAlbumDto.setCover(cover);
        
        boolean result = photoAlbumService.createAlbum(photoAlbumDto);
        
        if (result) {
            return Result.sccuess("创建成功");
        } else {
            return Result.error("创建失败");
        }
    }
    
    /**
     * 更新相册
     */
    @PutMapping("/update")
    @Idempotent(timeout = 1)
    public Result updateAlbum(@RequestParam("id") Integer id,
                          @RequestParam("albumName") String albumName,
                          @RequestParam("description") String description,
                          @RequestParam("visibility") Integer visibility,
                          @RequestParam(value = "cover", required = false) MultipartFile cover) {
        log.info("更新相册: id={}, albumName={}, description={}, visibility={}", id, albumName, description, visibility);
        
        if (id == null) {
            return Result.error("相册ID不能为空");
        }
        
        if (albumName == null || albumName.trim().isEmpty()) {
            return Result.error("相册名称不能为空");
        }
        
        // 检查相册名是否已存在
        if (photoAlbumService.isAlbumNameExists(albumName, null)) {
            return Result.error("相册名称已存在");
        }
        
        // 构建DTO对象
        PhotoAlbumDto photoAlbumDto = new PhotoAlbumDto();
        photoAlbumDto.setId(id);
        photoAlbumDto.setAlbumName(albumName);
        photoAlbumDto.setDescription(description);
        photoAlbumDto.setVisibility(visibility);
        photoAlbumDto.setCover(cover);
        
        boolean result = photoAlbumService.updateAlbum(photoAlbumDto);
        
        if (result) {
            return Result.sccuess("更新成功");
        } else {
            return Result.error("更新失败");
        }
    }
    
    /**
     * 删除相册
     */
    @DeleteMapping("/delete/{id}")
    public Result deleteAlbum(@PathVariable Integer id) {
        log.info("删除相册: id={}", id);
        
        if (id == null) {
            return Result.error("相册ID不能为空");
        }
        
        boolean result = photoAlbumService.deleteAlbum(id);
        
        if (result) {
            return Result.sccuess("删除成功");
        } else {
            return Result.error("删除失败");
        }
    }
    
    /**
     * 获取相册详情
     */
    @GetMapping("/detail/{id}")
    public Result getAlbumDetail(@PathVariable Integer id) {
        log.info("获取相册详情: id={}", id);
        
        if (id == null) {
            return Result.error("相册ID不能为空");
        }
        
        Object albumDetail = photoAlbumService.getAlbumDetail(id);
        
        if (albumDetail != null) {
            return Result.sccuess("查询成功", albumDetail);
        } else {
            return Result.error("相册不存在");
        }
    }
    
    /**
     * 检查相册名是否已存在
     */
    @GetMapping("/check-name")
    public Result checkAlbumNameExists(@RequestParam String albumName, 
                                   @RequestParam(required = false) Integer excludeId) {
        log.info("检查相册名是否已存在: albumName={}, excludeId={}", albumName, excludeId);
        
        if (albumName == null || albumName.trim().isEmpty()) {
            return Result.error("相册名称不能为空");
        }
        
        boolean exists = photoAlbumService.isAlbumNameExists(albumName, excludeId);
        
        return Result.sccuess("检查完成", exists);
    }
    
    /**
     * 上传相册封面
     */
    @PostMapping("/upload")
    public Result uploadCover(@RequestParam("file") org.springframework.web.multipart.MultipartFile file) {
        log.info("上传相册封面: {}", file.getOriginalFilename());
        
        if (file == null) {
            return Result.error("上传文件不能为空");
        }
        
        // 检查文件类型
        String contentType = file.getContentType();
        if (contentType == null || (!contentType.equals("image/jpeg") && !contentType.equals("image/png"))) {
            return Result.error("封面只能是 JPG 或 PNG 格式");
        }
        
        // 检查文件大小
        if (file.getSize() / 1024 / 1024 > 2) {
            return Result.error("封面大小不能超过 2MB");
        }
        
        // 这里可以直接调用MinioUtil上传，但为了保持接口一致性，建议在创建/更新相册时上传
        return Result.error("请使用创建/更新相册接口上传封面");
    }
}