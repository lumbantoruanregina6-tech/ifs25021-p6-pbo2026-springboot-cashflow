package org.delcom.ifs25021springbootcashflow.framework.web;

import org.delcom.ifs25021springbootcashflow.adapter.storage.FileStorage;
import org.springframework.context.annotation.Configuration;
import org.springframework.web.servlet.config.annotation.ResourceHandlerRegistry;
import org.springframework.web.servlet.config.annotation.WebMvcConfigurer;

/** Melayani file upload (foto profil & bukti transaksi) di /uploads/**. */
@Configuration
public class UploadsWebConfig implements WebMvcConfigurer {
    private final FileStorage storage;

    public UploadsWebConfig(FileStorage storage) {
        this.storage = storage;
    }

    @Override
    public void addResourceHandlers(ResourceHandlerRegistry registry) {
        String location = storage.getUploadDir().toUri().toString();
        if (!location.endsWith("/")) location += "/";
        registry.addResourceHandler("/uploads/**").addResourceLocations(location);
    }
}
