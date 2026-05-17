package com.shortener.config;

import org.springframework.context.annotation.Configuration;
import org.springframework.web.servlet.config.annotation.ResourceHandlerRegistry;
import org.springframework.web.servlet.config.annotation.WebMvcConfigurer;

import java.nio.file.Paths;

@Configuration
public class WebConfig implements WebMvcConfigurer {

    @Override
    public void addResourceHandlers(
            ResourceHandlerRegistry registry
    ) {

        String path = Paths.get(
                "qr-codes"
        ).toFile().getAbsolutePath();

        registry
                .addResourceHandler("/qr-codes/**")
                .addResourceLocations(
                        "file:" + path + "/"
                );
    }
}