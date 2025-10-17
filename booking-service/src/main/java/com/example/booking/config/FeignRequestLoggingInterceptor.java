package com.example.booking.config;

import feign.RequestInterceptor;
import feign.RequestTemplate;
import lombok.extern.slf4j.Slf4j;

// Кастомный логгер для Feign
@Slf4j
class FeignRequestLoggingInterceptor implements RequestInterceptor {

    @Override
    public void apply(RequestTemplate template) {
        if (log.isDebugEnabled()) {
            log.debug("Feign Request: {} {}", template.method(), template.url());
            log.debug("Headers: {}", template.headers());
            if (template.body() != null) {
                log.debug("Request body: {}", new String(template.body()));
            }
        }
    }
}