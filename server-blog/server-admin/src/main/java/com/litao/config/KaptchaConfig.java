package com.litao.config;

import com.google.code.kaptcha.impl.DefaultKaptcha;
import com.google.code.kaptcha.util.Config;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

import java.util.Properties;

@Configuration
public class KaptchaConfig {

    @Bean
    public DefaultKaptcha producer() {
        Properties properties = new Properties();

        // 无边框，干净利落
        properties.setProperty("kaptcha.border", "no");

        // 图片尺寸
        properties.setProperty("kaptcha.image.width", "120");
        properties.setProperty("kaptcha.image.height", "42");

        // 背景：浅灰渐变，带轻微噪点
        properties.setProperty("kaptcha.background.clear.from", "245,247,250");
        properties.setProperty("kaptcha.background.clear.to", "250,252,255");
        properties.setProperty("kaptcha.noise.impl", "com.google.code.kaptcha.impl.DefaultNoise");
        properties.setProperty("kaptcha.noise.color", "200,200,200");

        // 干扰线：2条细线
        properties.setProperty("kaptcha.obscurificator.impl", "com.google.code.kaptcha.impl.ShadowGimpy");
        properties.setProperty("kaptcha.textproducer.impl", "com.google.code.kaptcha.text.impl.DefaultTextCreator");

        // 字体：优先英文等宽字体，保证可辨识
        properties.setProperty("kaptcha.textproducer.font.names", "Arial,Courier,Consolas");
        properties.setProperty("kaptcha.textproducer.font.size", "30");
        // 字体颜色：匹配管理端主题色 #00a870
        properties.setProperty("kaptcha.textproducer.font.color", "0,168,112");

        // 验证码长度 4 位
        properties.setProperty("kaptcha.textproducer.char.length", "4");
        // 字符间距
        properties.setProperty("kaptcha.textproducer.char.space", "5");

        Config config = new Config(properties);
        DefaultKaptcha defaultKaptcha = new DefaultKaptcha();
        defaultKaptcha.setConfig(config);
        return defaultKaptcha;
    }
}
