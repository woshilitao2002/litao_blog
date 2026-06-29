package com.litao.service.impl;

import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.litao.entity.BlogMessage;
import com.litao.mapper.BlogMessageMapper;
import com.litao.service.BlogMessageService;
import org.springframework.stereotype.Service;

@Service
public class BlogMessageServiceImpl extends ServiceImpl<BlogMessageMapper, BlogMessage> implements BlogMessageService {
}
