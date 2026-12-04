package me.feseis.fish.auth.config;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;

import lombok.RequiredArgsConstructor;
import me.feseis.fish.auth.config.interceptor.InternalTokenInterceptor;
import me.feseis.fish.auth.config.properties.AuthProperties;
import org.springframework.context.annotation.Configuration;
import org.springframework.web.servlet.config.annotation.InterceptorRegistry;
import org.springframework.web.servlet.config.annotation.ResourceHandlerRegistry;
import org.springframework.web.servlet.config.annotation.WebMvcConfigurer;

/**
 * 头像静态访问：/auth/avatar/** 映射到本地上传目录；内部接口统一校验共享令牌。
 */
@Configuration
@RequiredArgsConstructor
public class WebConfig implements WebMvcConfigurer {

    private final AuthProperties properties;
    private final InternalTokenInterceptor internalTokenInterceptor;

    @Override
    public void addResourceHandlers(ResourceHandlerRegistry registry) {
        Path dir = Paths.get(properties.avatar().dir()).toAbsolutePath().normalize();
        try {
            Files.createDirectories(dir);
        } catch (IOException e) {
            throw new IllegalStateException("头像目录创建失败：" + dir, e);
        }
        registry.addResourceHandler("/auth/avatar/**")
                .addResourceLocations(dir.toUri().toString())
                .setCachePeriod(3600);
    }

    @Override
    public void addInterceptors(InterceptorRegistry registry) {
        registry.addInterceptor(internalTokenInterceptor)
                .addPathPatterns("/auth/internal/**");
    }
}
