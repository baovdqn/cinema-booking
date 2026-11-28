package com.billy.cinema_booking.config;

import io.swagger.v3.oas.models.OpenAPI;
import io.swagger.v3.oas.models.info.Contact;
import io.swagger.v3.oas.models.info.Info;
import io.swagger.v3.oas.models.info.License;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

@Configuration
public class OpenApiConfig {

    @Bean
    public OpenAPI cinemaBookingOpenAPI() {
        return new OpenAPI()
                .info(new Info()
                        .title("Cinema Booking System API")
                        .description("Tài liệu REST API cho hệ thống đặt vé xem phim trực tuyến (Cinema Booking)")
                        .version("v1.0.0")
                        .contact(new Contact()
                                .name("Billy Cinema Team")
                                .email("support@cinema.billy.com"))
                        .license(new License()
                                .name("Apache 2.0")
                                .url("https://www.apache.org/licenses/LICENSE-2.0")));
    }
}

