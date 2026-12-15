package com.msc.halisaha.common.config;

import com.msc.halisaha.common.security.PaketModulKontrol;
import lombok.RequiredArgsConstructor;
import org.springframework.context.annotation.Configuration;
import org.springframework.web.servlet.config.annotation.InterceptorRegistry;
import org.springframework.web.servlet.config.annotation.WebMvcConfigurer;

@Configuration
@RequiredArgsConstructor
public class WebMvcConfig implements WebMvcConfigurer {

    private final PaketModulKontrol paketModulKontrol;

    @Override
    public void addInterceptors(InterceptorRegistry registry) {
        registry.addInterceptor(paketModulKontrol).addPathPatterns("/api/**");
    }
}
