package com.example.booking.config;

import com.example.booking.exception.ResourceNotFoundException;
import feign.FeignException;
import feign.Logger;
import feign.RequestInterceptor;
import feign.codec.ErrorDecoder;
import lombok.extern.slf4j.Slf4j;
import org.springframework.cloud.openfeign.EnableFeignClients;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.security.core.context.SecurityContextHolder;

@Configuration
@EnableFeignClients(basePackages = "com.example.booking.client")
public class FeignConfig {

    @Bean
    Logger.Level feignLoggerLevel() {
        return Logger.Level.FULL; // Логируем все: заголовки, тело, метаданные
    }

    @Bean
    public FeignRequestLoggingInterceptor feignRequestLoggingInterceptor() {
        return new FeignRequestLoggingInterceptor();
    }

    @Bean
    public RequestInterceptor requestInterceptor() {
        return requestTemplate -> {
            try {
                String authHeader = SecurityContextHolder.getContext().getAuthentication().getCredentials().toString();
                if (authHeader != null && !authHeader.isEmpty()) {
                    requestTemplate.header("Authorization", authHeader);
                }
            } catch (Exception e) {
                // Игнорируем ошибки, если пользователь не аутентифицирован
            }
        };
    }

    @Bean
    public ErrorDecoder errorDecoder() {
        return (methodKey, response) -> {
            if (response.status() == 404) {
                return new ResourceNotFoundException("Resource not found");
            }
            return FeignException.errorStatus(methodKey, response);
        };
    }
}