package com.kchange.dataretention.model;

import lombok.Data;
import org.springframework.data.annotation.Id;
import org.springframework.data.mongodb.core.mapping.Document;
import java.time.LocalDateTime;
import java.util.List;
import java.util.Map;

/**
 * Represents a user data record that is subject to retention policies.
 * This class stores information about user data that needs to be retained for a specific period
 * and may need to be de-identified after a certain time.
 */
@Data
@Document(collection = "User")
public class UserRetentionData {
    /** MongoDB document ID */
    @Id
    private String id;

    /** Keycloak user ID */
    private String keyCloakUserId;

    /** Login type (e.g., email, phone, social) */
    private String loginType;

    /** User's first name */
    private String firstName;

    /** User's last name */
    private String lastName;

    /** User's username */
    private String userName;

    /** User's email address */
    private String emailAddress;

    /** Email verification status */
    private String emailStatus;

    /** User account status (ACTIVE, INACTIVE, SUSPENDED) */
    private String status;

    /** Account type (INDIVIDUAL, BUSINESS, ENTERPRISE) */
    private String accountType;

    /** Flag indicating if user is a guest */
    private boolean isGuest;

    /** Authorized device information */
    private Map<String, Object> authorizedDevice;

    /** Package/subscription information */
    private Map<String, Object> packageInfo;

    /** User subscriptions */
    private List<Map<String, Object>> subscriptions;

    /** Location information */
    private Map<String, Object> location;

    /** External system user ID */
    private String externalUserId;

    /** Push notification tokens */
    private List<String> pushTokens;

    /** Terms and policy versions accepted by user */
    private List<Map<String, Object>> termsPolicyVersion;

    /** Account creation timestamp */
    private LocalDateTime createdDate;

    /** Last modification timestamp */
    private LocalDateTime lastModifiedDate;

    /** Original class name for deserialization */
    private String className;

    /** The actual content of the data record */
    private String content;

    /** Timestamp when the record expires and should be processed */
    private LocalDateTime expiresAt;

    /** Flag indicating if the record has been archived */
    private boolean archived;

    /** Timestamp when the record was deleted */
    private LocalDateTime deletedAt;

    /** Username of the user who deleted the record */
    private String deletedBy;

    /** Additional user information */
    private String userInfo;

    /** Additional metadata */
    private String metadata;
    
    /** Flag indicating if the record is retained for investigation purposes */
    private boolean isRetainedForInvestigation;

    /** Date when the retention period ends */
    private LocalDateTime retentionEndDate;

    /** Flag indicating if the record has been de-identified */
    private boolean isDeidentified;

    /** Reference to the de-identified version of this record */
    private String deidentifiedId;

    /** Reason for retention (if applicable) */
    private String retentionReason;

    /** Data sensitivity level (HIGH, MEDIUM, LOW) */
    private String sensitivityLevel;

    /** Data category (PERSONAL, FINANCIAL, HEALTH, etc.) */
    private String dataCategory;

    /** Last access timestamp */
    private LocalDateTime lastAccessedAt;

    /** Number of times the data has been accessed */
    private int accessCount;

    /** Source system of the data */
    private String sourceSystem;

    /** Data version number */
    private int version;

    /** Data owner (department/team) */
    private String dataOwner;

    /** Compliance requirements */
    private List<String> complianceRequirements;
} 