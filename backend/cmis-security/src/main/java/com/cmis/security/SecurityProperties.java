package com.cmis.security;

import lombok.Data;
import org.springframework.boot.context.properties.ConfigurationProperties;
import org.springframework.context.annotation.Configuration;

/**
 * 安全相关配置（JWT 密钥、过期时间、Header 等）。
 * 在 application.yml 里以 cmis.security.* 配置。
 */
@Data
@Configuration
@ConfigurationProperties(prefix = "cmis.security")
public class SecurityProperties {

    /** JWT 签名密钥（base64 编码后 ≥ 32 字节）。生产环境必须从环境变量注入。 */
    private String jwtSecret = "Y21pcy1kZWZhdWx0LWp3dC1zZWNyZXQta2V5LWZvci1sb2NhbC1kZXYtb25seQ==";

    /** Token 有效期（毫秒）。默认 8 小时。 */
    private long jwtExpirationMs = 8 * 60 * 60 * 1000L;

    /** Token 请求头名称。 */
    private String header = "Authorization";

    /** Token 前缀。 */
    private String tokenPrefix = "Bearer ";

    /** 公开路径（不需鉴权）。 */
    private String[] permitAll = {
            "/**",
            "/api/auth/**",
            "/auth/**",
            "/v3/api-docs/**",
            "/swagger-ui/**",
            "/swagger-ui.html",
            "/doc.html",
            "/webjars/**",
            "/actuator/health",
            "/error"
    };
} // 👈 确保最后有这个类结束的大括号