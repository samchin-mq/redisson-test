package com.redissontest.service;

import com.redissontest.config.RedissonConfig;
import org.redisson.api.RBucket;
import org.redisson.api.RedissonClient;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.concurrent.Executors;
import java.util.concurrent.ScheduledExecutorService;
import java.util.concurrent.TimeUnit;

public class TimeService {
    private static final Logger logger = LoggerFactory.getLogger(TimeService.class);
    private final RedissonClient redissonClient;
    private ScheduledExecutorService scheduler;
    private static final String TIME_KEY = "current_time";
    private static final DateTimeFormatter formatter = DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss");

    public TimeService() {
        this.redissonClient = RedissonConfig.getRedissonClient();
        this.scheduler = Executors.newScheduledThreadPool(2);
    }

    /**
     * Starts the time service with automatic scheduling:
     * - Sets current time to Redis every 10 seconds
     * - Reads time from Redis every 5 seconds
     */
    public void startTimeService() {
        logger.info("Starting Time Service...");
        
        // Create new scheduler if the current one is shutdown
        if (scheduler.isShutdown()) {
            scheduler = Executors.newScheduledThreadPool(2);
        }
        
        // Schedule writing current time to Redis every 10 seconds
        scheduler.scheduleAtFixedRate(this::setCurrentTimeToRedis, 0, 10, TimeUnit.SECONDS);
        
        // Schedule reading time from Redis every 5 seconds
        scheduler.scheduleAtFixedRate(this::readTimeFromRedis, 2, 5, TimeUnit.SECONDS);
        
        logger.info("Time Service started - Writing every 10s, Reading every 5s");
    }

    /**
     * Sets the current time to Redis
     */
    public void setCurrentTimeToRedis() {
        try {
            String currentTime = LocalDateTime.now().format(formatter);
            RBucket<String> bucket = redissonClient.getBucket(TIME_KEY);
            bucket.set(currentTime);
            logger.info("✓ SET current time to Redis: {}", currentTime);
        } catch (Exception e) {
            logger.error("Error setting current time to Redis: ", e);
        }
    }

    /**
     * Reads the current time from Redis
     */
    public String readTimeFromRedis() {
        try {
            RBucket<String> bucket = redissonClient.getBucket(TIME_KEY);
            String storedTime = bucket.get();
            
            if (storedTime != null) {
                logger.info("✓ READ time from Redis: {}", storedTime);
                return storedTime;
            } else {
                logger.warn("No time found in Redis");
                return null;
            }
        } catch (Exception e) {
            logger.error("Error reading time from Redis: ", e);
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
                return "No stored time found";
            }

            LocalDateTime storedTime = LocalDateTime.parse(storedTimeStr, formatter);
            LocalDateTime currentTime = LocalDateTime.now();
            
            long secondsDiff = java.time.Duration.between(storedTime, currentTime).getSeconds();
            
            String result = String.format("Stored: %s, Current: %s, Difference: %d seconds", 
                    storedTimeStr, currentTime.format(formatter), secondsDiff);
            
            logger.info("Time difference: {}", result);
            return result;
        } catch (Exception e) {
            logger.error("Error calculating time difference: ", e);
            return "Error calculating time difference";
        }
    }

    /**
     * Stops the time service and shuts down the scheduler
     */
    public void stopTimeService() {
        logger.info("Stopping Time Service...");
        scheduler.shutdown();
        try {
            if (!scheduler.awaitTermination(5, TimeUnit.SECONDS)) {
                scheduler.shutdownNow();
            }
            logger.info("Time Service stopped");
        } catch (InterruptedException e) {
            scheduler.shutdownNow();
            Thread.currentThread().interrupt();
            logger.warn("Time Service shutdown interrupted");
        }
    }

    /**
     * Runs the time service for a specified duration (for testing)
     */
    public void runForDuration(int seconds) {
        logger.info("Running Time Service for {} seconds...", seconds);
        
        // Create a new scheduler for this run
        ScheduledExecutorService tempScheduler = Executors.newScheduledThreadPool(2);
        
        try {
            // Schedule writing current time to Redis every 10 seconds
            tempScheduler.scheduleAtFixedRate(this::setCurrentTimeToRedis, 0, 10, TimeUnit.SECONDS);
            
            // Schedule reading time from Redis every 5 seconds
            tempScheduler.scheduleAtFixedRate(this::readTimeFromRedis, 2, 5, TimeUnit.SECONDS);
            
            logger.info("Time Service started - Writing every 10s, Reading every 5s");
            
            Thread.sleep(seconds * 1000L);
            
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
            logger.warn("Time service interrupted");
        } finally {
            // Shutdown the temporary scheduler
            tempScheduler.shutdown();
            try {
                if (!tempScheduler.awaitTermination(5, TimeUnit.SECONDS)) {
                    tempScheduler.shutdownNow();
                }
                logger.info("Time Service stopped");
            } catch (InterruptedException e) {
                tempScheduler.shutdownNow();
                Thread.currentThread().interrupt();
                logger.warn("Time Service shutdown interrupted");
            }
        }
    }
}