package com.kchange.dataretention.lock;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.data.mongodb.core.MongoTemplate;
import org.springframework.data.mongodb.core.query.Criteria;
import org.springframework.data.mongodb.core.query.Query;
import org.springframework.data.mongodb.core.query.Update;
import org.springframework.stereotype.Component;

import java.time.LocalDateTime;
import java.util.UUID;

/**
 * Implements a distributed lock mechanism using MongoDB.
 * This class provides thread-safe locking across multiple application instances
 * by utilizing MongoDB's atomic operations and document-level locking.
 */
@Slf4j
@Component
@RequiredArgsConstructor
public class MongoDistributedLock {

    private final MongoTemplate mongoTemplate;
    private static final String LOCK_COLLECTION = "distributed_locks";
    private static final long LOCK_TIMEOUT_SECONDS = 30;
    public static final long LOCK_RENEWAL_INTERVAL_SECONDS = 10;

    /**
     * Gets the interval in seconds at which locks should be renewed.
     * This is used to prevent locks from expiring during long-running operations.
     *
     * @return The lock renewal interval in seconds
     */
    public static long getLockRenewalIntervalSeconds() {
        return LOCK_RENEWAL_INTERVAL_SECONDS;
    }

    /**
     * Attempts to acquire a lock for the specified key.
     * The lock will automatically expire after the configured timeout period.
     *
     * @param lockKey The unique identifier for the lock
     * @return A unique lock ID if the lock was acquired successfully, null otherwise
     */
    public String tryLock(String lockKey) {
        try {
            String lockId = UUID.randomUUID().toString();
            LocalDateTime now = LocalDateTime.now();
            LocalDateTime expiresAt = now.plusSeconds(LOCK_TIMEOUT_SECONDS);

            Query query = new Query(Criteria.where("_id").is(lockKey)
                .and("expiresAt").lt(now));

            Update update = new Update()
                .set("lockId", lockId)
                .set("lockedAt", now)
                .set("expiresAt", expiresAt)
                .set("lastRenewedAt", now);

            boolean acquired = mongoTemplate.upsert(query, update, LOCK_COLLECTION).wasAcknowledged();
            
            if (acquired) {
                log.debug("Successfully acquired lock for key: {} with ID: {}", lockKey, lockId);
                return lockId;
            } else {
                log.debug("Failed to acquire lock for key: {}", lockKey);
                return null;
            }
        } catch (Exception e) {
            log.error("Error acquiring lock for key: {}", lockKey, e);
            return null;
        }
    }

    /**
     * Renews the lock for the specified key and lock ID.
     * This should be called periodically to prevent the lock from expiring.
     *
     * @param lockKey The unique identifier for the lock
     * @param lockId The unique ID of the lock to renew
     * @return true if the lock was renewed successfully, false otherwise
     */
    public boolean renewLock(String lockKey, String lockId) {
        try {
            LocalDateTime now = LocalDateTime.now();
            LocalDateTime expiresAt = now.plusSeconds(LOCK_TIMEOUT_SECONDS);

            Query query = new Query(Criteria.where("_id").is(lockKey)
                .and("lockId").is(lockId)
                .and("expiresAt").gt(now));

            Update update = new Update()
                .set("lastRenewedAt", now)
                .set("expiresAt", expiresAt);

            boolean renewed = mongoTemplate.updateFirst(query, update, LOCK_COLLECTION).wasAcknowledged();
            
            if (renewed) {
                log.debug("Successfully renewed lock for key: {} with ID: {}", lockKey, lockId);
            } else {
                log.debug("Failed to renew lock for key: {} with ID: {}", lockKey, lockId);
            }
            
            return renewed;
        } catch (Exception e) {
            log.error("Error renewing lock for key: {} with ID: {}", lockKey, lockId, e);
            return false;
        }
    }

    /**
     * Releases the lock for the specified key and lock ID.
     * Only the instance that acquired the lock can release it.
     *
     * @param lockKey The unique identifier for the lock to release
     * @param lockId The unique ID of the lock to release
     */
    public void unlock(String lockKey, String lockId) {
        try {
            Query query = new Query(Criteria.where("_id").is(lockKey)
                .and("lockId").is(lockId));

            boolean released = mongoTemplate.remove(query, LOCK_COLLECTION).wasAcknowledged();
            
            if (released) {
                log.debug("Successfully released lock for key: {} with ID: {}", lockKey, lockId);
            } else {
                log.debug("Failed to release lock for key: {} with ID: {}", lockKey, lockId);
            }
        } catch (Exception e) {
            log.error("Error releasing lock for key: {} with ID: {}", lockKey, lockId, e);
        }
    }

    /**
     * Cleans up any expired locks from the database.
     * This method should be called periodically to prevent accumulation of stale locks.
     */
    public void cleanupExpiredLocks() {
        try {
            Query query = new Query(Criteria.where("expiresAt").lt(LocalDateTime.now()));
            long count = mongoTemplate.remove(query, LOCK_COLLECTION).getDeletedCount();
            log.debug("Cleaned up {} expired locks", count);
        } catch (Exception e) {
            log.error("Error cleaning up expired locks", e);
        }
    }
} 