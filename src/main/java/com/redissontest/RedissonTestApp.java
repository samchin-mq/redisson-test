package com.redissontest;

import com.redissontest.service.RedisOperationsService;
import com.redissontest.service.TimeService;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

public class RedissonTestApp {
    private static final Logger logger = LoggerFactory.getLogger(RedissonTestApp.class);

    public static void main(String[] args) {
        logger.info("Starting Redisson Test Application...");

        try {
            RedisOperationsService redisService = new RedisOperationsService();
            
            // Test basic operations
            testBasicOperations(redisService);
            
            // Test advanced operations
            testAdvancedOperations(redisService);
            
            // Test distributed objects
            testDistributedObjects(redisService);
            
            // Test time service
            testTimeService();
            
            logger.info("All tests completed successfully!");
            
        } catch (Exception e) {
            logger.error("Error during execution: ", e);
        }
    }

    private static void testBasicOperations(RedisOperationsService service) {
        logger.info("=== Testing Basic Operations ===");
        
        // String operations
        service.setString("test:key", "Hello Redisson!");
        String value = service.getString("test:key");
        logger.info("Retrieved value: {}", value);
        
        // String with TTL
        service.setStringWithTTL("test:ttl", "Expires in 10 seconds", 10);
        logger.info("Set key with TTL: {}", service.getString("test:ttl"));
        
        // Number operations
        service.setNumber("test:counter", 100);
        service.incrementNumber("test:counter", 5);
        logger.info("Counter value: {}", service.getNumber("test:counter"));
    }

    private static void testAdvancedOperations(RedisOperationsService service) {
        logger.info("=== Testing Advanced Operations ===");
        
        // Hash operations
        service.setHashField("user:1001", "name", "John Doe");
        service.setHashField("user:1001", "email", "john@example.com");
        service.setHashField("user:1001", "age", "30");
        
        logger.info("User name: {}", service.getHashField("user:1001", "name"));
        logger.info("All user data: {}", service.getAllHashFields("user:1001"));
        
        // List operations
        service.addToList("tasks", "Task 1");
        service.addToList("tasks", "Task 2");
        service.addToList("tasks", "Task 3");
        logger.info("Task list: {}", service.getList("tasks"));
        
        // Set operations
        service.addToSet("tags", "java");
        service.addToSet("tags", "redis");
        service.addToSet("tags", "nosql");
        service.addToSet("tags", "java"); // Duplicate - should be ignored
        logger.info("Tags set: {}", service.getSet("tags"));
    }

    private static void testDistributedObjects(RedisOperationsService service) {
        logger.info("=== Testing Distributed Objects ===");
        
        // Distributed lock
        boolean lockAcquired = service.tryLock("resource:lock", 5);
        if (lockAcquired) {
            logger.info("Lock acquired successfully");
            try {
                Thread.sleep(1000); // Simulate work
                logger.info("Performing work with lock...");
            } catch (InterruptedException e) {
                Thread.currentThread().interrupt();
            }
            service.unlock("resource:lock");
            logger.info("Lock released");
        } else {
            logger.info("Failed to acquire lock");
        }
        
        // Atomic operations
        service.setAtomicLong("atomic:counter", 0);
        long result1 = service.incrementAndGetAtomic("atomic:counter");
        long result2 = service.incrementAndGetAtomic("atomic:counter");
        logger.info("Atomic counter results: {}, {}", result1, result2);
        
        // Pub/Sub test
        service.testPubSub();
    }

    private static void testTimeService() {
        logger.info("=== Testing Time Service ===");
        
        TimeService timeService = new TimeService();
        
        // Manual operations
        logger.info("Manual time operations:");
        timeService.setCurrentTime();
        
        try {
            Thread.sleep(1000); // Wait 1 second
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
        }
        
        String storedTime = timeService.getCurrentTime();
        logger.info("Retrieved stored time: {}", storedTime);
        
        // Show time difference
        timeService.getTimeDifference();
        
        // Run automated service for 300 seconds
        logger.info("Running automated time service for 300 seconds...");
        logger.info("(Writing every 10s, Reading every 5s)");
        timeService.runForDuration(300);
        
        logger.info("Time service test completed");
    }
}