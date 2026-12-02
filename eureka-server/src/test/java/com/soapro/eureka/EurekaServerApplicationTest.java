package com.soapro.eureka;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.boot.test.context.SpringBootTest;

import static org.junit.jupiter.api.Assertions.assertTrue;

@SpringBootTest
class EurekaServerApplicationTest {

    @Test
    @DisplayName("Eureka Server Context Loads Successfully")
    void contextLoads() {
        assertTrue(true, "Eureka server application context loaded cleanly");
    }
}
