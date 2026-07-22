package com.geekup.concertbooking.config;

import io.swagger.v3.oas.models.OpenAPI;
import io.swagger.v3.oas.models.info.Info;
import io.swagger.v3.oas.models.servers.Server;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

import java.util.List;

@Configuration
public class OpenApiConfig {

    @Bean
    public OpenAPI concertBookingOpenAPI() {
        return new OpenAPI()
                .info(new Info()
                        .title("Concert Booking Service API")
                        .description("REST API for concert ticket browsing, booking reservation, payment flow, and admin operations.")
                        .version("1.0.0"));
    }
}
