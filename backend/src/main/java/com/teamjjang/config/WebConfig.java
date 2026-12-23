package com.teamjjang.config;

import com.teamjjang.auth.LoginInterceptor;
import java.util.Arrays;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Configuration;
import org.springframework.web.servlet.config.annotation.CorsRegistry;
import org.springframework.web.servlet.config.annotation.InterceptorRegistry;
import org.springframework.web.servlet.config.annotation.WebMvcConfigurer;

@Configuration
public class WebConfig implements WebMvcConfigurer {
    private final String[] origins;
    private final LoginInterceptor login;
    public WebConfig(@Value("${app.cors.allowed-origins}") String origins, LoginInterceptor login) {
        this.login = login;
        this.origins = Arrays.stream(origins.split(",")).map(origin -> origin.trim().replaceAll("/+$", ""))
                .filter(origin -> !origin.isEmpty()).toArray(String[]::new);
    }
    @Override
    public void addCorsMappings(CorsRegistry registry) {
        registry.addMapping("/api/**").allowedOrigins(origins)
                .allowedMethods("GET", "POST", "PATCH", "DELETE", "OPTIONS")
                .allowedHeaders("Content-Type", "Authorization").maxAge(3600);
    }
    @Override
    public void addInterceptors(InterceptorRegistry registry) {
        registry.addInterceptor(login).addPathPatterns("/api/**").excludePathPatterns("/api/auth/signup", "/api/auth/login");
    }
}
