package com.cmis;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.data.jpa.repository.config.EnableJpaAuditing;

/**
 * CMIS 后端启动入口。
 *
 * 包结构说明：
 *   com.cmis
 *     ├─ CmisApplication                ← 本类（启动类必须在父包 com.cmis 下）
 *     ├─ common / security              ← 由各模块的 @ComponentScan 自动发现
 *     └─ basicdata / system / ...
 *
 * @EnableJpaAuditing 让 BaseEntity 上的 @CreatedDate / @LastModifiedDate 生效。
 */
@SpringBootApplication
@EnableJpaAuditing
public class CmisApplication {

    public static void main(String[] args) {
        SpringApplication.run(CmisApplication.class, args);
    }
}