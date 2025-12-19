# Redisson Test Application

A comprehensive Java application demonstrating Redis integration using Redisson client. This application showcases various Redis operations including basic data types, distributed objects, caching patterns, and advanced features.

## Features

### Core Redis Operations
- **String Operations**: Basic key-value storage with TTL support
- **Hash Operations**: Field-value mappings for complex objects
- **List Operations**: Ordered collections with push/pop operations
- **Set Operations**: Unique value collections
- **Number Operations**: Atomic increment/decrement operations

### Advanced Features
- **Distributed Locks**: Thread-safe locking across multiple instances
- **Atomic Operations**: Thread-safe counters and atomic values
- **Pub/Sub Messaging**: Real-time message publishing and subscription
- **Object Caching**: Serializable Java object storage with TTL
- **Index Management**: Secondary indexes for efficient lookups

### Business Logic Examples
- **User Cache Service**: Complete user management with email indexing
- **Statistics Tracking**: User activity and performance metrics
- **Session Management**: TTL-based session handling

## Prerequisites

1. **Java 17+**: Make sure Java 17 or higher is installed
2. **Maven 3.6+**: For building and running the application
3. **Redis Server**: Redis must be running and accessible

### Installing Redis

**macOS (using Homebrew):**
```bash
brew install redis
brew services start redis
```

**Ubuntu/Debian:**
```bash
sudo apt update
sudo apt install redis-server
sudo systemctl start redis-server
```

**Docker:**
```bash
docker run -d --name redis -p 6379:6379 redis:latest
```

## Configuration

The application uses environment variables for Redis connection:

- `REDIS_HOST`: Redis server hostname (default: localhost)
- `REDIS_PORT`: Redis server port (default: 6379)
- `REDIS_PASSWORD`: Redis password (optional)

## Building and Running

### Build the application
```bash
mvn clean compile
```

### Run the main application
```bash
mvn exec:java -Dexec.mainClass="com.redissontest.RedissonTestApp"
```

### Run tests
```bash
mvn test
```

### Package as JAR
```bash
mvn clean package
java -jar target/redisson-test-1.0.0.jar
```

## Project Structure

```
redisson-test/
├── src/main/java/com/redissontest/
│   ├── RedissonTestApp.java              # Main application entry point
│   ├── config/
│   │   └── RedissonConfig.java           # Redis connection configuration
│   ├── model/
│   │   └── User.java                     # User model for caching examples
│   └── service/
│       ├── RedisOperationsService.java   # Core Redis operations
│       └── UserCacheService.java         # User-specific caching logic
├── src/test/java/com/redissontest/
│   └── service/
│       ├── RedisOperationsServiceTest.java
│       └── UserCacheServiceTest.java
├── src/main/resources/
│   └── logback.xml                       # Logging configuration
├── pom.xml                               # Maven dependencies
└── README.md
```

## Usage Examples

### Basic Operations
The main application demonstrates:

```java
// String operations
service.setString("user:name", "John Doe");
String name = service.getString("user:name");

// Hash operations
service.setHashField("user:1001", "email", "john@example.com");
String email = service.getHashField("user:1001", "email");

// List operations
service.addToList("tasks", "Complete project");
List<String> tasks = service.getList("tasks");

// Distributed locks
boolean acquired = service.tryLock("resource:lock", 5);
if (acquired) {
    // Critical section
    service.unlock("resource:lock");
}
```

### User Caching
```java
UserCacheService userCache = new UserCacheService();

// Cache a user
User user = new User(1001L, "John Doe", "john@example.com", 30);
userCache.cacheUser(user);

// Retrieve by ID or email
User byId = userCache.getUserById(1001L);
User byEmail = userCache.getUserByEmail("john@example.com");

// Update user statistics
userCache.updateUserStats(1001L, "login_count", 5);
userCache.updateUserStats(1001L, "last_login", LocalDateTime.now().toString());
```

## Testing

The application includes comprehensive tests for all Redis operations:

```bash
# Run all tests
mvn test

# Run specific test class
mvn test -Dtest=RedisOperationsServiceTest

# Run with verbose output
mvn test -Dtest=UserCacheServiceTest -X
```

**Note**: Make sure Redis is running before executing tests.

## Logging

The application uses Logback for logging with the following levels:
- **DEBUG**: Detailed operation logs for `com.redissontest` package
- **INFO**: General application flow and Redisson client logs
- **WARN**: Netty warnings (suppressed for cleaner output)

Logs are written to:
- **Console**: Real-time output with timestamps
- **File**: `logs/redisson-test.log` with daily rotation

## Performance Considerations

- **Connection Pooling**: Configured with 10 connections per pool
- **Timeouts**: 3-second operation timeout, 10-second connection timeout
- **Retry Logic**: 3 retry attempts with 1.5-second intervals
- **TTL Management**: Default 1-hour TTL for cached objects
- **Serialization**: Uses Jackson for JSON serialization of complex objects

## Troubleshooting

### Common Issues

1. **Connection Refused**
   ```
   Solution: Ensure Redis server is running on the configured host/port
   ```

2. **Authentication Failed**
   ```
   Solution: Check REDIS_PASSWORD environment variable
   ```

3. **Timeout Errors**
   ```
   Solution: Verify network connectivity and Redis server performance
   ```

4. **Serialization Errors**
   ```
   Solution: Ensure objects implement Serializable or use proper JSON annotations
   ```

### Debug Mode
Enable debug logging by setting the log level:
```xml
<logger name="com.redissontest" level="DEBUG"/>
<logger name="org.redisson" level="DEBUG"/>
```

## Advanced Features Demonstrated

- **Atomic Counters**: Thread-safe increment operations
- **Distributed Locking**: Cross-instance synchronization
- **TTL Management**: Automatic expiration and extension
- **Secondary Indexes**: Email-based user lookups
- **Pub/Sub Messaging**: Real-time event handling
- **Bulk Operations**: Efficient batch processing
- **Pattern-based Deletion**: Wildcard key removal

This application serves as a comprehensive reference for integrating Redisson with Java applications, demonstrating both basic and advanced Redis usage patterns.