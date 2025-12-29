package com.example.shell;

import org.springframework.shell.Availability;
import org.springframework.shell.command.annotation.Command;
import org.springframework.shell.command.annotation.CommandAvailability;
import org.springframework.shell.command.annotation.Option;
import org.springframework.stereotype.Component;

import java.util.concurrent.atomic.AtomicBoolean;

/**
 * Database connection commands demonstrating Spring Shell features.
 *
 * Features demonstrated:
 * - @Command annotation for defining shell commands
 * - @Option for command parameters
 * - @CommandAvailability for conditional command availability
 * - State management with AtomicBoolean
 *
 * Commands:
 * - connect: Connect to a database with user/password
 * - disconnect: Disconnect from the database
 * - status: Show current connection status
 */
@Component
@Command(group = "Database Commands")
public class DatabaseCommands {

    /**
     * Connection state - tracks whether we're connected to a database.
     * Using AtomicBoolean for thread-safe state management.
     */
    private final AtomicBoolean connected = new AtomicBoolean(false);

    /**
     * Stores the current connected user for display purposes.
     */
    private String currentUser = null;

    /**
     * Connect to the database server.
     *
     * @param user     The username for authentication
     * @param password The password for authentication
     * @return Connection status message
     */
    @Command(command = "connect", description = "Connect to the database server")
    public String connect(
            @Option(longNames = "user", shortNames = 'u', required = true,
                    description = "Username for database authentication") String user,
            @Option(longNames = "password", shortNames = 'p', required = true,
                    description = "Password for database authentication") String password) {

        if (connected.get()) {
            return "Already connected as user: " + currentUser;
        }

        // Simulate connection logic
        connected.set(true);
        currentUser = user;

        return String.format("✓ Connected to database with user '%s'", user);
    }

    /**
     * Disconnect from the database server.
     * This command is only available when connected.
     *
     * @return Disconnection status message
     */
    @Command(command = "disconnect", description = "Disconnect from the database server")
    @CommandAvailability(provider = "isDisconnectAvailable")
    public String disconnect() {
        String user = currentUser;
        connected.set(false);
        currentUser = null;

        return String.format("✓ Disconnected user '%s' from database", user);
    }

    /**
     * Show current connection status.
     *
     * @return Current connection status
     */
    @Command(command = "status", description = "Show current connection status")
    public String status() {
        if (connected.get()) {
            return String.format("🔗 Connected as user: %s", currentUser);
        } else {
            return "⚡ Not connected to any database";
        }
    }

    /**
     * Availability provider for the disconnect command.
     * The disconnect command is only available when connected.
     *
     * @return Availability status indicating if disconnect is available
     */
    public Availability isDisconnectAvailable() {
        return connected.get()
                ? Availability.available()
                : Availability.unavailable("You are not connected. Use 'connect' first.");
    }
}
