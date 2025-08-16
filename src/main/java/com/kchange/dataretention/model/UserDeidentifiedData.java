package com.kchange.dataretention.model;

import lombok.Data;
import org.springframework.data.annotation.Id;
import org.springframework.data.mongodb.core.mapping.Document;
import java.time.LocalDateTime;

/**
 * Represents a de-identified user data record.
 * This class stores information about user data that has been de-identified
 * for privacy and compliance purposes.
 */
@Data
@Document(collection = "user_deidentified_data")
public class UserDeidentifiedData {
    /** MongoDB document ID */
    @Id
    private String id;

    /** Reference to the original user data record */
    private String originalDataId;

    /** Timestamp when the data was de-identified */
    private LocalDateTime deidentifiedAt;

    /** Method used for de-identification */
    private String deidentificationMethod;

    /** Reason for de-identification */
    private String deidentificationReason;

    /** Flag indicating if the data can be re-identified */
    private boolean canBeReidentified;

    /** Expiration date for the de-identified data */
    private LocalDateTime expiresAt;

    /** Additional metadata about the de-identification process */
    private String metadata;
} 