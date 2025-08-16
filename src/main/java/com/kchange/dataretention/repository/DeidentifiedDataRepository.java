package com.kchange.dataretention.repository;

import com.kchange.dataretention.model.UserDeidentifiedData;
import org.springframework.data.mongodb.repository.MongoRepository;
import org.springframework.stereotype.Repository;
import java.time.LocalDateTime;
import java.util.List;

@Repository
public interface DeidentifiedDataRepository extends MongoRepository<UserDeidentifiedData, String> {
    List<UserDeidentifiedData> findByOriginalDataId(String originalDataId);
    List<UserDeidentifiedData> findByCanBeReidentifiedTrue();
    List<UserDeidentifiedData> findByDeidentifiedAtBefore(LocalDateTime dateTime);
    List<UserDeidentifiedData> findByExpiresAtBefore(LocalDateTime dateTime);
    List<UserDeidentifiedData> findByDeidentificationMethod(String method);
} 