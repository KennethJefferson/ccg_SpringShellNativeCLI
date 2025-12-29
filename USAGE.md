# Usage Guide - Spring Shell Native CLI

## Getting Started

### First Run

After building and starting the application, you'll see the shell prompt:

```
shell:>
```

Type `help` to see all available commands.

## Command Examples

### Database Connection Workflow

```bash
# Check initial status
shell:> status
⚡ Not connected to any database

# Connect to database
shell:> connect --user admin --password secret123
✓ Connected to database with user 'admin'

# Verify connection
shell:> status
🔗 Connected as user: admin

# Try disconnect (now available)
shell:> disconnect
✓ Disconnected user 'admin' from database

# Verify disconnection
shell:> status
⚡ Not connected to any database
```

### Command Availability

Notice that `disconnect` is only available when connected:

```bash
# When not connected
shell:> disconnect
Command 'disconnect' exists but is not currently available because You are not connected. Use 'connect' first.

# After connecting
shell:> connect -u test -p test
shell:> disconnect
✓ Disconnected user 'test' from database
```

### File Operations

```bash
# Show welcome message
shell:> welcome
╔═══════════════════════════════════════════════════════════════════╗
║   🚀 Welcome to Spring Shell Native CLI!                          ║
...

# List current directory
shell:> ls
📁 src/
📁 target/
📄 pom.xml
📄 README.md

# List specific directory
shell:> ls --path src/main/java

# Print working directory
shell:> pwd
📂 /path/to/project

# Read a file
shell:> cat --file pom.xml
```

### System Information

```bash
# Full system info
shell:> sysinfo
═══════════════════════════════════════
           SYSTEM INFORMATION
═══════════════════════════════════════

☕ Java Runtime:
   Version: 24
   Vendor:  Oracle Corporation
   VM Name: Substrate VM
   ...

# Memory usage with visual bar
shell:> memory
💾 Memory Statistics:
   Used:  45 MB
   Free:  23 MB
   Total: 68 MB
   Max:   256 MB

   │████████████████░░░░░░░░░░░░░░░░░░░░░░░░│ 18%

# Filter environment variables
shell:> env --filter JAVA
🔧 Environment Variables:

   JAVA_HOME=/path/to/java
   JAVA_VERSION=24

   (Filtered by: JAVA)

# Check uptime
shell:> uptime
⏱️  Application has been running for: 0 hours, 5 minutes, 23 seconds

# Request garbage collection
shell:> gc
🗑️  Garbage collection requested.
   Before: 45 MB used / 68 MB total
   After:  12 MB used / 68 MB total
   Reclaimed approximately: 33 MB
```

### Reflection Demonstrations

```bash
# Show reflection capabilities
shell:> reflect
🔍 Reflection Demonstration
═══════════════════════════════════════

📦 Class Information:
   Name: com.example.shell.ReflectionDemo$DemoClass
   Simple Name: DemoClass

📋 Declared Fields:
   - name: String
   - value: int

🔧 Declared Methods:
   - sayHello(): void
   - processData(String): void
   - calculate(int, int): int

✅ Reflection successful!
   (This works in GraalVM native image because of RuntimeHints)

# Dynamic method invocation
shell:> invoke
⚡ Dynamic Method Invocation Demo
═══════════════════════════════════════

1️⃣ Created instance: DemoClass via reflection
2️⃣ Found method: calculate(int, int)
3️⃣ Invoked: calculate(15, 27) = 42

✅ Dynamic invocation successful!
```

## Short Option Syntax

Commands support short options with single dash:

```bash
# These are equivalent:
shell:> connect --user admin --password secret
shell:> connect -u admin -p secret

# File commands
shell:> ls --path /tmp
shell:> ls -p /tmp

shell:> cat --file README.md
shell:> cat -f README.md
```

## Tab Completion

Press `Tab` to auto-complete commands and options:

```bash
shell:> con<TAB>
shell:> connect

shell:> connect --<TAB>
--password  --user

shell:> ls --p<TAB>
shell:> ls --path
```

## Built-in Commands

```bash
# Get help for a specific command
shell:> help connect
NAME
       connect - Connect to the database server

SYNOPSIS
       connect --user String --password String

OPTIONS
       --user or -u String
           Username for database authentication
           [Mandatory]

       --password or -p String
           Password for database authentication
           [Mandatory]

# Clear the screen
shell:> clear

# Exit the application
shell:> exit
# or
shell:> quit
```

## Performance Comparison

### JVM Mode

```bash
# Start with JVM (note startup time in logs)
$ java -jar target/spring-shell-native-cli-1.0.0.jar
...Started ShellApplication in 0.427 seconds...
```

### Native Image Mode

```bash
# Start native binary (much faster)
$ ./target/spring-shell-native-cli
...Started ShellApplication in 0.034 seconds...
```

Compare memory usage:

```bash
# JVM mode - typically 150-200MB
$ ps -o rss= -p $(pgrep -f spring-shell-native-cli.jar)
168432  # ~168 MB

# Native mode - typically 40-70MB
$ ps -o rss= -p $(pgrep spring-shell-native-cli)
73152   # ~73 MB
```

## Troubleshooting

### Shell Not Starting

If using JVM mode and shell doesn't start interactively:

```bash
# Ensure interactive mode is enabled
mvn spring-boot:run -Dspring-boot.run.arguments="--spring.shell.interactive.enabled=true"
```

### Reflection Errors in Native Mode

If you see `ClassNotFoundException` or reflection errors:

1. Add the type to `NativeImageHints.java`
2. Rebuild native image

### Resource Not Found

If classpath resources aren't loaded:

1. Register the resource pattern in `NativeImageHints`
2. Ensure the file is in `src/main/resources`
3. Rebuild native image
