package com.redissontest.config;

import org.redisson.Redisson;
import org.redisson.api.RedissonClient;
import org.redisson.config.Config;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

public class RedissonConfig {
    private static final Logger logger = LoggerFactory.getLogger(RedissonConfig.class);
    
    private static RedissonClient redissonClient;

    public static RedissonClient getRedissonClient() {
        if (redissonClient == null) {
            synchronized (RedissonConfig.class) {
                if (redissonClient == null) {
                    redissonClient = createRedissonClient();
                }
            }
        }
        return redissonClient;
    }

    private static RedissonClient createRedissonClient() {
        Config config = new Config();
        
        // Get configuration from environment variables or use defaults
        String redisHost = System.getenv("REDIS_HOST");
        if (redisHost == null) redisHost = "localhost";
        
        String redisPort = System.getenv("REDIS_PORT");
        if (redisPort == null) redisPort = "6379";
        
        String redisPassword = System.getenv("REDIS_PASSWORD");
        
        String address = "redis://" + redisHost + ":" + redisPort;
        logger.info("Connecting to Redis at: {}", address);

        String address2 = "redis://" + redisHost + ":" + redisPort;
        logger.info("Connecting to Reader Redis at: {}", address2);
        
        // config.useSingleServer()
        //         .setAddress(address)
        //         .setConnectionMinimumIdleSize(1)
        //         .setConnectionPoolSize(10)
        //         .setDatabase(0)
        //         .setIdleConnectionTimeout(10000)
        //         .setConnectTimeout(10000)
        //         .setTimeout(3000)
        //         .setRetryAttempts(3)
        //         .setRetryInterval(1500);
                
        config.useReplicatedServers()
        .addNodeAddress(address, address2)
        .setDatabase(0);
        if (redisPassword != null && !redisPassword.trim().isEmpty()) {
            config.useSingleServer().setPassword(redisPassword);
            logger.info("Redis password configured");
        }

        try {
            RedissonClient client = Redisson.create(config);
            logger.info("Successfully connected to Redis");
            return client;
        } catch (Exception e) {
            logger.error("Failed to connect to Redis: ", e);
            throw new RuntimeException("Could not connect to Redis", e);
        }
    }

    public static void shutdown() {
        if (redissonClient != null && !redissonClient.isShutdown()) {
            redissonClient.shutdown();
            logger.info("Redisson client shutdown completed");
        }
    }
}