package com.litao.controller.web;

import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.litao.Result;
import com.litao.controller.BlogTalkController;
import com.litao.entity.BlogTalk;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

@RestController
public class BlogWebTalkController extends BaseWebController {
    @Autowired
    private BlogTalkController blogTalkController;
    @GetMapping("/talk/list")
    public Result getTalkList(
            @RequestParam(required = false) Integer pageNum,
            @RequestParam(required = false) Integer pageSize
    ) {
        Page<BlogTalk> page = new Page<>(pageNum, pageSize);

        return blogTalkController.getTalkList(page,1);
    }
}
