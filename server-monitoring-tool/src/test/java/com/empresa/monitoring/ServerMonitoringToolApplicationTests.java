package com.empresa.monitoring;

import org.junit.jupiter.api.Test;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.context.TestPropertySource;

@SpringBootTest
@ActiveProfiles("test")
@TestPropertySource(properties = {
        "spring.flyway.enabled=false",
        "spring.jpa.hibernate.ddl-auto=none",
        "jasypt.encryptor.password=test-password",
        "DB_USER=test",
        "DB_PASS=test"
})
class ServerMonitoringToolApplicationTests {

    @Test
    void contextLoads() {
    }
}
