package com.kchange.dataretention.service;

import com.kchange.dataretention.lock.MongoDistributedLock;
import com.kchange.dataretention.model.UserRetentionData;
import com.kchange.dataretention.model.UserDeidentifiedData;
import com.kchange.dataretention.repository.UserRetentionDataRepository;
import com.kchange.dataretention.repository.DeidentifiedDataRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import java.time.LocalDateTime;
import java.util.List;
import java.util.UUID;
import org.springframework.scheduling.annotation.Scheduled;

/**
 * Service class responsible for managing data retention and de-identification processes.
 * This class handles the core business logic for data retention, including:
 * - Processing data based on status
 * - Managing retention periods
 * - De-identifying sensitive information
 * - Providing access to retained data
 * 
 * The service uses a distributed lock mechanism to ensure only one instance processes
 * data at a time. The retention period is configurable through application properties
 * or environment variables.
 */
@Slf4j
@Service
@RequiredArgsConstructor
public class DataRetentionService {

    private final UserRetentionDataRepository retentionDataRepository;
    private final DeidentifiedDataRepository deidentifiedDataRepository;
    private final MongoDistributedLock distributedLock;

    /**
     * The number of days to retain data before processing.
     * Configurable through:
     * - Environment variable: RETENTION_PERIOD_DAYS
     * - Application property: app.retention.period-days
     * Default value: 180 days
     */
    @Value("${app.retention.period-days:180}")
    private int retentionPeriodDays;

    /**
     * The status value that indicates data should be processed.
     */
    private static final String DELETED_STATUS = "DELETED";

    /**
     * The key used for the distributed lock.
     */
    private static final String LOCK_KEY = "data-retention-scheduler";

    /**
     * Scheduled method that runs every minute to process data retention.
     * Uses a distributed lock to ensure only one instance processes data at a time.
     * The lock is automatically released after processing or in case of errors.
     */
//    @Scheduled(cron = "0 * * * * *") // Run every minute
    public void processDataRetention() {
        log.debug("Attempting to acquire lock for data retention process");
        
        String lockId = distributedLock.tryLock(LOCK_KEY);
        if (lockId != null) {
            log.info("Successfully acquired lock for data retention process with ID: {}", lockId);
            try {
                // Start a background thread for lock renewal
                Thread renewalThread = startLockRenewalThread(lockId);
                
                try {
                    processDataRetentionInternal();
                } finally {
                    // Stop the renewal thread and release the lock
                    renewalThread.interrupt();
                    distributedLock.unlock(LOCK_KEY, lockId);
                    log.info("Released lock for data retention process with ID: {}", lockId);
                }
            } catch (Exception e) {
                log.error("Error during data retention process", e);
                distributedLock.unlock(LOCK_KEY, lockId);
            }
        } else {
            log.debug("Could not acquire lock for data retention process, another instance is running");
        }
    }

    /**
     * Starts a background thread to periodically renew the lock.
     * This prevents the lock from expiring during long-running operations.
     *
     * @param lockId The ID of the lock to renew
     * @return The started thread
     */
    private Thread startLockRenewalThread(String lockId) {
        Thread renewalThread = new Thread(() -> {
            while (!Thread.currentThread().isInterrupted()) {
                try {
                    Thread.sleep(MongoDistributedLock.getLockRenewalIntervalSeconds() * 1000);
                    if (!distributedLock.renewLock(LOCK_KEY, lockId)) {
                        log.error("Failed to renew lock, stopping renewal thread");
                        break;
                    }
                } catch (InterruptedException e) {
                    Thread.currentThread().interrupt();
                    break;
                }
            }
        });
        renewalThread.setDaemon(true);
        renewalThread.start();
        return renewalThread;
    }

    /**
     * Internal method that contains the actual data retention processing logic.
     * This method is called only when the distributed lock is acquired.
     * Processes data based on status and retention period configuration.
     */
    private void processDataRetentionInternal() {
        log.debug("Starting data retention process at {} with retention period of {} days", 
            LocalDateTime.now(), retentionPeriodDays);
        
        // Process data with specific status and not archived
        log.debug("Querying for data with status: {} and not archived", DELETED_STATUS);
        List<UserRetentionData> dataToProcess = retentionDataRepository
                .findByStatusAndArchivedNotTrue(DELETED_STATUS);
        log.debug("Found {} records to process", dataToProcess.size());
        
        for (UserRetentionData data : dataToProcess) {
            log.debug("Processing record ID: {}, Status: {}, Archived: {}", 
                data.getId(), data.getStatus(), data.isArchived());
            processData(data);
        }

        // Process completed retention data
        LocalDateTime now = LocalDateTime.of(2026,10,1,5,5,5);
        log.debug("Querying for completed retention data before {}", now);
        List<UserRetentionData> completedRetentionData = retentionDataRepository
                .findByRetentionEndDateBefore(now);
        log.debug("Found {} completed retention records to process", completedRetentionData.size());
        
        for (UserRetentionData data : completedRetentionData) {
            log.debug("Processing record ID: {}, RetentionEndDate: {}", 
                data.getId(), data.getRetentionEndDate());
            deidentifyData(data);
        }
        
        log.debug("Completed data retention process at {}", LocalDateTime.now());
    }

