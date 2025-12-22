package com.redissontest.service;

import com.redissontest.config.JedisConfig;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import redis.clients.jedis.Jedis;
import redis.clients.jedis.JedisPool;

import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.concurrent.Executors;
import java.util.concurrent.ScheduledExecutorService;
import java.util.concurrent.TimeUnit;

public class JedisTimeService {
    private static final Logger logger = LoggerFactory.getLogger(JedisTimeService.class);
    private final JedisPool jedisPool;
    private ScheduledExecutorService scheduler;
    private static final String TIME_KEY = "jedis_current_time";
    private static final DateTimeFormatter formatter = DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss");

    public JedisTimeService() {
        this.jedisPool = JedisConfig.getJedisPool();
        this.scheduler = Executors.newScheduledThreadPool(2);
    }

    /**
     * Starts the time service with automatic scheduling:
     * - Sets current time to Redis every 10 seconds
     * - Reads time from Redis every 5 seconds
     */
    public void startTimeService() {
        logger.info("Starting Jedis Time Service...");
        
        // Create new scheduler if the current one is shutdown
        if (scheduler.isShutdown()) {
            scheduler = Executors.newScheduledThreadPool(2);
        }
        
        // Schedule writing current time to Redis every 10 seconds
        scheduler.scheduleAtFixedRate(this::setCurrentTimeToRedis, 0, 10, TimeUnit.SECONDS);
        
        // Schedule reading time from Redis every 5 seconds
        scheduler.scheduleAtFixedRate(this::readTimeFromRedis, 2, 5, TimeUnit.SECONDS);
        
        logger.info("Jedis Time Service started - Writing every 10s, Reading every 5s");
    }

    /**
     * Sets the current time to Redis using Jedis
     */
    public void setCurrentTimeToRedis() {
        try (Jedis jedis = jedisPool.getResource()) {
            String currentTime = LocalDateTime.now().format(formatter);
            jedis.set(TIME_KEY, currentTime);
            logger.info("✓ JEDIS SET current time to Redis: {}", currentTime);
        } catch (Exception e) {
            logger.error("Error setting current time to Redis via Jedis: ", e);
        }
    }

    /**
     * Reads the current time from Redis using Jedis
     */
    public String readTimeFromRedis() {
        try (Jedis jedis = jedisPool.getResource()) {
            String storedTime = jedis.get(TIME_KEY);
            
            if (storedTime != null) {
                logger.info("✓ JEDIS READ time from Redis: {}", storedTime);
                return storedTime;
            } else {
                logger.warn("No time found in Redis (Jedis)");
                return null;
            }
        } catch (Exception e) {
            logger.error("Error reading time from Redis via Jedis: ", e);
            return null;
        }
    }

    /**
     * Manually set current time to Redis (for testing)
     */
    public void setCurrentTime() {
        setCurrentTimeToRedis();
    }

    /**
     * Manually read time from Redis (for testing)
     */
    public String getCurrentTime() {
        return readTimeFromRedis();
    }

    /**
     * Get the time difference between stored time and current time
     */
    public String getTimeDifference() {
        try {
            String storedTimeStr = readTimeFromRedis();
            if (storedTimeStr == null) {
                return "No stored time found (Jedis)";
            }

            LocalDateTime storedTime = LocalDateTime.parse(storedTimeStr, formatter);
            LocalDateTime currentTime = LocalDateTime.now();
            
            long secondsDiff = java.time.Duration.between(storedTime, currentTime).getSeconds();
            
            String result = String.format("Jedis - Stored: %s, Current: %s, Difference: %d seconds", 
                    storedTimeStr, currentTime.format(formatter), secondsDiff);
            
            logger.info("Jedis time difference: {}", result);
            return result;
        } catch (Exception e) {
            logger.error("Error calculating time difference (Jedis): ", e);
            return "Error calculating time difference (Jedis)";
        }
    }

    /**
     * Stops the time service and shuts down the scheduler
     */
    public void stopTimeService() {
        logger.info("Stopping Jedis Time Service...");
        scheduler.shutdown();
        try {
            if (!scheduler.awaitTermination(5, TimeUnit.SECONDS)) {
                scheduler.shutdownNow();
            }
            logger.info("Jedis Time Service stopped");
        } catch (InterruptedException e) {
            scheduler.shutdownNow();
            Thread.currentThread().interrupt();
            logger.warn("Jedis Time Service shutdown interrupted");
        }
    }

    /**
     * Runs the time service for a specified duration (for testing)
     */
    public void runForDuration(int seconds) {
        logger.info("Running Jedis Time Service for {} seconds...", seconds);
        
        // Create a new scheduler for this run
        ScheduledExecutorService tempScheduler = Executors.newScheduledThreadPool(2);
        
        try {
            // Schedule writing current time to Redis every 10 seconds
            tempScheduler.scheduleAtFixedRate(this::setCurrentTimeToRedis, 0, 10, TimeUnit.SECONDS);
            
            // Schedule reading time from Redis every 5 seconds
            tempScheduler.scheduleAtFixedRate(this::readTimeFromRedis, 2, 5, TimeUnit.SECONDS);
            
            logger.info("Jedis Time Service started - Writing every 10s, Reading every 5s");
            
            Thread.sleep(seconds * 1000L);
            
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
            logger.warn("Jedis time service interrupted");
        } finally {
            // Shutdown the temporary scheduler
            tempScheduler.shutdown();
            try {
                if (!tempScheduler.awaitTermination(5, TimeUnit.SECONDS)) {
                    tempScheduler.shutdownNow();
                }
                logger.info("Jedis Time Service stopped");
            } catch (InterruptedException e) {
                tempScheduler.shutdownNow();
                Thread.currentThread().interrupt();
                logger.warn("Jedis Time Service shutdown interrupted");
            }
        }
    }

    /**
     * Get performance metrics for comparison
     */
    public void performanceTest(int iterations) {
        logger.info("Starting Jedis performance test with {} iterations...", iterations);
        
        long startTime = System.currentTimeMillis();
        
        for (int i = 0; i < iterations; i++) {
            setCurrentTime();
            getCurrentTime();
        }
        
        long endTime = System.currentTimeMillis();
        long duration = endTime - startTime;
        
        logger.info("Jedis performance test completed: {} iterations in {} ms ({} ops/sec)", 
                iterations, duration, (iterations * 2 * 1000.0) / duration);
    }
}