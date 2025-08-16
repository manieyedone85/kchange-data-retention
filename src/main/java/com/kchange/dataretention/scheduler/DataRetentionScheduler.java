package com.kchange.dataretention.scheduler;

import com.kchange.dataretention.service.DataRetentionService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;

/**
 * Scheduler component responsible for triggering data retention processes at scheduled intervals.
 */
@Slf4j
@Component
@RequiredArgsConstructor
public class DataRetentionScheduler {

    private final DataRetentionService dataRetentionService;

    @Value("${app.scheduler.data-retention.cron}")
    private String dataRetentionCron;

    /**
     * Scheduled task that processes data retention based on the configured cron expression.
     * This method triggers the data retention service to process expired data
     * and manage retention periods.
     */
    @Scheduled(cron = "${app.scheduler.data-retention.cron}")
    public void scheduleDataRetention() {
        try {
            log.info("Starting scheduled data retention process with cron: {}", dataRetentionCron);
            dataRetentionService.processDataRetention();
            log.info("Completed scheduled data retention process");
        } catch (Exception e) {
            log.error("Error during scheduled data retention process", e);
        }
    }
} 