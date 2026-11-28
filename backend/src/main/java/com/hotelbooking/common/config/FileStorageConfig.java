package com.hotelbooking.common.config;

import java.nio.file.Paths;

import org.springframework.context.annotation.Configuration;
import org.springframework.web.servlet.config.annotation.ResourceHandlerRegistry;
import org.springframework.web.servlet.config.annotation.WebMvcConfigurer;

@Configuration
public class FileStorageConfig implements WebMvcConfigurer {

    @Override
    public void addResourceHandlers(ResourceHandlerRegistry registry) {
        String qrCodeLocation = Paths.get("uploads", "qrcodes")
                .toAbsolutePath()
                .normalize()
                .toUri()
                .toString();

        String imagesLocation = Paths.get("uploads", "images")
                .toAbsolutePath()
                .normalize()
                .toUri()
                .toString();

        registry.addResourceHandler("/uploads/qrcodes/**")
                .addResourceLocations(qrCodeLocation);

        registry.addResourceHandler("/uploads/images/**", "/upload/images/**")
                .addResourceLocations(imagesLocation);
    }
}
