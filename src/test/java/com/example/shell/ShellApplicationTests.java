package com.example.shell;

import org.junit.jupiter.api.Test;
import org.springframework.boot.test.context.SpringBootTest;

/**
 * Basic Spring Boot application context test.
 *
 * Note: For shell applications running in non-interactive mode for tests,
 * we use a custom configuration to prevent the shell from blocking.
 */
@SpringBootTest(properties = {
        "spring.shell.interactive.enabled=false"
})
class ShellApplicationTests {

    @Test
    void contextLoads() {
        // Verify that the Spring application context loads successfully
    }
}
