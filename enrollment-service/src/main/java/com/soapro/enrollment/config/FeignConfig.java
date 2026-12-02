package com.soapro.enrollment.config;

import feign.RequestInterceptor;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

@Configuration
public class FeignConfig {

    public static final String GATEWAY_AUTH_HEADER = "X-Gateway-Auth";
    public static final String GATEWAY_AUTH_TOKEN = "soapro-gateway-verified-token";

    @Bean
    public RequestInterceptor requestInterceptor() {
        return requestTemplate -> {
            if (!requestTemplate.headers().containsKey(GATEWAY_AUTH_HEADER)) {
                requestTemplate.header(GATEWAY_AUTH_HEADER, GATEWAY_AUTH_TOKEN);
            }
        };
    }
}

