package com.litao.service.impl;

import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.litao.entity.BlogLink;
import com.litao.mapper.BlogLinkMapper;
import com.litao.service.BlogLinkService;
import org.springframework.stereotype.Service;

@Service
public class BlogLinkServiceImpl extends ServiceImpl<BlogLinkMapper, BlogLink> implements BlogLinkService {
}
