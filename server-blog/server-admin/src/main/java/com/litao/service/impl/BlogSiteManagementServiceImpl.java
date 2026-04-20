package com.litao.service.impl;

import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.litao.entity.BlogConfig;
import com.litao.mapper.BlogSiteManagementMapper;
import com.litao.service.BlogSiteManagementService;
import org.springframework.stereotype.Service;

@Service
public class BlogSiteManagementServiceImpl extends ServiceImpl<BlogSiteManagementMapper, BlogConfig> implements BlogSiteManagementService  {

}
