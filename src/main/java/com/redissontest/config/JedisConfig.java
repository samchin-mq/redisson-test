package com.redissontest.config;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import redis.clients.jedis.JedisPool;
import redis.clients.jedis.JedisPoolConfig;

public class JedisConfig {
    private static final Logger logger = LoggerFactory.getLogger(JedisConfig.class);
    
    private static JedisPool jedisPool;

    public static JedisPool getJedisPool() {
        if (jedisPool == null) {
            synchronized (JedisConfig.class) {
                if (jedisPool == null) {
                    jedisPool = createJedisPool();
                }
            }
        }
        return jedisPool;
    }

    private static JedisPool createJedisPool() {
        // Get configuration from environment variables or use defaults
        String redisHost = System.getenv("REDIS_HOST");
        if (redisHost == null) redisHost = "localhost";
        
        String redisPort = System.getenv("REDIS_PORT");
        int port = redisPort != null ? Integer.parseInt(redisPort) : 6379;
        
        String redisPassword = System.getenv("REDIS_PASSWORD");
        
        logger.info("Connecting to Redis via Jedis at: {}:{}", redisHost, port);
        
        // Configure connection pool
        JedisPoolConfig poolConfig = new JedisPoolConfig();
        poolConfig.setMaxTotal(10);
        poolConfig.setMaxIdle(5);
        poolConfig.setMinIdle(1);
        poolConfig.setTestOnBorrow(true);
        poolConfig.setTestOnReturn(true);
        poolConfig.setTestWhileIdle(true);
        poolConfig.setBlockWhenExhausted(true);
        poolConfig.setMaxWaitMillis(3000);

        try {
            JedisPool pool;
            if (redisPassword != null && !redisPassword.trim().isEmpty()) {
                pool = new JedisPool(poolConfig, redisHost, port, 3000, redisPassword);
                logger.info("Jedis pool created with password authentication");
            } else {
                pool = new JedisPool(poolConfig, redisHost, port, 3000);
                logger.info("Jedis pool created without authentication");
            }
            
            // Test connection
            try (var jedis = pool.getResource()) {
                jedis.ping();
                logger.info("Successfully connected to Redis via Jedis");
            }
            
            return pool;
        } catch (Exception e) {
            logger.error("Failed to connect to Redis via Jedis: ", e);
            throw new RuntimeException("Could not connect to Redis via Jedis", e);
        }
    }

    public static void shutdown() {
        if (jedisPool != null && !jedisPool.isClosed()) {
            jedisPool.close();
            logger.info("Jedis pool shutdown completed");
        }
    }
}