package com.redissontest.service;

import org.junit.jupiter.api.*;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import static org.junit.jupiter.api.Assertions.*;

@TestMethodOrder(MethodOrderer.OrderAnnotation.class)
class TimeServiceTest {
    private static final Logger logger = LoggerFactory.getLogger(TimeServiceTest.class);
    private static TimeService timeService;

    @BeforeAll
    static void setUp() {
        logger.info("Setting up Time Service for testing...");
        timeService = new TimeService();
    }

    @AfterAll
    static void tearDown() {
        logger.info("Cleaning up after time service tests...");
        if (timeService != null) {
            timeService.stopTimeService();
        }
    }

    @Test
    @Order(1)
    void testSetCurrentTime() {
        logger.info("Testing set current time...");
        
        // This should not throw any exceptions
        assertDoesNotThrow(() -> timeService.setCurrentTime());
        
        logger.info("Set current time test completed");
    }

    @Test
    @Order(2)
    void testGetCurrentTime() {
        logger.info("Testing get current time...");
        
        // First set a time
        timeService.setCurrentTime();
        
        // Then retrieve it
        String retrievedTime = timeService.getCurrentTime();
        
        assertNotNull(retrievedTime);
        assertFalse(retrievedTime.isEmpty());
        
        // Should match the pattern YYYY-MM-DD HH:MM:SS
        assertTrue(retrievedTime.matches("\\d{4}-\\d{2}-\\d{2} \\d{2}:\\d{2}:\\d{2}"));
        
        logger.info("Retrieved time: {}", retrievedTime);
    }

    @Test
    @Order(3)
    void testTimeDifference() {
        logger.info("Testing time difference calculation...");
        
        // Set current time
        timeService.setCurrentTime();
        
        // Wait a bit
        try {
            Thread.sleep(1000);
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
        }
        
        // Get time difference
        String timeDiff = timeService.getTimeDifference();
        
        assertNotNull(timeDiff);
        assertFalse(timeDiff.isEmpty());
        assertTrue(timeDiff.contains("Difference:"));
        
        logger.info("Time difference: {}", timeDiff);
    }

    @Test
    @Order(4)
    void testAutomatedTimeService() {
        logger.info("Testing automated time service for 15 seconds...");
        
        // Run the service for 15 seconds
        assertDoesNotThrow(() -> timeService.runForDuration(15));
        
        // Verify that time was set
        String storedTime = timeService.getCurrentTime();
        assertNotNull(storedTime);
        
        logger.info("Automated time service test completed");
    }

    @Test
    @Order(5)
    void testServiceStartStop() {
        logger.info("Testing service start and stop...");
        
        // Create a fresh TimeService instance for this test
        TimeService freshTimeService = new TimeService();
        
        // Start service
        assertDoesNotThrow(() -> freshTimeService.startTimeService());
        
        // Let it run for a few seconds
        try {
            Thread.sleep(3000);
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
        }
        
        // Stop service
        assertDoesNotThrow(() -> freshTimeService.stopTimeService());
        
        logger.info("Service start/stop test completed");
    }

    @Test
    @Order(6)
    void testMultipleOperations() {
        logger.info("Testing multiple time operations...");
        
        // Set time multiple times
        for (int i = 0; i < 3; i++) {
            timeService.setCurrentTime();
            String time = timeService.getCurrentTime();
            assertNotNull(time);
            
            try {
                Thread.sleep(500);
            } catch (InterruptedException e) {
                Thread.currentThread().interrupt();
            }
        }
        
        logger.info("Multiple operations test completed");
    }
}