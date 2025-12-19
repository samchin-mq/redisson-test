package com.redissontest.service;

import com.redissontest.config.RedissonConfig;
import org.redisson.api.*;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.concurrent.TimeUnit;

public class RedisOperationsService {
    private static final Logger logger = LoggerFactory.getLogger(RedisOperationsService.class);
    private final RedissonClient redissonClient;

    public RedisOperationsService() {
        this.redissonClient = RedissonConfig.getRedissonClient();
    }

    // String Operations
    public void setString(String key, String value) {
        RBucket<String> bucket = redissonClient.getBucket(key);
        bucket.set(value);
        logger.debug("Set string key '{}' with value '{}'", key, value);
    }

    public void setStringWithTTL(String key, String value, long seconds) {
        RBucket<String> bucket = redissonClient.getBucket(key);
        bucket.set(value, seconds, TimeUnit.SECONDS);
        logger.debug("Set string key '{}' with value '{}' and TTL {} seconds", key, value, seconds);
    }

    public String getString(String key) {
        RBucket<String> bucket = redissonClient.getBucket(key);
        String value = bucket.get();
        logger.debug("Retrieved string key '{}' with value '{}'", key, value);
        return value;
    }

    public boolean deleteKey(String key) {
        boolean deleted = redissonClient.getBucket(key).delete();
        logger.debug("Deleted key '{}': {}", key, deleted);
        return deleted;
    }

    public boolean keyExists(String key) {
        boolean exists = redissonClient.getBucket(key).isExists();
        logger.debug("Key '{}' exists: {}", key, exists);
        return exists;
    }

    // Number Operations
    public void setNumber(String key, long value) {
        RAtomicLong atomicLong = redissonClient.getAtomicLong(key);
        atomicLong.set(value);
        logger.debug("Set number key '{}' with value {}", key, value);
    }

    public Long getNumber(String key) {
        RAtomicLong atomicLong = redissonClient.getAtomicLong(key);
        long value = atomicLong.get();
        logger.debug("Retrieved number key '{}' with value {}", key, value);
        return value;
    }

    public long incrementNumber(String key, long delta) {
        RAtomicLong atomicLong = redissonClient.getAtomicLong(key);
        long result = atomicLong.addAndGet(delta);
        logger.debug("Incremented key '{}' by {} to {}", key, delta, result);
        return result;
    }

    // Hash Operations
    public void setHashField(String key, String field, String value) {
        RMap<String, String> map = redissonClient.getMap(key);
        map.put(field, value);
        logger.debug("Set hash field '{}' in key '{}' with value '{}'", field, key, value);
    }

    public String getHashField(String key, String field) {
        RMap<String, String> map = redissonClient.getMap(key);
        String value = map.get(field);
        logger.debug("Retrieved hash field '{}' from key '{}' with value '{}'", field, key, value);
        return value;
    }

    public Map<String, String> getAllHashFields(String key) {
        RMap<String, String> map = redissonClient.getMap(key);
        Map<String, String> allFields = map.readAllMap();
        logger.debug("Retrieved all hash fields from key '{}': {}", key, allFields);
        return allFields;
    }

    public boolean deleteHashField(String key, String field) {
        RMap<String, String> map = redissonClient.getMap(key);
        boolean removed = map.remove(field) != null;
        logger.debug("Deleted hash field '{}' from key '{}': {}", field, key, removed);
        return removed;
    }

    // List Operations
    public void addToList(String key, String value) {
        RList<String> list = redissonClient.getList(key);
        list.add(value);
        logger.debug("Added '{}' to list '{}'", value, key);
    }

    public List<String> getList(String key) {
        RList<String> list = redissonClient.getList(key);
        List<String> values = list.readAll();
        logger.debug("Retrieved list '{}' with {} items", key, values.size());
        return values;
    }

