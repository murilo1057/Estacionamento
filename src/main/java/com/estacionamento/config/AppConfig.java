package com.estacionamento.config;

import org.springframework.boot.web.servlet.FilterRegistrationBean;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.web.servlet.config.annotation.ResourceHandlerRegistry;
import org.springframework.web.servlet.config.annotation.WebMvcConfigurer;

import java.nio.file.Paths;
import java.time.Clock;
import java.time.ZoneId;

@Configuration
public class AppConfig implements WebMvcConfigurer {

    @Bean
    public Clock clock(EstacionamentoProperties props) {
        return Clock.system(ZoneId.of(props.fuso()));
    }

    /** Protege apenas /api/*. A página do ticket continua pública. */
    @Bean
    public FilterRegistrationBean<ApiKeyFilter> apiKeyFilter(EstacionamentoProperties props) {
        FilterRegistrationBean<ApiKeyFilter> registro =
                new FilterRegistrationBean<>(new ApiKeyFilter(props.apiKey()));
        registro.addUrlPatterns("/api/*");
        return registro;
    }

    @Override
    public void addResourceHandlers(ResourceHandlerRegistry registry) {
        String uploadPath = Paths.get("uploads").toAbsolutePath().toUri().toString();
        registry.addResourceHandler("/uploads/**")
                .addResourceLocations(uploadPath);
    }
}