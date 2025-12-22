package com.redissontest.service;

import com.redissontest.config.JedisConfig;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import redis.clients.jedis.Jedis;
import redis.clients.jedis.JedisPool;

import java.util.List;
import java.util.Map;
import java.util.Set;

public class JedisOperationsService {
    private static final Logger logger = LoggerFactory.getLogger(JedisOperationsService.class);
    private final JedisPool jedisPool;

    public JedisOperationsService() {
        this.jedisPool = JedisConfig.getJedisPool();
    }

    // String Operations
    public void setString(String key, String value) {
        try (Jedis jedis = jedisPool.getResource()) {
            jedis.set(key, value);
            logger.debug("Set string key '{}' with value '{}'", key, value);
        } catch (Exception e) {
            logger.error("Error setting string key '{}': ", key, e);
            throw new RuntimeException("Failed to set string", e);
        }
    }

    public void setStringWithTTL(String key, String value, long seconds) {
        try (Jedis jedis = jedisPool.getResource()) {
            jedis.setex(key, seconds, value);
            logger.debug("Set string key '{}' with value '{}' and TTL {} seconds", key, value, seconds);
        } catch (Exception e) {
            logger.error("Error setting string key '{}' with TTL: ", key, e);
            throw new RuntimeException("Failed to set string with TTL", e);
        }
    }

    public String getString(String key) {
        try (Jedis jedis = jedisPool.getResource()) {
            String value = jedis.get(key);
            logger.debug("Retrieved string key '{}' with value '{}'", key, value);
            return value;
        } catch (Exception e) {
            logger.error("Error getting string key '{}': ", key, e);
            throw new RuntimeException("Failed to get string", e);
        }
    }

    public boolean deleteKey(String key) {
        try (Jedis jedis = jedisPool.getResource()) {
            Long deleted = jedis.del(key);
            boolean result = deleted > 0;
            logger.debug("Deleted key '{}': {}", key, result);
            return result;
        } catch (Exception e) {
            logger.error("Error deleting key '{}': ", key, e);
            throw new RuntimeException("Failed to delete key", e);
        }
    }

    public boolean keyExists(String key) {
        try (Jedis jedis = jedisPool.getResource()) {
            boolean exists = jedis.exists(key);
            logger.debug("Key '{}' exists: {}", key, exists);
            return exists;
        } catch (Exception e) {
            logger.error("Error checking key existence '{}': ", key, e);
            throw new RuntimeException("Failed to check key existence", e);
        }
    }

    // Number Operations
    public void setNumber(String key, long value) {
        try (Jedis jedis = jedisPool.getResource()) {
            jedis.set(key, String.valueOf(value));
            logger.debug("Set number key '{}' with value {}", key, value);
        } catch (Exception e) {
            logger.error("Error setting number key '{}': ", key, e);
            throw new RuntimeException("Failed to set number", e);
        }
    }

    public Long getNumber(String key) {
        try (Jedis jedis = jedisPool.getResource()) {
            String value = jedis.get(key);
            if (value != null) {
                Long number = Long.parseLong(value);
                logger.debug("Retrieved number key '{}' with value {}", key, number);
                return number;
            }
            logger.debug("Retrieved number key '{}' with value null", key);
            return null;
        } catch (Exception e) {
            logger.error("Error getting number key '{}': ", key, e);
            throw new RuntimeException("Failed to get number", e);
        }
    }

    public long incrementNumber(String key, long delta) {
        try (Jedis jedis = jedisPool.getResource()) {
            long result = jedis.incrBy(key, delta);
            logger.debug("Incremented key '{}' by {} to {}", key, delta, result);
            return result;
        } catch (Exception e) {
            logger.error("Error incrementing key '{}': ", key, e);
            throw new RuntimeException("Failed to increment number", e);
        }
    }

    // Hash Operations
    public void setHashField(String key, String field, String value) {
        try (Jedis jedis = jedisPool.getResource()) {
            jedis.hset(key, field, value);
            logger.debug("Set hash field '{}' in key '{}' with value '{}'", field, key, value);
        } catch (Exception e) {
            logger.error("Error setting hash field '{}' in key '{}': ", field, key, e);
            throw new RuntimeException("Failed to set hash field", e);
        }
    }

    public String getHashField(String key, String field) {
        try (Jedis jedis = jedisPool.getResource()) {
            String value = jedis.hget(key, field);
            logger.debug("Retrieved hash field '{}' from key '{}' with value '{}'", field, key, value);
            return value;
        } catch (Exception e) {
            logger.error("Error getting hash field '{}' from key '{}': ", field, key, e);
            throw new RuntimeException("Failed to get hash field", e);
        }
    }

    public Map<String, String> getAllHashFields(String key) {
        try (Jedis jedis = jedisPool.getResource()) {
            Map<String, String> allFields = jedis.hgetAll(key);
            logger.debug("Retrieved all hash fields from key '{}': {}", key, allFields);
            return allFields;
        } catch (Exception e) {
            logger.error("Error getting all hash fields from key '{}': ", key, e);
            throw new RuntimeException("Failed to get all hash fields", e);
        }
    }

    public boolean deleteHashField(String key, String field) {
        try (Jedis jedis = jedisPool.getResource()) {
            Long deleted = jedis.hdel(key, field);
            boolean result = deleted > 0;
            logger.debug("Deleted hash field '{}' from key '{}': {}", field, key, result);
            return result;
        } catch (Exception e) {
            logger.error("Error deleting hash field '{}' from key '{}': ", field, key, e);
            throw new RuntimeException("Failed to delete hash field", e);
        }
    }

