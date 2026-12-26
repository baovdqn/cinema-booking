package com.billy.cinema_booking.config;

import java.time.Clock;

import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

@Configuration
public class TimeConfig {

    /** Lấy giờ qua Clock thay vì gọi thẳng Instant.now() để test cố định được thời gian. */
    @Bean
    public Clock clock() {
        return Clock.systemUTC();
    }
}
