package com.redissontest.service;

import org.junit.jupiter.api.*;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import static org.junit.jupiter.api.Assertions.*;

@TestMethodOrder(MethodOrderer.OrderAnnotation.class)
class JedisTimeServiceTest {
    private static final Logger logger = LoggerFactory.getLogger(JedisTimeServiceTest.class);
    private static JedisTimeService jedisTimeService;

    @BeforeAll
    static void setUp() {
        logger.info("Setting up Jedis Time Service for testing...");
        jedisTimeService = new JedisTimeService();
    }

    @AfterAll
    static void tearDown() {
        logger.info("Cleaning up after Jedis time service tests...");
        if (jedisTimeService != null) {
            jedisTimeService.stopTimeService();
        }
    }

    @Test
    @Order(1)
    void testSetCurrentTime() {
        logger.info("Testing Jedis set current time...");
        
        // This should not throw any exceptions
        assertDoesNotThrow(() -> jedisTimeService.setCurrentTime());
        
        logger.info("Jedis set current time test completed");
    }

    @Test
    @Order(2)
    void testGetCurrentTime() {
        logger.info("Testing Jedis get current time...");
        
        // First set a time
        jedisTimeService.setCurrentTime();
        
        // Then retrieve it
        String retrievedTime = jedisTimeService.getCurrentTime();
        
        assertNotNull(retrievedTime);
        assertFalse(retrievedTime.isEmpty());
        
        // Should match the pattern YYYY-MM-DD HH:MM:SS
        assertTrue(retrievedTime.matches("\\d{4}-\\d{2}-\\d{2} \\d{2}:\\d{2}:\\d{2}"));
        
        logger.info("Retrieved time via Jedis: {}", retrievedTime);
    }

    @Test
    @Order(3)
    void testTimeDifference() {
        logger.info("Testing Jedis time difference calculation...");
        
        // Set current time
        jedisTimeService.setCurrentTime();
        
        // Wait a bit
        try {
            Thread.sleep(1000);
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
        }
        
        // Get time difference
        String timeDiff = jedisTimeService.getTimeDifference();
        
        assertNotNull(timeDiff);
        assertFalse(timeDiff.isEmpty());
        assertTrue(timeDiff.contains("Jedis"));
        assertTrue(timeDiff.contains("Difference:"));
        
        logger.info("Jedis time difference: {}", timeDiff);
    }

    @Test
    @Order(4)
    void testAutomatedTimeService() {
        logger.info("Testing Jedis automated time service for 15 seconds...");
        
        // Run the service for 15 seconds
        assertDoesNotThrow(() -> jedisTimeService.runForDuration(15));
        
        // Verify that time was set
        String storedTime = jedisTimeService.getCurrentTime();
        assertNotNull(storedTime);
        
        logger.info("Jedis automated time service test completed");
    }

    @Test
    @Order(5)
    void testServiceStartStop() {
        logger.info("Testing Jedis service start and stop...");
        
        // Create a fresh JedisTimeService instance for this test
        JedisTimeService freshJedisTimeService = new JedisTimeService();
        
        // Start service
        assertDoesNotThrow(() -> freshJedisTimeService.startTimeService());
        
        // Let it run for a few seconds
        try {
            Thread.sleep(3000);
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
        }
        
        // Stop service
        assertDoesNotThrow(() -> freshJedisTimeService.stopTimeService());
        
        logger.info("Jedis service start/stop test completed");
    }

    @Test
    @Order(6)
    void testMultipleOperations() {
        logger.info("Testing multiple Jedis time operations...");
        
        // Set time multiple times
        for (int i = 0; i < 3; i++) {
            jedisTimeService.setCurrentTime();
            String time = jedisTimeService.getCurrentTime();
            assertNotNull(time);
            
            try {
                Thread.sleep(500);
            } catch (InterruptedException e) {
                Thread.currentThread().interrupt();
            }
        }
        
        logger.info("Multiple Jedis operations test completed");
    }

    @Test
    @Order(7)
    void testPerformanceTest() {
        logger.info("Testing Jedis performance test...");
        
        int iterations = 100; // Smaller number for unit test
        
        // This should not throw any exceptions
        assertDoesNotThrow(() -> jedisTimeService.performanceTest(iterations));
        
        logger.info("Jedis performance test completed");
    }
}