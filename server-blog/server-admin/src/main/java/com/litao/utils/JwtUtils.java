package com.litao.utils;
import com.litao.properties.JwtProperties;
import io.jsonwebtoken.Claims;
import io.jsonwebtoken.ExpiredJwtException;
import io.jsonwebtoken.Jwts;
import io.jsonwebtoken.SignatureAlgorithm;
import lombok.extern.slf4j.Slf4j;


import java.nio.charset.StandardCharsets;
import java.util.Date;
import java.util.Map;
@Slf4j
public class JwtUtils {


    private static final String ACCESS_TOKEN_SECRET = "litao1";
    private  static final String REFRESH_TOKEN_SECRET = "litao2";
//    private static final long ACCESS_TOKEN_EXPIRATION = 10000; // 30分钟
//
//    private static final long REFRESH_TOKEN_EXPIRATION =  7 * 24 * 60 * 60 * 1000; // 7天
    private static final long ACCESS_TOKEN_EXPIRATION = 30 * 60 * 1000; // 30分钟（管理端）

    private static final long REFRESH_TOKEN_EXPIRATION = 7 * 24 * 60 * 60 * 1000; // 7天（管理端刷新token）

    private static final long USER_TOKEN_EXPIRATION = 30L * 24 * 60 * 60 * 1000; // 30天（用户端单token）

    // 生成 Access Token（管理端 - 短期，30分钟）
    public static String  generateAccessToken(Map<String ,Object> claims) {
        Date now = new Date();
        Date expiryDate = new Date(now.getTime() + ACCESS_TOKEN_EXPIRATION);

        return Jwts.builder()
                .setClaims(claims)
                .setIssuedAt(new Date())
                .setExpiration(expiryDate)
                .signWith(SignatureAlgorithm.HS256,ACCESS_TOKEN_SECRET.getBytes(StandardCharsets.UTF_8))
                .compact();
    }

    // 生成用户端 Token（长期，30天）
    public static String generateUserToken(Map<String ,Object> claims) {
        Date now = new Date();
        Date expiryDate = new Date(now.getTime() + USER_TOKEN_EXPIRATION);

        return Jwts.builder()
                .setClaims(claims)
                .setIssuedAt(new Date())
                .setExpiration(expiryDate)
                .signWith(SignatureAlgorithm.HS256,ACCESS_TOKEN_SECRET.getBytes(StandardCharsets.UTF_8))
                .compact();
    }
    // 生成 Refresh Token
    public static String generateRefreshToken(Map<String ,Object> claims) {
        Date now = new Date();
        Date expiryDate = new Date(now.getTime() + REFRESH_TOKEN_EXPIRATION);

        return Jwts.builder()
                .setClaims(claims)
                .setIssuedAt(new Date())
                .setExpiration(expiryDate)
                .signWith(SignatureAlgorithm.HS256,REFRESH_TOKEN_SECRET.getBytes(StandardCharsets.UTF_8))
                .compact();
    }

    // 校验Access Token
    public static Claims parseAccessToken(String token) {
        log.info("开始验证Access Token");
        try {
            Claims body = Jwts.parser()
                    .setSigningKey(ACCESS_TOKEN_SECRET.getBytes(StandardCharsets.UTF_8))
                    .parseClaimsJws(token)
                    .getBody();
            
            // 检查token是否已经过期
            if (body.getExpiration().before(new Date())) {
                log.error("Access Token已过期");
                throw new ExpiredJwtException(null, body, "Access Token已过期");
            }
            
            return body;
        } catch (ExpiredJwtException e) {
            log.error("Access Token已过期: {}", e.getMessage());
            throw e;
        } catch (Exception e) {
            log.error("Access Token验证失败: {}", e.getMessage());
            throw e;
        }
    }
    // 校验Refresh Token
    public static Claims parseRefreshToken(String token) {
        log.info("开始验证Refresh Token");
        try {
            Claims body = Jwts.parser()
                    .setSigningKey(REFRESH_TOKEN_SECRET.getBytes(StandardCharsets.UTF_8))
                    .parseClaimsJws(token)
                    .getBody();
            
            // 检查token是否已经过期
            if (body.getExpiration().before(new Date())) {
                log.error("Refresh Token已过期");
                throw new RuntimeException("Refresh Token已过期");
            }
            
            return body;
        } catch (ExpiredJwtException e) {
            log.error("Refresh Token已过期: {}", e.getMessage());
            throw e;
        } catch (Exception e) {
            log.error("Refresh Token验证失败: {}", e.getMessage());
            throw e;
        }
    }
}
