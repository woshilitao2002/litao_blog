package com.litao.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.litao.dto.PhotoAlbumDto;
import com.litao.entity.BlogPhoto;
import com.litao.entity.BlogPhotoAlbum;
import com.litao.mapper.BlogPhotoAlbumMapper;
import com.litao.mapper.BlogPhotoMapper;
import com.litao.service.PhotoAlbumService;
import com.litao.utils.MinioUtil;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.BeanUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.multipart.MultipartFile;

import java.util.Date;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

@Service
@Slf4j
public class PhotoAlbumServiceImpl implements PhotoAlbumService {
    
    @Autowired
    private BlogPhotoAlbumMapper photoAlbumMapper;
    
    @Autowired
    private BlogPhotoMapper photoMapper;
    
    @Autowired
    private MinioUtil minioUtil;
    
    @Override
    public IPage<Map<String, Object>> getAlbumList(Page<BlogPhotoAlbum> page, String keyword) {
        log.info("获取相册列表: keyword={}, pageNum={}, pageSize={}", 
                keyword, page.getCurrent(), page.getSize());
        
        // 使用LambdaQueryWrapper提高类型安全性和可读性
        LambdaQueryWrapper<BlogPhotoAlbum> queryWrapper = new LambdaQueryWrapper<>();
        
        // 添加搜索条件
        if (keyword != null && !keyword.trim().isEmpty()) {
            queryWrapper.like(BlogPhotoAlbum::getAlbumName, keyword);
        }
        
        // 按创建时间倒序
        queryWrapper.orderByDesc(BlogPhotoAlbum::getCreatedTime);
        
        // 执行分页查询
        IPage<BlogPhotoAlbum> albumPage = photoAlbumMapper.selectPage(page, queryWrapper);
        
        // 获取所有相册ID，使用自定义SQL批量查询照片数量，提高效率
        List<Integer> albumIds = albumPage.getRecords().stream()
                .map(BlogPhotoAlbum::getId)
                .collect(Collectors.toList());
        
        // 使用Map存储每个相册的照片数量
        Map<Integer, Long> photoCountMap = new HashMap<>();
        if (!albumIds.isEmpty()) {
            // 使用自定义SQL查询相册下的照片数量，减少数据库交互
            List<Map<String, Object>> photoCountList = photoMapper.countByAlbumIds(albumIds);
            
            // 确保正确处理类型转换
            for (Map<String, Object> item : photoCountList) {
                Object albumIdObj = item.get("albumId");
                Object photoCountObj = item.get("photoCount");
                
                if (albumIdObj != null && photoCountObj != null) {
                    Integer albumId = albumIdObj instanceof Integer ? 
                            (Integer) albumIdObj : Integer.parseInt(albumIdObj.toString());
                    Long photoCount = photoCountObj instanceof Long ? 
                            (Long) photoCountObj : Long.parseLong(photoCountObj.toString());
                    
                    photoCountMap.put(albumId, photoCount);
                }
            }
        }
        
        // 处理每本相册的数据，添加照片数量
        List<Map<String, Object>> records = albumPage.getRecords().stream().map(album -> {
            Map<String, Object> albumMap = new HashMap<>();
            albumMap.put("id", album.getId());
            albumMap.put("name", album.getAlbumName());
            albumMap.put("description", album.getDescription());
            albumMap.put("cover", album.getAlbumCover());
            albumMap.put("createTime", album.getCreatedTime());
            albumMap.put("updateTime", album.getUpdateTime());
            
            // 从Map中获取照片数量，如果没有则为0
            Long photoCount = photoCountMap.get(album.getId());
            albumMap.put("photoCount", photoCount != null ? photoCount : 0L);
            
            return albumMap;
        }).collect(Collectors.toList());
        
        // 创建一个新的Page对象来保存结果
        Page<Map<String, Object>> resultPage = new Page<>(albumPage.getCurrent(), albumPage.getSize(), albumPage.getTotal());
        resultPage.setRecords(records);
        
        return resultPage;
    }
    
    @Override
    @Transactional(rollbackFor = Exception.class)
    public boolean createAlbum(PhotoAlbumDto photoAlbumDto) {
        log.info("创建相册: {}", photoAlbumDto);
        
        if (photoAlbumDto == null) {
            return false;
        }
        
        // 创建相册实体，使用BeanUtils简化属性拷贝
        BlogPhotoAlbum album = new BlogPhotoAlbum();
        album.setAlbumName(photoAlbumDto.getAlbumName());
        album.setDescription(photoAlbumDto.getDescription());
        album.setCreatedTime(new Date());
        album.setUpdateTime(new Date());
        
        // 上传封面
        if (photoAlbumDto.getCover() instanceof MultipartFile) {
            MultipartFile file = (MultipartFile) photoAlbumDto.getCover();
            Map<String, String> uploadResult = minioUtil.uploadFile(file);
            if (uploadResult != null && uploadResult.containsKey("url")) {
                album.setAlbumCover(uploadResult.get("url"));
            }
        }
        
        // 保存相册，使用MyBatis-Plus的insert方法
        int result = photoAlbumMapper.insert(album);
        return result > 0;
    }
    
