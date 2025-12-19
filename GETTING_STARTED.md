# Getting Started with Redisson Test Application

This guide will help you quickly get up and running with the Redisson Test Application.

## Quick Start

### 1. Prerequisites
- Java 17 or higher
- Maven 3.6+
- Redis server running on localhost:6379

### 2. Start Redis
Choose one of the following methods:

**macOS (Homebrew):**
```bash
brew install redis
brew services start redis
```

**Docker (Recommended for testing):**
```bash
docker run -d --name redis -p 6379:6379 redis:latest
```

**Linux:**
```bash
sudo apt install redis-server
sudo systemctl start redis-server
```

### 3. Run the Application

**Option A: Using the provided script**
```bash
cd redisson-test
./run.sh
```

**Option B: Using Maven directly**
```bash
cd redisson-test
mvn clean compile
mvn exec:java -Dexec.mainClass="com.redissontest.RedissonTestApp"
```

### 4. Run Tests
```bash
mvn test
```

## What You'll See

The application demonstrates:

1. **Basic Operations**: String storage, TTL, number operations
2. **Advanced Operations**: Hash fields, lists, sets with duplicate handling
3. **Distributed Objects**: Locks, atomic counters, pub/sub messaging

### Sample Output
```
15:24:16.841 [main] INFO  RedissonTestApp - === Testing Basic Operations ===
15:24:16.857 [main] INFO  RedissonTestApp - Retrieved value: Hello Redisson!
15:24:16.858 [main] INFO  RedissonTestApp - Set key with TTL: Expires in 10 seconds
15:24:16.860 [main] INFO  RedissonTestApp - Counter value: 105

15:24:16.860 [main] INFO  RedissonTestApp - === Testing Advanced Operations ===
15:24:16.869 [main] INFO  RedissonTestApp - User name: John Doe
15:24:16.870 [main] INFO  RedissonTestApp - All user data: {name=John Doe, email=john@example.com, age=30}
15:24:16.896 [main] INFO  RedissonTestApp - Task list: [Task 1, Task 2, Task 3]
15:24:16.898 [main] INFO  RedissonTestApp - Tags set: [java, redis, nosql]

15:24:16.898 [main] INFO  RedissonTestApp - === Testing Distributed Objects ===
15:24:16.906 [main] INFO  RedissonTestApp - Lock acquired successfully
15:24:17.911 [main] INFO  RedissonTestApp - Performing work with lock...
15:24:17.933 [main] INFO  RedissonTestApp - Lock released
15:24:17.934 [main] INFO  RedissonTestApp - Atomic counter results: 1, 2
15:24:17.945 [main] INFO  RedissonTestApp - Received message on channel 'test-channel': Hello from Redisson Pub/Sub!

15:24:18.950 [main] INFO  RedissonTestApp - All tests completed successfully!
```

## Configuration

### Environment Variables
- `REDIS_HOST`: Redis hostname (default: localhost)
- `REDIS_PORT`: Redis port (default: 6379)
- `REDIS_PASSWORD`: Redis password (optional)

### Example with Custom Redis
```bash
export REDIS_HOST=my-redis-server.com
export REDIS_PORT=6380
export REDIS_PASSWORD=mypassword
mvn exec:java -Dexec.mainClass="com.redissontest.RedissonTestApp"
```

## Key Features Demonstrated

### 1. String Operations
- Basic key-value storage
- TTL (Time To Live) management
- Key existence checking

### 2. Number Operations
- Atomic counters
- Increment/decrement operations
- Thread-safe number handling

### 3. Hash Operations
- Field-value mappings
- Partial updates
- Bulk retrieval

### 4. Collection Operations
- **Lists**: Ordered collections with duplicates
- **Sets**: Unique value collections

### 5. Distributed Features
- **Locks**: Cross-instance synchronization
- **Atomic Operations**: Thread-safe counters
- **Pub/Sub**: Real-time messaging

### 6. Object Caching
- Serializable Java objects
- TTL management
- Secondary indexes (email lookup)

## Next Steps

1. **Explore the Code**: Check out the service classes to understand implementation details
2. **Run Tests**: Execute `mvn test` to see comprehensive test coverage
3. **Modify Examples**: Try changing values in `RedissonTestApp.java`
4. **Add Features**: Extend the `UserCacheService` with your own caching logic

## Troubleshooting

**Connection Issues:**
- Verify Redis is running: `redis-cli ping`
- Check firewall settings
- Confirm Redis is listening on the correct port

**Build Issues:**
- Ensure Java 17+ is installed: `java -version`
- Update Maven: `mvn -version`
- Clean and rebuild: `mvn clean compile`

**Test Failures:**
- Make sure Redis is running before tests
- Check Redis logs for errors
- Verify no other applications are using Redis

## Learn More

- [Redisson Documentation](https://redisson.org/)
- [Redis Commands Reference](https://redis.io/commands)
- [Java Concurrency with Redis](https://redisson.org/articles/java-distributed-locks-and-synchronizers.html)

Happy coding with Redisson! 🚀