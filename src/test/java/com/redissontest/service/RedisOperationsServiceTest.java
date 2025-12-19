package com.redissontest.service;

import org.junit.jupiter.api.*;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.util.List;
import java.util.Map;
import java.util.Set;

import static org.junit.jupiter.api.Assertions.*;

@TestMethodOrder(MethodOrderer.OrderAnnotation.class)
class RedisOperationsServiceTest {
    private static final Logger logger = LoggerFactory.getLogger(RedisOperationsServiceTest.class);
    private static RedisOperationsService redisService;

    @BeforeAll
    static void setUp() {
        logger.info("Setting up Redis Operations Service for testing...");
        redisService = new RedisOperationsService();
        
        // Clean up any existing test data
        redisService.flushAll();
    }

    @AfterAll
    static void tearDown() {
        logger.info("Cleaning up after tests...");
        redisService.flushAll();
    }

    @Test
    @Order(1)
    void testStringOperations() {
        logger.info("Testing string operations...");
        
        String key = "test:string";
        String value = "Hello Redisson!";
        
        // Test set and get
        redisService.setString(key, value);
        assertEquals(value, redisService.getString(key));
        
        // Test key exists
        assertTrue(redisService.keyExists(key));
        
        // Test delete
        assertTrue(redisService.deleteKey(key));
        assertFalse(redisService.keyExists(key));
        assertNull(redisService.getString(key));
    }

    @Test
    @Order(2)
    void testStringWithTTL() {
        logger.info("Testing string operations with TTL...");
        
        String key = "test:ttl";
        String value = "Expires soon";
        
        redisService.setStringWithTTL(key, value, 2);
        assertEquals(value, redisService.getString(key));
        
        long ttl = redisService.getTTL(key);
        assertTrue(ttl > 0 && ttl <= 2000); // TTL should be positive and <= 2 seconds
        
        // Wait for expiration
        try {
            Thread.sleep(2100);
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
        }
        
        assertNull(redisService.getString(key));
    }

    @Test
    @Order(3)
    void testNumberOperations() {
        logger.info("Testing number operations...");
        
        String key = "test:number";
        
        redisService.setNumber(key, 100L);
        assertEquals(Long.valueOf(100), redisService.getNumber(key));
        
        long result = redisService.incrementNumber(key, 25);
        assertEquals(125L, result);
        assertEquals(Long.valueOf(125), redisService.getNumber(key));
        
        redisService.deleteKey(key);
    }

    @Test
    @Order(4)
    void testHashOperations() {
        logger.info("Testing hash operations...");
        
        String key = "test:hash";
        
        redisService.setHashField(key, "name", "John Doe");
        redisService.setHashField(key, "email", "john@example.com");
        redisService.setHashField(key, "age", "30");
        
        assertEquals("John Doe", redisService.getHashField(key, "name"));
        assertEquals("john@example.com", redisService.getHashField(key, "email"));
        
        Map<String, String> allFields = redisService.getAllHashFields(key);
        assertEquals(3, allFields.size());
        assertTrue(allFields.containsKey("name"));
        assertTrue(allFields.containsKey("email"));
        assertTrue(allFields.containsKey("age"));
        
        assertTrue(redisService.deleteHashField(key, "age"));
        assertNull(redisService.getHashField(key, "age"));
        
        redisService.deleteKey(key);
    }

    @Test
    @Order(5)
    void testListOperations() {
        logger.info("Testing list operations...");
        
        String key = "test:list";
        
        redisService.addToList(key, "item1");
        redisService.addToList(key, "item2");
        redisService.addToList(key, "item3");
        
        List<String> list = redisService.getList(key);
        assertEquals(3, list.size());
        assertTrue(list.contains("item1"));
        assertTrue(list.contains("item2"));
        assertTrue(list.contains("item3"));
        
        assertEquals("item1", redisService.getListElement(key, 0));
        
        assertTrue(redisService.removeFromList(key, "item2"));
        assertEquals(2, redisService.getList(key).size());
        
        redisService.deleteKey(key);
    }

    @Test
    @Order(6)
    void testSetOperations() {
        logger.info("Testing set operations...");
        
        String key = "test:set";
        
        redisService.addToSet(key, "value1");
        redisService.addToSet(key, "value2");
        redisService.addToSet(key, "value1"); // Duplicate
        
        Set<String> set = redisService.getSet(key);
        assertEquals(2, set.size()); // Should ignore duplicate
        assertTrue(set.contains("value1"));
        assertTrue(set.contains("value2"));
        
        assertTrue(redisService.removeFromSet(key, "value1"));
        assertEquals(1, redisService.getSet(key).size());
        
        redisService.deleteKey(key);
    }

    @Test
    @Order(7)
    void testAtomicOperations() {
        logger.info("Testing atomic operations...");
        
        String key = "test:atomic";
        
        redisService.setAtomicLong(key, 0);
        assertEquals(0L, redisService.getAtomicLong(key));
        
        long result1 = redisService.incrementAndGetAtomic(key);
        long result2 = redisService.incrementAndGetAtomic(key);
        
        assertEquals(1L, result1);
        assertEquals(2L, result2);
        assertEquals(2L, redisService.getAtomicLong(key));
        
        redisService.deleteKey(key);
    }

    @Test
    @Order(8)
    void testDistributedLock() {
        logger.info("Testing distributed lock...");
        
        String lockName = "test:lock";
        
        // Acquire lock
        assertTrue(redisService.tryLock(lockName, 5));
        
        // Release lock first
        redisService.unlock(lockName);
        
        // Now try to acquire again (should succeed)
        assertTrue(redisService.tryLock(lockName, 1));
        redisService.unlock(lockName);
        
        // Test basic lock functionality
        assertTrue(redisService.tryLock(lockName, 1));
        redisService.unlock(lockName);
    }
}