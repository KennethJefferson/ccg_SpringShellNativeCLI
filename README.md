# Spring Shell Native CLI

A command-line interface application demonstrating Spring Shell with interactive commands, availability conditions, and GraalVM native image compilation for self-contained binary distribution.

## 🎯 Project Overview

This project showcases:

- **Spring Shell** - Building interactive CLI applications with Spring
- **Command Availability** - Conditional command availability based on application state
- **GraalVM Native Images** - Compiling to native binaries for instant startup
- **RuntimeHints** - Configuring reflection and resources for native compilation

## 🚀 Quick Start

### Prerequisites

- **Java 24** (or compatible version)
- **Maven 3.9+**
- **GraalVM** (for native compilation)

### Install GraalVM

```bash
# Using SDKMAN (recommended)
sdk install java 24.ea.17-graal
sdk use java 24.ea.17-graal

# Verify installation
java -version
native-image --version
```

### Run on JVM

```bash
# Build and run
mvn spring-boot:run

# Or build JAR and run
mvn package -DskipTests
java -jar target/spring-shell-native-cli-1.0.0.jar
```

### Build Native Image

```bash
# Compile to native binary
mvn -Pnative native:compile -DskipTests

# Run the native binary
./target/spring-shell-native-cli    # Linux/Mac
target\spring-shell-native-cli.exe  # Windows
```

## 📋 Available Commands

### Database Commands

| Command | Description |
|---------|-------------|
| `connect --user <user> --password <pass>` | Connect to database |
| `disconnect` | Disconnect from database (only available when connected) |
| `status` | Show current connection status |

### File Commands

| Command | Description |
|---------|-------------|
| `welcome` | Display welcome message from classpath |
| `ls --path <dir>` | List files in directory |
| `pwd` | Print working directory |
| `cat --file <path>` | Display file contents |

### System Commands

| Command | Description |
|---------|-------------|
| `sysinfo` | Display system information |
| `memory` | Show memory usage statistics |
| `env --filter <pattern>` | Display environment variables |
| `uptime` | Show application uptime |
| `gc` | Request garbage collection |

### Demo Commands

| Command | Description |
|---------|-------------|
| `reflect` | Demonstrate reflection capabilities |
| `invoke` | Demonstrate dynamic method invocation |

### Built-in Commands

| Command | Description |
|---------|-------------|
| `help` | List all available commands |
| `clear` | Clear the screen |
| `exit` / `quit` | Exit the application |

## 🔧 Key Features

### 1. Command Availability Conditions

Commands can be conditionally available based on application state:

```java
@Command(command = "disconnect")
@CommandAvailability(provider = "isDisconnectAvailable")
public String disconnect() {
    // Only available when connected
}

public Availability isDisconnectAvailable() {
    return connected.get()
        ? Availability.available()
        : Availability.unavailable("Not connected");
}
```

### 2. RuntimeHints for Native Images

Register resources and types for GraalVM:

```java
@Configuration
@ImportRuntimeHints(NativeImageHints.ApplicationHints.class)
public class NativeImageHints {

    static class ApplicationHints implements RuntimeHintsRegistrar {
        @Override
        public void registerHints(RuntimeHints hints, ClassLoader classLoader) {
            // Register classpath resources
            hints.resources().registerPattern("welcome.txt");

            // Register types for reflection
            hints.reflection().registerType(MyClass.class,
                hint -> hint.withMembers(
                    MemberCategory.INVOKE_DECLARED_CONSTRUCTORS,
                    MemberCategory.INVOKE_DECLARED_METHODS
                )
            );
        }
    }
}
```

### 3. Performance Comparison

| Metric | JVM | Native Image |
|--------|-----|--------------|
| Startup Time | ~500ms | ~30ms |
| Memory (RSS) | ~150MB | ~50MB |
| Binary Size | JAR + JRE | ~70MB standalone |

## 📁 Project Structure

```
Project_SpringShellNativeCLI/
├── pom.xml                          # Maven build with native support
├── src/
│   ├── main/
│   │   ├── java/com/example/shell/
│   │   │   ├── ShellApplication.java    # Main entry point
│   │   │   ├── DatabaseCommands.java    # Database connection commands
│   │   │   ├── FileCommands.java        # File operation commands
│   │   │   ├── SystemCommands.java      # System info commands
│   │   │   ├── ReflectionDemo.java      # Reflection demonstration
│   │   │   └── NativeImageHints.java    # GraalVM configuration
│   │   └── resources/
│   │       ├── application.properties   # Application configuration
│   │       └── welcome.txt              # Welcome message resource
│   └── test/
│       └── java/com/example/shell/
│           ├── ShellApplicationTests.java
│           └── DatabaseCommandsTest.java
├── README.md
├── USAGE.md
└── CHANGELOG.md
```

## 🔬 Understanding GraalVM Native Images

### What is AOT Compilation?

**AOT (Ahead-of-Time)** compilation converts Java bytecode to native machine code at build time, rather than at runtime (JIT - Just-in-Time).

### Benefits

1. **Instant Startup** - No JVM warmup, class loading, or JIT compilation
2. **Lower Memory** - No JVM overhead, smaller heap
3. **Self-contained** - Single binary, no JRE required
4. **Predictable Performance** - No JIT compilation pauses

### Limitations

1. **Build Time** - Native compilation takes longer than JAR packaging
2. **Reflection Constraints** - Must declare reflected types at build time
3. **Dynamic Features** - Limited support for dynamic class loading
4. **No JIT Optimizations** - Can't optimize based on runtime behavior

### When to Use Native Images

| ✅ Good Fit | ❌ Not Ideal |
|------------|-------------|
| CLI tools | Long-running servers with heavy JIT optimization |
| AWS Lambda / Serverless | Applications with extensive reflection |
| Kubernetes operators | Plugins with dynamic class loading |
| Desktop applications | When build time is critical |
| Microservices | When peak throughput > startup time |

## 🛠️ Development

### Running Tests

```bash
# Run all tests
mvn test

# Run specific test
mvn test -Dtest=DatabaseCommandsTest
```

### Building for Different Platforms

Native images are platform-specific. For cross-platform distribution:

```yaml
# GitHub Actions matrix build example
strategy:
  matrix:
    os: [ubuntu-latest, windows-latest, macos-latest]
```

## 📚 Resources

- [Spring Shell Documentation](https://docs.spring.io/spring-shell/docs/current/reference/htmlsingle/)
- [GraalVM Native Image](https://www.graalvm.org/reference-manual/native-image/)
- [Spring Boot Native Support](https://docs.spring.io/spring-boot/docs/current/reference/html/native-image.html)
- [RuntimeHints Guide](https://docs.spring.io/spring-framework/reference/core/aot.html)

## 📄 License

This project is created for educational purposes as part of the Enterprise Java - Spring Boot Fundamentals course.
