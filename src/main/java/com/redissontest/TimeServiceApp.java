package com.redissontest;

import com.redissontest.service.TimeService;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

public class TimeServiceApp {
    private static final Logger logger = LoggerFactory.getLogger(TimeServiceApp.class);

    public static void main(String[] args) {
        logger.info("Starting Time Service Application...");
        logger.info("This app will:");
        logger.info("- Set current time to Redis every 10 seconds");
        logger.info("- Read time from Redis every 5 seconds");
        logger.info("Press Ctrl+C to stop");
        logger.info("=" .repeat(50));

        TimeService timeService = new TimeService();
        
        // Add shutdown hook to gracefully stop the service
        Runtime.getRuntime().addShutdownHook(new Thread(() -> {
            logger.info("\nShutdown signal received...");
            timeService.stopTimeService();
            logger.info("Time Service Application stopped");
        }));

        try {
            // Start the time service
            timeService.startTimeService();
            
            // Keep the application running
            // In a real application, this would be your main business logic
            while (true) {
                Thread.sleep(1000);
            }
            
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
            logger.info("Application interrupted");
        } catch (Exception e) {
            logger.error("Error in Time Service Application: ", e);
        } finally {
            timeService.stopTimeService();
        }
    }
}