package com.kchange.dataretention.repository;

import com.kchange.dataretention.model.UserRetentionData;
import org.springframework.data.mongodb.repository.MongoRepository;
import org.springframework.data.mongodb.repository.Query;
import org.springframework.stereotype.Repository;
import java.time.LocalDateTime;
import java.util.List;

@Repository
public interface UserRetentionDataRepository extends MongoRepository<UserRetentionData, String> {
    @Query("{ 'status': ?0, '$or': [ { 'archived': { '$exists': false } }, { 'archived': false } ] }")
    List<UserRetentionData> findByStatusAndArchivedNotTrue(String status);
    
    List<UserRetentionData> findByDeletedAtBeforeAndIsRetainedForInvestigationTrue(LocalDateTime dateTime);
    List<UserRetentionData> findByRetentionEndDateBefore(LocalDateTime dateTime);
    List<UserRetentionData> findByUserInfoContaining(String userInfo);
    List<UserRetentionData> findByDeletedBy(String deletedBy);
    List<UserRetentionData> findByDeletedAtBetween(LocalDateTime startDate, LocalDateTime endDate);
    List<UserRetentionData> findByIsRetainedForInvestigationTrue();
} 