package com.example.ql_chi_tieu.cau_hinh;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Configuration;
import org.springframework.web.servlet.config.annotation.ResourceHandlerRegistry;
import org.springframework.web.servlet.config.annotation.WebMvcConfigurer;

import java.nio.file.Paths;

@Configuration
public class CauHinhWebMvc implements WebMvcConfigurer {

    @Value("${app.upload.dir:uploads}")
    private String thuMucTaiLen;

    @Override
    public void addResourceHandlers(ResourceHandlerRegistry registry) {
        String duongDan = Paths.get(thuMucTaiLen).toAbsolutePath().toUri().toString();
        registry.addResourceHandler("/uploads/**")
                .addResourceLocations(duongDan);
    }
}
