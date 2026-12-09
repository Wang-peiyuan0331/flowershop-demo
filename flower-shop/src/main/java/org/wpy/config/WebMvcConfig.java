package org.wpy.config;

import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Configuration;
import org.springframework.web.servlet.config.annotation.ResourceHandlerRegistry;
import org.springframework.web.servlet.config.annotation.WebMvcConfigurer;

import java.nio.file.Path;
import java.nio.file.Paths;

/**
 * 静态资源映射：把本地上传目录暴露成 /upload/** 可访问的图片地址
 * 注意 context-path 是 /api，所以最终地址是 /api/upload/xxx.jpg
 */
@Slf4j
@Configuration
public class WebMvcConfig implements WebMvcConfigurer {

    @Value("${app.upload.dir:./uploads}")
    private String uploadDir;

    @Override
    public void addResourceHandlers(ResourceHandlerRegistry registry) {
        Path root = Paths.get(uploadDir).toAbsolutePath().normalize();
        // 目录型资源位置必须以 / 结尾，否则拼接子路径时会丢失最后一段
        String location = root.toUri().toString();
        if (!location.endsWith("/")) {
            location = location + "/";
        }
        log.info("静态资源映射：/upload/** -> {}", location);
        registry.addResourceHandler("/upload/**")
                .addResourceLocations(location)
                .setCachePeriod(3600);
    }
}
