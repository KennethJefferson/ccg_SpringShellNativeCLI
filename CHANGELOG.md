# Changelog

All notable changes to this project will be documented in this file.

## [1.0.0] - 2024-12-29

### Added

- **Spring Shell Integration**
  - Interactive command-line interface with Spring Shell 3.4
  - Tab completion for commands and options
  - Built-in help system

- **Database Commands**
  - `connect` - Connect to database with user/password
  - `disconnect` - Disconnect from database
  - `status` - Show current connection status
  - Command availability conditions (disconnect only available when connected)

- **File Commands**
  - `welcome` - Display welcome message from classpath resource
  - `ls` - List files in directory
  - `pwd` - Print working directory
  - `cat` - Display file contents

- **System Commands**
  - `sysinfo` - Display comprehensive system information
  - `memory` - Show memory usage with visual progress bar
  - `env` - Display environment variables with filtering
  - `uptime` - Show application uptime
  - `gc` - Request garbage collection

- **Demo Commands**
  - `reflect` - Demonstrate reflection capabilities
  - `invoke` - Demonstrate dynamic method invocation

- **GraalVM Native Image Support**
  - Native compilation profile in Maven
  - RuntimeHints for reflection and resources
  - Optimized for fast startup and low memory

- **Documentation**
  - Comprehensive README with setup instructions
  - Detailed USAGE guide with examples
  - Code comments explaining key concepts

### Technical Details

- Java 24 compatibility
- Spring Boot 3.4.1
- Spring Shell 3.4.0
- GraalVM Native Image plugin 0.10.4

### Performance Characteristics

| Metric | JVM | Native |
|--------|-----|--------|
| Startup | ~500ms | ~30ms |
| Memory | ~150MB | ~70MB |
| Binary | JAR + JRE | Self-contained |
