package com.BookMyDoc.BookMyDoc.config;

import org.springframework.context.annotation.Configuration;
import org.springframework.web.servlet.config.annotation.ResourceHandlerRegistry;
import org.springframework.web.servlet.config.annotation.WebMvcConfigurer;

@Configuration
public class MvcConfig implements WebMvcConfigurer {

    @Override
    public void addResourceHandlers(ResourceHandlerRegistry registry) {
        // Serve files from C:/BookMyDoc/uploads when accessing /uploads/** in the browser
        registry.addResourceHandler("/uploads/**")
                .addResourceLocations("file:///C:/BookMyDoc/uploads/");
    }
}
