package com.redissontest.service;

import org.junit.jupiter.api.*;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.util.List;
import java.util.Map;
import java.util.Set;

import static org.junit.jupiter.api.Assertions.*;

@TestMethodOrder(MethodOrderer.OrderAnnotation.class)
class JedisOperationsServiceTest {
    private static final Logger logger = LoggerFactory.getLogger(JedisOperationsServiceTest.class);
    private static JedisOperationsService jedisService;

    @BeforeAll
    static void setUp() {
        logger.info("Setting up Jedis Operations Service for testing...");
        jedisService = new JedisOperationsService();
        
        // Clean up any existing test data
        jedisService.flushAll();
    }

    @AfterAll
    static void tearDown() {
        logger.info("Cleaning up after Jedis tests...");
        jedisService.flushAll();
    }

    @Test
    @Order(1)
    void testStringOperations() {
        logger.info("Testing Jedis string operations...");
        
        String key = "jedis:test:string";
        String value = "Hello Jedis!";
        
        // Test set and get
        jedisService.setString(key, value);
        assertEquals(value, jedisService.getString(key));
        
        // Test key exists
        assertTrue(jedisService.keyExists(key));
        
        // Test delete
        assertTrue(jedisService.deleteKey(key));
        assertFalse(jedisService.keyExists(key));
        assertNull(jedisService.getString(key));
    }

    @Test
    @Order(2)
    void testStringWithTTL() {
        logger.info("Testing Jedis string operations with TTL...");
        
        String key = "jedis:test:ttl";
        String value = "Expires soon";
        
        jedisService.setStringWithTTL(key, value, 2);
        assertEquals(value, jedisService.getString(key));
        
        long ttl = jedisService.getTTL(key);
        assertTrue(ttl > 0 && ttl <= 2); // TTL should be positive and <= 2 seconds
        
        // Wait for expiration
        try {
            Thread.sleep(2100);
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
        }
        
        assertNull(jedisService.getString(key));
    }

    @Test
    @Order(3)
    void testNumberOperations() {
        logger.info("Testing Jedis number operations...");
        
        String key = "jedis:test:number";
        
        jedisService.setNumber(key, 100L);
        assertEquals(Long.valueOf(100), jedisService.getNumber(key));
        
        long result = jedisService.incrementNumber(key, 25);
        assertEquals(125L, result);
        assertEquals(Long.valueOf(125), jedisService.getNumber(key));
        
        jedisService.deleteKey(key);
    }

    @Test
    @Order(4)
    void testHashOperations() {
        logger.info("Testing Jedis hash operations...");
        
        String key = "jedis:test:hash";
        
        jedisService.setHashField(key, "name", "John Doe");
        jedisService.setHashField(key, "email", "john@example.com");
        jedisService.setHashField(key, "age", "30");
        
        assertEquals("John Doe", jedisService.getHashField(key, "name"));
        assertEquals("john@example.com", jedisService.getHashField(key, "email"));
        
        Map<String, String> allFields = jedisService.getAllHashFields(key);
        assertEquals(3, allFields.size());
        assertTrue(allFields.containsKey("name"));
        assertTrue(allFields.containsKey("email"));
        assertTrue(allFields.containsKey("age"));
        
        assertTrue(jedisService.deleteHashField(key, "age"));
        assertNull(jedisService.getHashField(key, "age"));
        
        jedisService.deleteKey(key);
    }

    @Test
    @Order(5)
    void testListOperations() {
        logger.info("Testing Jedis list operations...");
        
        String key = "jedis:test:list";
        
        jedisService.addToList(key, "item1");
        jedisService.addToList(key, "item2");
        jedisService.addToList(key, "item3");
        
        List<String> list = jedisService.getList(key);
        assertEquals(3, list.size());
        assertTrue(list.contains("item1"));
        assertTrue(list.contains("item2"));
        assertTrue(list.contains("item3"));
        
        assertEquals("item1", jedisService.getListElement(key, 0));
        
        assertTrue(jedisService.removeFromList(key, "item2"));
        assertEquals(2, jedisService.getList(key).size());
        
        jedisService.deleteKey(key);
    }

    @Test
    @Order(6)
    void testSetOperations() {
        logger.info("Testing Jedis set operations...");
        
        String key = "jedis:test:set";
        
        jedisService.addToSet(key, "value1");
        jedisService.addToSet(key, "value2");
        jedisService.addToSet(key, "value1"); // Duplicate
        
        Set<String> set = jedisService.getSet(key);
        assertEquals(2, set.size()); // Should ignore duplicate
        assertTrue(set.contains("value1"));
        assertTrue(set.contains("value2"));
        
        assertTrue(jedisService.removeFromSet(key, "value1"));
        assertEquals(1, jedisService.getSet(key).size());
        
        jedisService.deleteKey(key);
    }

    @Test
    @Order(7)
    void testAtomicOperations() {
        logger.info("Testing Jedis atomic operations...");
        
        String key = "jedis:test:atomic";
        
        jedisService.setAtomicLong(key, 0);
        assertEquals(0L, jedisService.getAtomicLong(key));
        
        long result1 = jedisService.incrementAndGetAtomic(key);
        long result2 = jedisService.incrementAndGetAtomic(key);
        
        assertEquals(1L, result1);
        assertEquals(2L, result2);
        assertEquals(2L, jedisService.getAtomicLong(key));
        
        jedisService.deleteKey(key);
    }

    @Test
    @Order(8)
    void testPubSubOperations() {
        logger.info("Testing Jedis pub/sub operations...");
        
        String channel = "jedis:test:channel";
        String message = "Hello from Jedis Pub/Sub!";
        
        // Just test that publish doesn't throw an exception
        assertDoesNotThrow(() -> jedisService.publishMessage(channel, message));
        
        logger.info("Jedis pub/sub test completed (basic publish test)");
    }

    @Test
    @Order(9)
    void testUtilityMethods() {
        logger.info("Testing Jedis utility methods...");
        
        String key = "jedis:test:utility";
        String value = "test value";
        
        // Set a value
        jedisService.setString(key, value);
        
        // Test TTL operations
        jedisService.setExpire(key, 10);
        long ttl = jedisService.getTTL(key);
        assertTrue(ttl > 0 && ttl <= 10);
        
        // Clean up
        jedisService.deleteKey(key);
        
        logger.info("Jedis utility methods test completed");
    }
}