    public String getListElement(String key, int index) {
        RList<String> list = redissonClient.getList(key);
        String value = list.get(index);
        logger.debug("Retrieved element at index {} from list '{}': '{}'", index, key, value);
        return value;
    }

    public boolean removeFromList(String key, String value) {
        RList<String> list = redissonClient.getList(key);
        boolean removed = list.remove(value);
        logger.debug("Removed '{}' from list '{}': {}", value, key, removed);
        return removed;
    }

    // Set Operations
    public void addToSet(String key, String value) {
        RSet<String> set = redissonClient.getSet(key);
        boolean added = set.add(value);
        logger.debug("Added '{}' to set '{}': {}", value, key, added);
    }

    public Set<String> getSet(String key) {
        RSet<String> set = redissonClient.getSet(key);
        Set<String> values = set.readAll();
        logger.debug("Retrieved set '{}' with {} items", key, values.size());
        return values;
    }

    public boolean removeFromSet(String key, String value) {
        RSet<String> set = redissonClient.getSet(key);
        boolean removed = set.remove(value);
        logger.debug("Removed '{}' from set '{}': {}", value, key, removed);
        return removed;
    }

    // Distributed Lock Operations
    public boolean tryLock(String lockName, long waitTime) {
        RLock lock = redissonClient.getLock(lockName);
        try {
            boolean acquired = lock.tryLock(waitTime, TimeUnit.SECONDS);
            logger.debug("Tried to acquire lock '{}' for {} seconds: {}", lockName, waitTime, acquired);
            return acquired;
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
            logger.error("Interrupted while trying to acquire lock '{}'", lockName, e);
            return false;
        }
    }

    public void unlock(String lockName) {
        RLock lock = redissonClient.getLock(lockName);
        if (lock.isHeldByCurrentThread()) {
            lock.unlock();
            logger.debug("Released lock '{}'", lockName);
        } else {
            logger.warn("Attempted to release lock '{}' not held by current thread", lockName);
        }
    }

    // Atomic Operations
    public void setAtomicLong(String key, long value) {
        RAtomicLong atomicLong = redissonClient.getAtomicLong(key);
        atomicLong.set(value);
        logger.debug("Set atomic long '{}' to {}", key, value);
    }

    public long incrementAndGetAtomic(String key) {
        RAtomicLong atomicLong = redissonClient.getAtomicLong(key);
        long result = atomicLong.incrementAndGet();
        logger.debug("Incremented atomic long '{}' to {}", key, result);
        return result;
    }

    public long getAtomicLong(String key) {
        RAtomicLong atomicLong = redissonClient.getAtomicLong(key);
        long value = atomicLong.get();
        logger.debug("Retrieved atomic long '{}' with value {}", key, value);
        return value;
    }

    // Pub/Sub Operations
    public void testPubSub() {
        logger.info("Testing Pub/Sub functionality...");
        
        RTopic topic = redissonClient.getTopic("test-channel");
        
        // Subscribe to the topic
        topic.addListener(String.class, (channel, message) -> {
            logger.info("Received message on channel '{}': {}", channel, message);
        });
        
        // Publish a message
        topic.publish("Hello from Redisson Pub/Sub!");
        
        // Give some time for the message to be processed
        try {
            Thread.sleep(1000);
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
        }
    }

    // Utility Methods
    public long getTTL(String key) {
        RBucket<Object> bucket = redissonClient.getBucket(key);
        long ttl = bucket.remainTimeToLive();
        logger.debug("TTL for key '{}': {} ms", key, ttl);
        return ttl;
    }

    public void setExpire(String key, long seconds) {
        RBucket<Object> bucket = redissonClient.getBucket(key);
        bucket.expire(seconds, TimeUnit.SECONDS);
        logger.debug("Set expiration for key '{}' to {} seconds", key, seconds);
    }

    public void flushAll() {
        redissonClient.getKeys().flushall();
        logger.info("Flushed all keys from Redis");
    }
}