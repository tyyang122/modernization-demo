package com.cathaybank.account.config;

import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.web.servlet.config.annotation.CorsRegistry;
import org.springframework.web.servlet.config.annotation.WebMvcConfigurer;

/**
 * CORS 配置類別
 * 
 * 配置跨來源資源共用（CORS）策略，允許前端應用程式從不同來源存取 API。
 * 此配置適用於開發環境，生產環境應該限制允許的來源。
 */
@Configuration
public class CorsConfig {
    
    /**
     * 配置 CORS 映射
     * 
     * 允許所有來源、所有 HTTP 方法和所有標頭的跨來源請求。
     * 
     * @return WebMvcConfigurer 實例
     */
    @Bean
    public WebMvcConfigurer corsConfigurer() {
        return new WebMvcConfigurer() {
            @Override
            public void addCorsMappings(CorsRegistry registry) {
                registry.addMapping("/**")
                        .allowedOrigins("*")           // 允許所有來源
                        .allowedMethods("*")           // 允許所有 HTTP 方法
                        .allowedHeaders("*");          // 允許所有標頭
            }
        };
    }
}

// Made with Bob