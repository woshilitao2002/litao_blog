package com.litao.controller;

import com.google.code.kaptcha.impl.DefaultKaptcha;

import com.litao.Result;
import com.litao.utils.IpUtils;
import com.litao.utils.RedisUtils;
import lombok.extern.slf4j.Slf4j;

import org.springframework.beans.factory.annotation.Autowired;

import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;


import javax.imageio.ImageIO;
import jakarta.servlet.http.HttpServletRequest;
import java.awt.image.BufferedImage;
import java.io.ByteArrayOutputStream;
import java.io.IOException;
import java.util.Base64;
import java.util.UUID;
import java.util.concurrent.TimeUnit;

@RestController
@RequestMapping("/captcha")
@Slf4j
public class CaptchaController {
    @Autowired
    private RedisUtils redisUtils;
        @Autowired
    private DefaultKaptcha kaptcha;
    @GetMapping("/img")
    public Result captcha(HttpServletRequest request) throws IOException {

        String uuid= IpUtils.getClientIP(request);
        //生成文字验证码
        String text = kaptcha.createText();
        //生成文字对应图形验证码
        BufferedImage image = kaptcha.createImage(text);


        redisUtils.setForValue(uuid,text,5, TimeUnit.MINUTES);
        //创建一个字节数组输出流
        ByteArrayOutputStream outputStream = new ByteArrayOutputStream();
        //将image设置为jpg格式图形写入到一个内存字节数组输出流中

        try
        {
            ImageIO.write(image, "jpg", outputStream);
        }
        catch (IOException e)
        {
            return Result.error(e.getMessage());
        }
        //创建一个BASE64的字符串

        //将ByteArrayOutputStream中的数据转成字节数组然后通过Base64.getEncoder().encodeToString转成base64字符串
        String base64 = Base64.getEncoder().encodeToString(outputStream.toByteArray());
        log.info("文本验证码:{}，图形验证码{}", text, base64);

        return Result.sccuess().put("uuid",uuid).put("base64",base64);
    }
}
