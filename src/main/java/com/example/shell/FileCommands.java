package com.example.shell;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.core.io.Resource;
import org.springframework.shell.command.annotation.Command;
import org.springframework.shell.command.annotation.Option;
import org.springframework.stereotype.Component;

import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.util.stream.Collectors;
import java.util.stream.Stream;

/**
 * File operation commands demonstrating resource loading in Spring Shell.
 *
 * Features demonstrated:
 * - Loading classpath resources with @Value
 * - File system operations
 * - Resource abstraction for GraalVM native image compatibility
 */
@Component
@Command(group = "File Commands")
public class FileCommands {

    /**
     * Welcome message loaded from classpath resource.
     * Demonstrates Spring's Resource abstraction which works with GraalVM
     * when properly registered in runtime hints.
     */
    @Value("classpath:welcome.txt")
    private Resource welcomeResource;

    /**
     * Display the welcome message from classpath resource.
     *
     * @return The welcome message content
     */
    @Command(command = "welcome", description = "Display the welcome message")
    public String welcome() {
        try {
            return welcomeResource.getContentAsString(StandardCharsets.UTF_8);
        } catch (IOException e) {
            return "Error reading welcome message: " + e.getMessage();
        }
    }

    /**
     * List files in a directory.
     *
     * @param path The directory path to list (defaults to current directory)
     * @return List of files and directories
     */
    @Command(command = "ls", description = "List files in a directory")
    public String listFiles(
            @Option(longNames = "path", shortNames = 'p', defaultValue = ".",
                    description = "Directory path to list") String path) {

        Path dirPath = Paths.get(path);

        if (!Files.exists(dirPath)) {
            return "Directory not found: " + path;
        }

        if (!Files.isDirectory(dirPath)) {
            return path + " is not a directory";
        }

        try (Stream<Path> files = Files.list(dirPath)) {
            String listing = files
                    .map(p -> {
                        String name = p.getFileName().toString();
                        if (Files.isDirectory(p)) {
                            return "📁 " + name + "/";
                        } else {
                            return "📄 " + name;
                        }
                    })
                    .sorted()
                    .collect(Collectors.joining("\n"));

            return listing.isEmpty() ? "Directory is empty" : listing;

        } catch (IOException e) {
            return "Error listing directory: " + e.getMessage();
        }
    }

    /**
     * Display current working directory.
     *
     * @return The current working directory path
     */
    @Command(command = "pwd", description = "Print current working directory")
    public String printWorkingDirectory() {
        return "📂 " + System.getProperty("user.dir");
    }

    /**
     * Read contents of a file.
     *
     * @param path The file path to read
     * @return The file contents
     */
    @Command(command = "cat", description = "Display contents of a file")
    public String catFile(
            @Option(longNames = "file", shortNames = 'f', required = true,
                    description = "File path to read") String path) {

        Path filePath = Paths.get(path);

        if (!Files.exists(filePath)) {
            return "File not found: " + path;
        }

        if (Files.isDirectory(filePath)) {
            return path + " is a directory, not a file";
        }

        try {
            return Files.readString(filePath, StandardCharsets.UTF_8);
        } catch (IOException e) {
            return "Error reading file: " + e.getMessage();
        }
    }
}
