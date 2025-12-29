package com.example.shell;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;

/**
 * Main Spring Boot Application for the Shell CLI.
 *
 * This application demonstrates Spring Shell with:
 * - Interactive command-line interface
 * - Command availability conditions
 * - GraalVM native image compilation support
 *
 * Run on JRE: mvn spring-boot:run
 * Build native: mvn -Pnative native:compile
 */
@SpringBootApplication
public class ShellApplication {

    public static void main(String[] args) {
        SpringApplication.run(ShellApplication.class, args);
    }
}
