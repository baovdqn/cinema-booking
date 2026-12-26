package com.billy.cinema_booking;

import org.springframework.boot.test.context.TestConfiguration;
import org.springframework.boot.testcontainers.service.connection.ServiceConnection;
import org.springframework.context.annotation.Bean;
import org.testcontainers.postgresql.PostgreSQLContainer;

/** Postgres riêng cho test, cùng phiên bản với docker-compose. Không đụng tới dữ liệu dev của bạn. */
@TestConfiguration(proxyBeanMethods = false)
public class TestcontainersConfiguration {

    /** @ServiceConnection tự thay url, username và password của datasource bằng thông tin của container. */
    @Bean
    @ServiceConnection
    PostgreSQLContainer postgres() {
        return new PostgreSQLContainer("postgres:17-alpine");
    }
}
