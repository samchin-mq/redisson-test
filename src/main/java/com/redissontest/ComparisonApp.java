package com.redissontest;

import com.redissontest.service.JedisTimeService;
import com.redissontest.service.TimeService;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

public class ComparisonApp {
    private static final Logger logger = LoggerFactory.getLogger(ComparisonApp.class);

    public static void main(String[] args) {
        logger.info("Starting Redisson vs Jedis Comparison Application...");
        logger.info("This app will compare:");
        logger.info("- Redisson Time Service (key: current_time)");
        logger.info("- Jedis Time Service (key: jedis_current_time)");
        logger.info("Both services: Write every 10s, Read every 5s");
        logger.info("=" .repeat(60));

        TimeService redissonTimeService = new TimeService();
        JedisTimeService jedisTimeService = new JedisTimeService();
        
        // Add shutdown hook to gracefully stop both services
        Runtime.getRuntime().addShutdownHook(new Thread(() -> {
            logger.info("\nShutdown signal received...");
            redissonTimeService.stopTimeService();
            jedisTimeService.stopTimeService();
            logger.info("Comparison Application stopped");
        }));

        try {
            // Performance comparison
            performanceComparison(redissonTimeService, jedisTimeService);
            
            // Feature comparison
            featureComparison(redissonTimeService, jedisTimeService);
            
            // Run both services simultaneously
            logger.info("\n" + "=" .repeat(60));
            logger.info("Starting both services simultaneously for 30 seconds...");
            logger.info("Watch for REDISSON vs JEDIS prefixes in logs");
            logger.info("=" .repeat(60));
            
            // Start both services
            redissonTimeService.startTimeService();
            jedisTimeService.startTimeService();
            
            // Let them run for 30 seconds
            Thread.sleep(30000);
            
            // Stop both services
            redissonTimeService.stopTimeService();
            jedisTimeService.stopTimeService();
            
            logger.info("Comparison completed successfully!");
            
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
            logger.info("Application interrupted");
        } catch (Exception e) {
            logger.error("Error in Comparison Application: ", e);
        } finally {
            redissonTimeService.stopTimeService();
            jedisTimeService.stopTimeService();
        }
    }

    private static void performanceComparison(TimeService redissonService, JedisTimeService jedisService) {
        logger.info("\n" + "=" .repeat(60));
        logger.info("PERFORMANCE COMPARISON");
        logger.info("=" .repeat(60));
        
        int iterations = 1000;
        
        // Warm up
        logger.info("Warming up both services...");
        for (int i = 0; i < 10; i++) {
            redissonService.setCurrentTime();
            redissonService.getCurrentTime();
            jedisService.setCurrentTime();
            jedisService.getCurrentTime();
        }
        
        // Test Redisson performance
        logger.info("Testing Redisson performance...");
        long redissonStart = System.currentTimeMillis();
        for (int i = 0; i < iterations; i++) {
            redissonService.setCurrentTime();
            redissonService.getCurrentTime();
        }
        long redissonEnd = System.currentTimeMillis();
        long redissonDuration = redissonEnd - redissonStart;
        
        // Test Jedis performance
        logger.info("Testing Jedis performance...");
        long jedisStart = System.currentTimeMillis();
        for (int i = 0; i < iterations; i++) {
            jedisService.setCurrentTime();
            jedisService.getCurrentTime();
        }
        long jedisEnd = System.currentTimeMillis();
        long jedisDuration = jedisEnd - jedisStart;
        
        // Results
        double redissonOpsPerSec = (iterations * 2 * 1000.0) / redissonDuration;
        double jedisOpsPerSec = (iterations * 2 * 1000.0) / jedisDuration;
        
        logger.info("\nPERFORMANCE RESULTS ({} iterations, 2 ops each):", iterations);
        logger.info("Redisson: {} ms ({:.2f} ops/sec)", redissonDuration, redissonOpsPerSec);
        logger.info("Jedis:    {} ms ({:.2f} ops/sec)", jedisDuration, jedisOpsPerSec);
        
        if (redissonDuration < jedisDuration) {
            logger.info("Winner: Redisson is {:.2f}% faster", 
                    ((double)(jedisDuration - redissonDuration) / jedisDuration) * 100);
        } else {
            logger.info("Winner: Jedis is {:.2f}% faster", 
                    ((double)(redissonDuration - jedisDuration) / redissonDuration) * 100);
        }
    }

    private static void featureComparison(TimeService redissonService, JedisTimeService jedisService) {
        logger.info("\n" + "=" .repeat(60));
        logger.info("FEATURE COMPARISON");
        logger.info("=" .repeat(60));
        
        // Test basic operations
        logger.info("Testing basic operations...");
        
        // Set times
        redissonService.setCurrentTime();
        jedisService.setCurrentTime();
        
        // Wait a moment
        try {
            Thread.sleep(1000);
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
        }
        
        // Get times and differences
        String redissonTime = redissonService.getCurrentTime();
        String jedisTime = jedisService.getCurrentTime();
        
        logger.info("Redisson stored time: {}", redissonTime);
        logger.info("Jedis stored time: {}", jedisTime);
        
        String redissonDiff = redissonService.getTimeDifference();
        String jedisDiff = jedisService.getTimeDifference();
        
        logger.info("Time differences:");
        logger.info("  {}", redissonDiff);
        logger.info("  {}", jedisDiff);
        
        // Feature comparison summary
        logger.info("\nFEATURE COMPARISON SUMMARY:");
        logger.info("┌─────────────────────────┬─────────────┬─────────────┐");
        logger.info("│ Feature                 │ Redisson    │ Jedis       │");
        logger.info("├─────────────────────────┼─────────────┼─────────────┤");
        logger.info("│ Connection Pooling      │ Built-in    │ Manual      │");
        logger.info("│ Distributed Objects    │ Yes         │ No          │");
        logger.info("│ Async Operations        │ Yes         │ Limited     │");
        logger.info("│ Pub/Sub                 │ Advanced    │ Basic       │");
        logger.info("│ Transactions            │ Yes         │ Yes         │");
        logger.info("│ Lua Scripts             │ Yes         │ Yes         │");
        logger.info("│ Cluster Support         │ Yes         │ Yes         │");
        logger.info("│ Memory Usage            │ Higher      │ Lower       │");
        logger.info("│ Learning Curve          │ Medium      │ Low         │");
        logger.info("│ Raw Performance         │ Good        │ Excellent   │");
        logger.info("└─────────────────────────┴─────────────┴─────────────┘");
    }
}