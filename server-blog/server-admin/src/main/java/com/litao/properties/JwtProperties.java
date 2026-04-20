package com.litao.properties;

import lombok.Data;
import org.springframework.boot.context.properties.ConfigurationProperties;
import org.springframework.stereotype.Component;

@Data
@Component
@ConfigurationProperties("litao.jwt")
public class JwtProperties {
    private String adminSecretKey;

    private String adminTokenName;
}