    @Override
    @Transactional(rollbackFor = Exception.class)
    public boolean updateAlbum(PhotoAlbumDto photoAlbumDto) {
        log.info("更新相册: {}", photoAlbumDto);
        
        if (photoAlbumDto == null || photoAlbumDto.getId() == null) {
            return false;
        }
        
        // 使用MyBatis-Plus的selectById方法查询原相册信息
        BlogPhotoAlbum album = photoAlbumMapper.selectById(photoAlbumDto.getId());
        if (album == null) {
            return false;
        }
        
        // 如果有新封面，则上传
        if (photoAlbumDto.getCover() instanceof MultipartFile) {
            MultipartFile file = (MultipartFile) photoAlbumDto.getCover();
            Map<String, String> uploadResult = minioUtil.uploadFile(file);
            if (uploadResult != null && uploadResult.containsKey("url")) {
                album.setAlbumCover(uploadResult.get("url"));
            }
        }
        
        // 更新相册信息
        album.setAlbumName(photoAlbumDto.getAlbumName());
        album.setDescription(photoAlbumDto.getDescription());
        album.setUpdateTime(new Date());
        
        // 使用MyBatis-Plus的updateById方法更新
        int result = photoAlbumMapper.updateById(album);
        return result > 0;
    }
    
    @Override
    @Transactional(rollbackFor = Exception.class)
    public boolean deleteAlbum(Integer id) {
        log.info("删除相册: id={}", id);
        
        if (id == null) {
            return false;
        }
        
        // 使用MyBatis-Plus的selectById方法查询相册是否存在
        BlogPhotoAlbum album = photoAlbumMapper.selectById(id);
        if (album == null) {
            return false;
        }
        
        // 使用LambdaQueryWrapper删除相册下的所有照片
        LambdaQueryWrapper<BlogPhoto> photoQueryWrapper = new LambdaQueryWrapper<>();
        photoQueryWrapper.eq(BlogPhoto::getAlbumId, id);
        photoMapper.delete(photoQueryWrapper);
        
        // 使用MyBatis-Plus的deleteById方法删除相册
        int result = photoAlbumMapper.deleteById(id);
        return result > 0;
    }
    
    @Override
    public Map<String, Object> getAlbumDetail(Integer id) {
        log.info("获取相册详情: id={}", id);
        
        if (id == null) {
            return null;
        }
        
        // 使用MyBatis-Plus的selectById方法查询相册信息
        BlogPhotoAlbum album = photoAlbumMapper.selectById(id);
        if (album == null) {
            return null;
        }
        
        // 构建返回数据
        Map<String, Object> result = new HashMap<>();
        result.put("id", album.getId());
        result.put("albumName", album.getAlbumName());
        result.put("name", album.getAlbumName()); // 添加name字段，保持与列表一致
        result.put("description", album.getDescription());
        result.put("albumCover", album.getAlbumCover());
        result.put("cover", album.getAlbumCover()); // 添加cover字段，保持与列表一致
        result.put("createTime", album.getCreatedTime());
        result.put("updateTime", album.getUpdateTime());
        
        // 使用LambdaQueryWrapper查询该相册下的照片数量
        LambdaQueryWrapper<BlogPhoto> photoQueryWrapper = new LambdaQueryWrapper<>();
        photoQueryWrapper.eq(BlogPhoto::getAlbumId, album.getId());
        photoQueryWrapper.eq(BlogPhoto::getStatus, 1); // 只统计正常状态的照片
        long photoCount = photoMapper.selectCount(photoQueryWrapper);
        result.put("photoCount", photoCount);
        
        // 可以在这里添加更多相册详情信息，如可见性等
        // result.put("visibility", album.getVisibility());
        
        return result;
    }
    
    @Override
    public boolean isAlbumNameExists(String albumName, Integer excludeId) {
        log.info("检查相册名是否已存在: albumName={}, excludeId={}", albumName, excludeId);
        
        if (albumName == null || albumName.trim().isEmpty()) {
            return false;
        }
        
        // 使用LambdaQueryWrapper查询相同名称的相册
        LambdaQueryWrapper<BlogPhotoAlbum> queryWrapper = new LambdaQueryWrapper<>();
        queryWrapper.eq(BlogPhotoAlbum::getAlbumName, albumName.trim());
        
        // 如果是编辑模式，排除当前编辑的相册
        if (excludeId != null) {
            queryWrapper.ne(BlogPhotoAlbum::getId, excludeId);
        }
        
        // 执行查询
        Integer count = photoAlbumMapper.selectCount(queryWrapper);
        
        return count > 0;
    }
}