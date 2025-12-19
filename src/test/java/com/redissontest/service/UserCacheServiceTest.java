package com.redissontest.service;

import com.redissontest.model.User;
import org.junit.jupiter.api.*;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.time.LocalDateTime;
import java.util.Map;

import static org.junit.jupiter.api.Assertions.*;

@TestMethodOrder(MethodOrderer.OrderAnnotation.class)
class UserCacheServiceTest {
    private static final Logger logger = LoggerFactory.getLogger(UserCacheServiceTest.class);
    private static UserCacheService userCacheService;
    private static User testUser;

    @BeforeAll
    static void setUp() {
        logger.info("Setting up User Cache Service for testing...");
        userCacheService = new UserCacheService();
        testUser = new User(1001L, "John Doe", "john@example.com", 30);
        
        // Clean up any existing test data
        userCacheService.clearAllUsers();
    }

    @AfterAll
    static void tearDown() {
        logger.info("Cleaning up after user cache tests...");
        userCacheService.clearAllUsers();
    }

    @Test
    @Order(1)
    void testCacheAndRetrieveUser() {
        logger.info("Testing cache and retrieve user...");
        
        // Cache user
        userCacheService.cacheUser(testUser);
        
        // Retrieve by ID
        User retrievedUser = userCacheService.getUserById(testUser.getId());
        assertNotNull(retrievedUser);
        assertEquals(testUser.getId(), retrievedUser.getId());
        assertEquals(testUser.getName(), retrievedUser.getName());
        assertEquals(testUser.getEmail(), retrievedUser.getEmail());
        assertEquals(testUser.getAge(), retrievedUser.getAge());
        
        // Check if user exists
        assertTrue(userCacheService.userExists(testUser.getId()));
    }

    @Test
    @Order(2)
    void testRetrieveUserByEmail() {
        logger.info("Testing retrieve user by email...");
        
        User retrievedUser = userCacheService.getUserByEmail(testUser.getEmail());
        assertNotNull(retrievedUser);
        assertEquals(testUser.getId(), retrievedUser.getId());
        assertEquals(testUser.getEmail(), retrievedUser.getEmail());
        
        // Test with non-existent email
        User nonExistentUser = userCacheService.getUserByEmail("nonexistent@example.com");
        assertNull(nonExistentUser);
    }

    @Test
    @Order(3)
    void testUpdateUser() {
        logger.info("Testing update user...");
        
        User updatedUser = new User(testUser.getId(), "John Smith", testUser.getEmail(), 31);
        userCacheService.updateUser(updatedUser);
        
        User retrievedUser = userCacheService.getUserById(testUser.getId());
        assertNotNull(retrievedUser);
        assertEquals("John Smith", retrievedUser.getName());
        assertEquals(31, retrievedUser.getAge());
    }

    @Test
    @Order(4)
    void testUserStats() {
        logger.info("Testing user statistics...");
        
        Long userId = testUser.getId();
        
        // Update stats
        userCacheService.updateUserStats(userId, "login_count", 5);
        userCacheService.updateUserStats(userId, "last_login", LocalDateTime.now().toString());
        userCacheService.updateUserStats(userId, "score", 1250.5);
        
        // Retrieve stats
        Map<String, Object> stats = userCacheService.getUserStats(userId);
        assertNotNull(stats);
        assertEquals(3, stats.size());
        assertEquals(5, stats.get("login_count"));
        assertNotNull(stats.get("last_login"));
        assertEquals(1250.5, stats.get("score"));
    }

    @Test
    @Order(5)
    void testUserTTL() {
        logger.info("Testing user TTL operations...");
        
        Long userId = testUser.getId();
        
        // Check initial TTL
        long initialTTL = userCacheService.getUserTTL(userId);
        assertTrue(initialTTL > 0);
        
        // Extend TTL
        userCacheService.extendUserTTL(userId, 7200); // 2 hours
        
        long extendedTTL = userCacheService.getUserTTL(userId);
        assertTrue(extendedTTL > initialTTL);
    }

    @Test
    @Order(6)
    void testRemoveUser() {
        logger.info("Testing remove user...");
        
        Long userId = testUser.getId();
        
        // Verify user exists
        assertTrue(userCacheService.userExists(userId));
        
        // Remove user
        boolean removed = userCacheService.removeUser(userId);
        assertTrue(removed);
        
        // Verify user no longer exists
        assertFalse(userCacheService.userExists(userId));
        assertNull(userCacheService.getUserById(userId));
        assertNull(userCacheService.getUserByEmail(testUser.getEmail()));
        
        // Try to remove non-existent user
        boolean removedAgain = userCacheService.removeUser(userId);
        assertFalse(removedAgain);
    }

    @Test
    @Order(7)
    void testCacheMultipleUsers() {
        logger.info("Testing cache multiple users...");
        
        User user1 = new User(2001L, "Alice Johnson", "alice@example.com", 25);
        User user2 = new User(2002L, "Bob Wilson", "bob@example.com", 35);
        User user3 = new User(2003L, "Carol Brown", "carol@example.com", 28);
        
        // Cache multiple users
        userCacheService.cacheUser(user1);
        userCacheService.cacheUser(user2);
        userCacheService.cacheUser(user3);
        
        // Verify all users are cached
        assertTrue(userCacheService.userExists(user1.getId()));
        assertTrue(userCacheService.userExists(user2.getId()));
        assertTrue(userCacheService.userExists(user3.getId()));
        
        // Retrieve by email
        assertEquals(user1.getId(), userCacheService.getUserByEmail("alice@example.com").getId());
        assertEquals(user2.getId(), userCacheService.getUserByEmail("bob@example.com").getId());
        assertEquals(user3.getId(), userCacheService.getUserByEmail("carol@example.com").getId());
        
        // Clear all users
        userCacheService.clearAllUsers();
        
        // Verify all users are removed
        assertFalse(userCacheService.userExists(user1.getId()));
        assertFalse(userCacheService.userExists(user2.getId()));
        assertFalse(userCacheService.userExists(user3.getId()));
    }
}