    // List Operations
    public void addToList(String key, String value) {
        try (Jedis jedis = jedisPool.getResource()) {
            jedis.rpush(key, value);
            logger.debug("Added '{}' to list '{}'", value, key);
        } catch (Exception e) {
            logger.error("Error adding to list '{}': ", key, e);
            throw new RuntimeException("Failed to add to list", e);
        }
    }

    public List<String> getList(String key) {
        try (Jedis jedis = jedisPool.getResource()) {
            List<String> values = jedis.lrange(key, 0, -1);
            logger.debug("Retrieved list '{}' with {} items", key, values.size());
            return values;
        } catch (Exception e) {
            logger.error("Error getting list '{}': ", key, e);
            throw new RuntimeException("Failed to get list", e);
        }
    }

    public String getListElement(String key, int index) {
        try (Jedis jedis = jedisPool.getResource()) {
            String value = jedis.lindex(key, index);
            logger.debug("Retrieved element at index {} from list '{}': '{}'", index, key, value);
            return value;
        } catch (Exception e) {
            logger.error("Error getting list element from '{}' at index {}: ", key, index, e);
            throw new RuntimeException("Failed to get list element", e);
        }
    }

    public boolean removeFromList(String key, String value) {
        try (Jedis jedis = jedisPool.getResource()) {
            Long removed = jedis.lrem(key, 1, value);
            boolean result = removed > 0;
            logger.debug("Removed '{}' from list '{}': {}", value, key, result);
            return result;
        } catch (Exception e) {
            logger.error("Error removing from list '{}': ", key, e);
            throw new RuntimeException("Failed to remove from list", e);
        }
    }

    // Set Operations
    public void addToSet(String key, String value) {
        try (Jedis jedis = jedisPool.getResource()) {
            Long added = jedis.sadd(key, value);
            boolean result = added > 0;
            logger.debug("Added '{}' to set '{}': {}", value, key, result);
        } catch (Exception e) {
            logger.error("Error adding to set '{}': ", key, e);
            throw new RuntimeException("Failed to add to set", e);
        }
    }

    public Set<String> getSet(String key) {
        try (Jedis jedis = jedisPool.getResource()) {
            Set<String> values = jedis.smembers(key);
            logger.debug("Retrieved set '{}' with {} items", key, values.size());
            return values;
        } catch (Exception e) {
            logger.error("Error getting set '{}': ", key, e);
            throw new RuntimeException("Failed to get set", e);
        }
    }

    public boolean removeFromSet(String key, String value) {
        try (Jedis jedis = jedisPool.getResource()) {
            Long removed = jedis.srem(key, value);
            boolean result = removed > 0;
            logger.debug("Removed '{}' from set '{}': {}", value, key, result);
            return result;
        } catch (Exception e) {
            logger.error("Error removing from set '{}': ", key, e);
            throw new RuntimeException("Failed to remove from set", e);
        }
    }

    // Utility Methods
    public long getTTL(String key) {
        try (Jedis jedis = jedisPool.getResource()) {
            long ttl = jedis.ttl(key);
            logger.debug("TTL for key '{}': {} seconds", key, ttl);
            return ttl;
        } catch (Exception e) {
            logger.error("Error getting TTL for key '{}': ", key, e);
            throw new RuntimeException("Failed to get TTL", e);
        }
    }

    public void setExpire(String key, long seconds) {
        try (Jedis jedis = jedisPool.getResource()) {
            jedis.expire(key, seconds);
            logger.debug("Set expiration for key '{}' to {} seconds", key, seconds);
        } catch (Exception e) {
            logger.error("Error setting expiration for key '{}': ", key, e);
            throw new RuntimeException("Failed to set expiration", e);
        }
    }

    public void flushAll() {
        try (Jedis jedis = jedisPool.getResource()) {
            jedis.flushAll();
            logger.info("Flushed all keys from Redis");
        } catch (Exception e) {
            logger.error("Error flushing all keys: ", e);
            throw new RuntimeException("Failed to flush all keys", e);
        }
    }

    // Pub/Sub Operations (simplified)
    public void publishMessage(String channel, String message) {
        try (Jedis jedis = jedisPool.getResource()) {
            jedis.publish(channel, message);
            logger.info("Published message to channel '{}': {}", channel, message);
        } catch (Exception e) {
            logger.error("Error publishing message to channel '{}': ", channel, e);
            throw new RuntimeException("Failed to publish message", e);
        }
    }

    // Atomic Operations (using Jedis transactions)
    public void setAtomicLong(String key, long value) {
        try (Jedis jedis = jedisPool.getResource()) {
            jedis.set(key, String.valueOf(value));
            logger.debug("Set atomic long '{}' to {}", key, value);
        } catch (Exception e) {
            logger.error("Error setting atomic long '{}': ", key, e);
            throw new RuntimeException("Failed to set atomic long", e);
        }
    }

    public long incrementAndGetAtomic(String key) {
        try (Jedis jedis = jedisPool.getResource()) {
            long result = jedis.incr(key);
            logger.debug("Incremented atomic long '{}' to {}", key, result);
            return result;
        } catch (Exception e) {
            logger.error("Error incrementing atomic long '{}': ", key, e);
            throw new RuntimeException("Failed to increment atomic long", e);
        }
    }

    public long getAtomicLong(String key) {
        try (Jedis jedis = jedisPool.getResource()) {
            String value = jedis.get(key);
            if (value != null) {
                long number = Long.parseLong(value);
                logger.debug("Retrieved atomic long '{}' with value {}", key, number);
                return number;
            }
            logger.debug("Retrieved atomic long '{}' with value 0 (default)", key);
            return 0;
        } catch (Exception e) {
            logger.error("Error getting atomic long '{}': ", key, e);
            throw new RuntimeException("Failed to get atomic long", e);
        }
    }
}