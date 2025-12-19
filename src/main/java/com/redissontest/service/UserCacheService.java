package com.redissontest.service;

import com.redissontest.config.RedissonConfig;
import com.redissontest.model.User;
import org.redisson.api.RBucket;
import org.redisson.api.RMap;
import org.redisson.api.RedissonClient;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.util.Map;
import java.util.concurrent.TimeUnit;

public class UserCacheService {
    private static final Logger logger = LoggerFactory.getLogger(UserCacheService.class);
    private final RedissonClient redissonClient;
    private static final String USER_PREFIX = "user:";
    private static final String USER_INDEX_PREFIX = "user:index:";
    private static final long DEFAULT_TTL = 3600; // 1 hour

    public UserCacheService() {
        this.redissonClient = RedissonConfig.getRedissonClient();
    }

    // Cache user object
    public void cacheUser(User user) {
        String key = USER_PREFIX + user.getId();
        RBucket<User> bucket = redissonClient.getBucket(key);
        bucket.set(user, DEFAULT_TTL, TimeUnit.SECONDS);
        
        // Also create an index by email for quick lookup
        String emailIndexKey = USER_INDEX_PREFIX + "email:" + user.getEmail();
        RBucket<Long> emailIndex = redissonClient.getBucket(emailIndexKey);
        emailIndex.set(user.getId(), DEFAULT_TTL, TimeUnit.SECONDS);
        
        logger.info("Cached user: {}", user);
    }

    // Get user by ID
    public User getUserById(Long userId) {
        String key = USER_PREFIX + userId;
        RBucket<User> bucket = redissonClient.getBucket(key);
        User user = bucket.get();
        
        if (user != null) {
            logger.info("Retrieved user from cache: {}", user);
        } else {
            logger.info("User with ID {} not found in cache", userId);
        }
        
        return user;
    }

    // Get user by email
    public User getUserByEmail(String email) {
        String emailIndexKey = USER_INDEX_PREFIX + "email:" + email;
        RBucket<Long> emailIndex = redissonClient.getBucket(emailIndexKey);
        Long userId = emailIndex.get();
        
        if (userId != null) {
            return getUserById(userId);
        }
        
        logger.info("User with email {} not found in cache", email);
        return null;
    }

    // Update user in cache
    public void updateUser(User user) {
        if (userExists(user.getId())) {
            cacheUser(user); // This will overwrite the existing user
            logger.info("Updated user in cache: {}", user);
        } else {
            logger.warn("Attempted to update non-existent user: {}", user.getId());
        }
    }

    // Remove user from cache
    public boolean removeUser(Long userId) {
        User user = getUserById(userId);
        if (user != null) {
            String key = USER_PREFIX + userId;
            String emailIndexKey = USER_INDEX_PREFIX + "email:" + user.getEmail();
            
            boolean userDeleted = redissonClient.getBucket(key).delete();
            boolean indexDeleted = redissonClient.getBucket(emailIndexKey).delete();
            
            logger.info("Removed user {} from cache: user={}, index={}", userId, userDeleted, indexDeleted);
            return userDeleted;
        }
        
        return false;
    }

    // Check if user exists in cache
    public boolean userExists(Long userId) {
        String key = USER_PREFIX + userId;
        boolean exists = redissonClient.getBucket(key).isExists();
        logger.debug("User {} exists in cache: {}", userId, exists);
        return exists;
    }

    // Get user statistics (using Redis Map)
    public void updateUserStats(Long userId, String statName, Object value) {
        String statsKey = USER_PREFIX + userId + ":stats";
        RMap<String, Object> statsMap = redissonClient.getMap(statsKey);
        statsMap.put(statName, value);
        statsMap.expire(DEFAULT_TTL, TimeUnit.SECONDS);
        
        logger.debug("Updated user {} stat '{}' to '{}'", userId, statName, value);
    }

    public Map<String, Object> getUserStats(Long userId) {
        String statsKey = USER_PREFIX + userId + ":stats";
        RMap<String, Object> statsMap = redissonClient.getMap(statsKey);
        Map<String, Object> stats = statsMap.readAllMap();
        
        logger.debug("Retrieved stats for user {}: {}", userId, stats);
        return stats;
    }

    // Get TTL for user
    public long getUserTTL(Long userId) {
        String key = USER_PREFIX + userId;
        RBucket<User> bucket = redissonClient.getBucket(key);
        long ttl = bucket.remainTimeToLive();
        
        logger.debug("TTL for user {}: {} ms", userId, ttl);
        return ttl;
    }

    // Extend user cache TTL
    public void extendUserTTL(Long userId, long seconds) {
        String key = USER_PREFIX + userId;
        RBucket<User> bucket = redissonClient.getBucket(key);
        
        if (bucket.isExists()) {
            bucket.expire(seconds, TimeUnit.SECONDS);
            
            // Also extend email index TTL
            User user = bucket.get();
            if (user != null) {
                String emailIndexKey = USER_INDEX_PREFIX + "email:" + user.getEmail();
                redissonClient.getBucket(emailIndexKey).expire(seconds, TimeUnit.SECONDS);
            }
            
            logger.info("Extended TTL for user {} to {} seconds", userId, seconds);
        }
    }

    // Clear all user cache
    public void clearAllUsers() {
        redissonClient.getKeys().deleteByPattern(USER_PREFIX + "*");
        redissonClient.getKeys().deleteByPattern(USER_INDEX_PREFIX + "*");
        logger.info("Cleared all user cache data");
    }
}