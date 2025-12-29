package com.example.shell;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.shell.Availability;

import static org.junit.jupiter.api.Assertions.*;

/**
 * Unit tests for DatabaseCommands.
 * Tests command behavior and availability conditions.
 */
class DatabaseCommandsTest {

    private DatabaseCommands commands;

    @BeforeEach
    void setUp() {
        commands = new DatabaseCommands();
    }

    @Test
    @DisplayName("Connect command should return success message")
    void connectShouldReturnSuccessMessage() {
        String result = commands.connect("testuser", "testpass");

        assertTrue(result.contains("Connected"));
        assertTrue(result.contains("testuser"));
    }

    @Test
    @DisplayName("Status should show not connected initially")
    void statusShouldShowNotConnectedInitially() {
        String result = commands.status();

        assertTrue(result.contains("Not connected"));
    }

    @Test
    @DisplayName("Status should show connected after connect")
    void statusShouldShowConnectedAfterConnect() {
        commands.connect("testuser", "testpass");
        String result = commands.status();

        assertTrue(result.contains("Connected"));
        assertTrue(result.contains("testuser"));
    }

    @Test
    @DisplayName("Disconnect should not be available when not connected")
    void disconnectShouldNotBeAvailableWhenNotConnected() {
        Availability availability = commands.isDisconnectAvailable();

        assertFalse(availability.isAvailable());
        assertTrue(availability.getReason().contains("not connected"));
    }

    @Test
    @DisplayName("Disconnect should be available after connect")
    void disconnectShouldBeAvailableAfterConnect() {
        commands.connect("testuser", "testpass");
        Availability availability = commands.isDisconnectAvailable();

        assertTrue(availability.isAvailable());
    }

    @Test
    @DisplayName("Disconnect should return success and reset state")
    void disconnectShouldReturnSuccessAndResetState() {
        commands.connect("testuser", "testpass");
        String result = commands.disconnect();

        assertTrue(result.contains("Disconnected"));
        assertFalse(commands.isDisconnectAvailable().isAvailable());
    }

    @Test
    @DisplayName("Connect when already connected should return already connected message")
    void connectWhenAlreadyConnectedShouldReturnMessage() {
        commands.connect("user1", "pass1");
        String result = commands.connect("user2", "pass2");

        assertTrue(result.contains("Already connected"));
        assertTrue(result.contains("user1"));
    }
}