    /**
     * Processes the specified data record based on its status.
     * Only processes data that matches the configured status.
     * Sets the retention end date for records that need to be retained.
     *
     * @param data The UserRetentionData object to be processed
     */
    private void processData(UserRetentionData data) {
        if (DELETED_STATUS.equals(data.getStatus())) {
            log.debug("Processing record ID: {}, Current status: {}", data.getId(), data.getStatus());
            
            // Set retention end date if not already set
            if (data.getRetentionEndDate() == null) {
                LocalDateTime retentionEndDate = LocalDateTime.now().plusDays(retentionPeriodDays);
                data.setRetentionEndDate(retentionEndDate);
                log.debug("Set retention end date to {} for record ID: {}", retentionEndDate, data.getId());
            }
            
            data.setLastModifiedDate(LocalDateTime.now());
            UserRetentionData savedData = retentionDataRepository.save(data);
            log.info("Successfully processed record ID: {}, Status: {}, Retention End Date: {}", 
                savedData.getId(), savedData.getStatus(), savedData.getRetentionEndDate());
        } else {
            log.debug("Skipping processing for record ID: {} (Status: {})", 
                data.getId(), data.getStatus());
        }
    }

    /**
     * De-identifies the specified data record and moves it to the de-identified collection.
     * Creates a new UserDeidentifiedData record and removes the original data.
     *
     * @param data The UserRetentionData object to be de-identified
     */
    private void deidentifyData(UserRetentionData data) {
        log.debug("De-identifying record ID: {}", data.getId());
        
        try {
            // Create de-identified data record
            UserDeidentifiedData deidentifiedData = new UserDeidentifiedData();
            deidentifiedData.setOriginalDataId(data.getId());
            deidentifiedData.setDeidentifiedAt(LocalDateTime.now());
            deidentifiedData.setDeidentificationMethod("AUTOMATIC");
            deidentifiedData.setDeidentificationReason("RETENTION_PERIOD_EXPIRED");
            deidentifiedData.setCanBeReidentified(false);
            deidentifiedData.setExpiresAt(LocalDateTime.now().plusDays(retentionPeriodDays));
            deidentifiedData.setMetadata("Original status: " + data.getStatus());
            
            // Save to de-identified collection
            UserDeidentifiedData savedDeidentifiedData = deidentifiedDataRepository.save(deidentifiedData);
            log.info("Successfully created de-identified record with ID: {} for original data ID: {}", 
                savedDeidentifiedData.getId(), data.getId());
            
            // Remove the original data
            retentionDataRepository.delete(data);
            log.info("Successfully removed original record with ID: {}", data.getId());
            
        } catch (Exception e) {
            log.error("Error de-identifying record ID: {}", data.getId(), e);
            throw e;
        }
    }

    /**
     * Finalizes the data retention process for the specified record.
     * Sets the deletion timestamp and removes the record from the database.
     *
     * @param data The UserRetentionData object to be finalized
     */
    private void finalizeDataRetention(UserRetentionData data) {
        log.debug("Finalizing retention for record ID: {}", data.getId());
        data.setDeletedAt(LocalDateTime.now());
        retentionDataRepository.delete(data);
        log.info("Successfully finalized retention for record ID: {}", data.getId());
    }

    /**
     * Retrieves data for investigation based on the specified criteria.
     * Can search by user information, date range, or investigation status.
     *
     * @param userInfo   The user information to search for
     * @param startDate  The start date for the search
     * @param endDate    The end date for the search
     * @return List of UserRetentionData objects matching the search criteria
     */
    public List<UserRetentionData> getDataForInvestigation(String userInfo, LocalDateTime startDate, LocalDateTime endDate) {
        log.debug("Searching for investigation data - UserInfo: {}, StartDate: {}, EndDate: {}", 
            userInfo, startDate, endDate);
        List<UserRetentionData> results;
        if (userInfo != null) {
            results = retentionDataRepository.findByUserInfoContaining(userInfo);
        } else if (startDate != null && endDate != null) {
            results = retentionDataRepository.findByDeletedAtBetween(startDate, endDate);
        } else {
            results = retentionDataRepository.findByIsRetainedForInvestigationTrue();
        }
        log.debug("Found {} records for investigation", results.size());
        return results;
    }

    /**
     * Retrieves data deleted by the specified user.
     *
     * @param deletedBy The username of the user who deleted the data
     * @return List of UserRetentionData objects deleted by the specified user
     */
    public List<UserRetentionData> getDataByUser(String deletedBy) {
        log.debug("Searching for data deleted by user: {}", deletedBy);
        List<UserRetentionData> results = retentionDataRepository.findByDeletedBy(deletedBy);
        log.debug("Found {} records deleted by user: {}", results.size(), deletedBy);
        return results;
    }

    /**
     * Retrieves a de-identified data record by its ID.
     *
     * @param id The unique identifier of the de-identified data
     * @return The UserDeidentifiedData object, or null if not found
     */
    public UserDeidentifiedData getDeidentifiedData(String id) {
        log.debug("Retrieving de-identified data with ID: {}", id);
        UserDeidentifiedData result = deidentifiedDataRepository.findById(id).orElse(null);
        if (result != null) {
            log.debug("Found de-identified data with ID: {}", id);
        } else {
            log.debug("No de-identified data found with ID: {}", id);
        }
        return result;
    }
} 