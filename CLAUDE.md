# Claude Code Instructions - Spring Shell Native CLI

## Project Overview

This is a Spring Shell CLI application demonstrating interactive commands with GraalVM native image compilation support.

## Key Technologies

- **Java 24** - Latest Java version
- **Spring Boot 3.4.1** - Application framework
- **Spring Shell 3.4.0** - CLI framework
- **GraalVM Native Image** - AOT compilation to native binary

## Project Structure

```
src/main/java/com/example/shell/
├── ShellApplication.java     # Main entry point
├── DatabaseCommands.java     # Connect/disconnect commands with availability
├── FileCommands.java         # File operations, resource loading
├── SystemCommands.java       # System info, memory, environment
├── ReflectionDemo.java       # Reflection with RuntimeHints
└── NativeImageHints.java     # Global GraalVM configuration
```

## Build Commands

```bash
# JVM mode
mvn spring-boot:run

# Package JAR
mvn package -DskipTests

# Build native image
mvn -Pnative native:compile -DskipTests

# Run tests
mvn test
```

## Key Concepts

### 1. Spring Shell Commands

Commands are defined with `@Command` annotation:

```java
@Component
@Command(group = "Group Name")
public class MyCommands {

    @Command(command = "mycommand", description = "Description")
    public String myCommand(@Option(longNames = "param") String param) {
        return "Result";
    }
}
```

### 2. Command Availability

Control when commands are available:

```java
@Command(command = "restricted")
@CommandAvailability(provider = "isAvailable")
public String restricted() { ... }

public Availability isAvailable() {
    return condition
        ? Availability.available()
        : Availability.unavailable("Reason");
}
```

### 3. GraalVM RuntimeHints

Register resources and reflection for native images:

```java
@Configuration
@ImportRuntimeHints(MyHints.class)
public class Config {
    static class MyHints implements RuntimeHintsRegistrar {
        @Override
        public void registerHints(RuntimeHints hints, ClassLoader cl) {
            hints.resources().registerPattern("file.txt");
            hints.reflection().registerType(MyClass.class, ...);
        }
    }
}
```

## Important Notes

1. **Resource Loading** - All classpath resources used at runtime must be registered in RuntimeHints
2. **Reflection** - Any reflective access requires RuntimeHints registration
3. **Testing** - Disable interactive mode for tests: `spring.shell.interactive.enabled=false`
4. **Logging** - Set to OFF in application.properties for clean shell output

## Common Tasks

### Add a New Command

1. Create or modify a `@Component` class with `@Command` group annotation
2. Add method with `@Command` annotation
3. Use `@Option` for parameters
4. Add `@CommandAvailability` if conditional

### Add Resource for Native Image

1. Place file in `src/main/resources`
2. Register in `NativeImageHints.ApplicationHints`:
   ```java
   hints.resources().registerPattern("myfile.txt");
   ```

### Add Reflection Support

Register in component with `@ImportRuntimeHints`:

```java
hints.reflection().registerType(MyClass.class,
    hint -> hint.withMembers(
        MemberCategory.INVOKE_DECLARED_CONSTRUCTORS,
        MemberCategory.INVOKE_DECLARED_METHODS
    )
);
```

## Troubleshooting

- **Shell doesn't start**: Check `spring.shell.interactive.enabled=true`
- **Resource not found in native**: Add to RuntimeHints
- **Reflection fails in native**: Register type in RuntimeHints
- **Build fails**: Ensure GraalVM is installed and on PATH
