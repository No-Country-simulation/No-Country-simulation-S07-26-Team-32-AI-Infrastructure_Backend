package com.benchmark.ai.infrastructure.config;

import org.springframework.context.annotation.Configuration;
import org.springframework.web.servlet.config.annotation.ResourceHandlerRegistry;
import org.springframework.web.servlet.config.annotation.WebMvcConfigurer;

import java.io.File;

@Configuration
public class WebConfig implements WebMvcConfigurer {

    public void addResourceHandlers(ResourceHandlerRegistry registry) {
       new File("pdfs").mkdirs();

       registry.addResourceHandler("/pdfs/**")
               .addResourceLocations("file:pdfs/");
    }

}
