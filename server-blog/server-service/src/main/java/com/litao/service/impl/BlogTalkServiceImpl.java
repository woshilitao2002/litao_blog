package com.litao.service.impl;


import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.litao.context.BaseContext;
import com.litao.dto.BlogTalkDto;
import com.litao.entity.BlogTalk;
import com.litao.entity.BlogTalkPhoto;
import com.litao.mapper.BlogTalkMapper;
import com.litao.mapper.BlogTalkPhotoMapper;
import com.litao.service.BlogTalkService;
import com.litao.vo.BlogTalkVo;
import org.springframework.beans.BeanUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.*;
import java.util.stream.Collectors;

/**
 * 说说Service实现类
 */
@Service
public class BlogTalkServiceImpl extends ServiceImpl<BlogTalkMapper, BlogTalk> implements BlogTalkService {

    @Autowired
    private BlogTalkPhotoMapper blogTalkPhotoMapper;

    @Override
    @Transactional
    public boolean publishTalk(BlogTalkDto blogTalkDto) {
        // 创建说说
        BlogTalk blogTalk = new BlogTalk();
        BeanUtils.copyProperties(blogTalkDto, blogTalk);
        blogTalk.setUserId(BaseContext.getUserId());
        blogTalk.setIsTop(2); // 默认不置顶
        blogTalk.setLikeTimes(0);
        blogTalk.setCreatedTime(LocalDateTime.now());
        blogTalk.setUpdatedTime(LocalDateTime.now());

        boolean saveResult = save(blogTalk);
        if (!saveResult) {
            return false;
        }

        // 保存图片
        if (blogTalkDto.getPhotoUrls() != null && !blogTalkDto.getPhotoUrls().isEmpty()) {
            List<BlogTalkPhoto> photos = blogTalkDto.getPhotoUrls().stream().map(url -> {
                BlogTalkPhoto photo = new BlogTalkPhoto();
                photo.setTalkId(blogTalk.getId());
                photo.setUrl(url);
                photo.setCreatedTime(LocalDateTime.now());
                photo.setUpdatedTime(LocalDateTime.now());
                return photo;
            }).collect(Collectors.toList());
            blogTalkPhotoMapper.insertBatch(photos);
        }

        return true;
    }

    @Override
    public Page<BlogTalkVo> getTalkList(Page<BlogTalk> page, Integer status) {
        QueryWrapper<BlogTalk> qw = new QueryWrapper<>();
        if (status != null) qw.eq("status", status);
        qw.orderByDesc("is_top").orderByDesc("created_time");
        Page<BlogTalk> resultPage = baseMapper.selectPage(page, qw);
        List<BlogTalk> talks = resultPage.getRecords();

        // 批量查询所有关联图片（1次SQL替代N次）
        List<Integer> ids = talks.stream().map(BlogTalk::getId).collect(Collectors.toList());
        final Map<Integer, List<String>> photoMap;
        if (!ids.isEmpty()) {
            photoMap = blogTalkPhotoMapper.selectList(
                new QueryWrapper<BlogTalkPhoto>().in("talk_id", ids))
                .stream().collect(Collectors.groupingBy(
                    BlogTalkPhoto::getTalkId,
                    Collectors.mapping(BlogTalkPhoto::getUrl, Collectors.toList())));
        } else {
            photoMap = Collections.emptyMap();
        }

        List<BlogTalkVo> vos = talks.stream().map(t -> {
            BlogTalkVo vo = new BlogTalkVo();
            BeanUtils.copyProperties(t, vo);
            List<String> urls = photoMap.get(t.getId());
            if (urls != null && !urls.isEmpty()) vo.setPhotoUrls(urls);
            return vo;
        }).collect(Collectors.toList());

        Page<BlogTalkVo> voPage = new Page<>();
        voPage.setRecords(vos);
        voPage.setTotal(resultPage.getTotal());
        voPage.setCurrent(resultPage.getCurrent());
        voPage.setSize(resultPage.getSize());
        return voPage;
    }

    @Override
    public boolean updateTalkStatus(Integer id, Integer status) {
        BlogTalk blogTalk = new BlogTalk();
        blogTalk.setId(id);
        blogTalk.setStatus(status);
        blogTalk.setUpdatedTime(LocalDateTime.now());
        return updateById(blogTalk);
    }

    @Override
    public boolean updateTopStatus(Integer id, Integer isTop) {
        BlogTalk blogTalk = new BlogTalk();
        blogTalk.setId(id);
        blogTalk.setIsTop(isTop);
        blogTalk.setUpdatedTime(LocalDateTime.now());
        return updateById(blogTalk);
    }

    @Override
    @Transactional
    public boolean deleteTalk(Integer id) {
        // 删除关联的图片
        QueryWrapper<BlogTalkPhoto> photoQueryWrapper = new QueryWrapper<>();
        photoQueryWrapper.eq("talk_id", id);
        blogTalkPhotoMapper.delete(photoQueryWrapper);

        // 删除说说
        return removeById(id);
    }
    
    @Override
    @Transactional
    public boolean updateTalk(Integer id, BlogTalkDto blogTalkDto) {
        // 更新说说基本信息
        BlogTalk blogTalk = new BlogTalk();
        blogTalk.setId(id);
        blogTalk.setContent(blogTalkDto.getContent());
        blogTalk.setStatus(blogTalkDto.getStatus());
        blogTalk.setUpdatedTime(LocalDateTime.now());

        boolean updateResult = updateById(blogTalk);
        if (!updateResult) {
            return false;
        }

        // 删除旧的图片关联
        QueryWrapper<BlogTalkPhoto> photoQueryWrapper = new QueryWrapper<>();
        photoQueryWrapper.eq("talk_id", id);
        blogTalkPhotoMapper.delete(photoQueryWrapper);

        // 保存新的图片
        if (blogTalkDto.getPhotoUrls() != null && !blogTalkDto.getPhotoUrls().isEmpty()) {
            List<BlogTalkPhoto> photos = blogTalkDto.getPhotoUrls().stream().map(url -> {
                BlogTalkPhoto photo = new BlogTalkPhoto();
                photo.setTalkId(id);
                photo.setUrl(url);
                photo.setCreatedTime(LocalDateTime.now());
                photo.setUpdatedTime(LocalDateTime.now());
                return photo;
            }).collect(Collectors.toList());
            blogTalkPhotoMapper.insertBatch(photos);
        }

        return true;
    }
    
    @Override
    public BlogTalkVo getTalkDetail(Integer id) {
        // 查询说说信息
        BlogTalk blogTalk = getById(id);
        if (blogTalk == null) {
            return null;
        }

        // 转换为VO
        BlogTalkVo blogTalkVo = new BlogTalkVo();
        BeanUtils.copyProperties(blogTalk, blogTalkVo);

        // 查询关联的图片
        QueryWrapper<BlogTalkPhoto> photoQueryWrapper = new QueryWrapper<>();
        photoQueryWrapper.eq("talk_id", id);
        List<BlogTalkPhoto> photos = blogTalkPhotoMapper.selectList(photoQueryWrapper);

        if (photos != null && !photos.isEmpty()) {
            List<String> photoUrls = photos.stream()
                    .map(BlogTalkPhoto::getUrl)
                    .collect(Collectors.toList());
            blogTalkVo.setPhotoUrls(photoUrls);
        }

        return blogTalkVo;
    }
}