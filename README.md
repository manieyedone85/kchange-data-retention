# Data Retention System

A Spring Boot application that implements a data retention and de-identification system using MongoDB. This system manages the lifecycle of data records, including retention periods, archiving, and de-identification of sensitive information.

## Features

- **Data Retention Management**: Automatically processes data based on retention policies and status
- **De-identification**: Removes personal information from data while maintaining referential integrity
- **Distributed Locking**: Ensures thread-safe operations across multiple instances using MongoDB
- **Scheduled Processing**: Runs retention processes at configurable intervals
- **Investigation Support**: Maintains archived data for investigation purposes
- **MongoDB Integration**: Uses MongoDB for data storage and distributed locking

## Prerequisites

- Java 21 or higher
- Maven 3.6 or higher
- MongoDB 4.4 or higher

## Getting Started

1. **Clone the repository**
   ```bash
   git clone <repository-url>
   cd data-retention
   ```

2. **Configure MongoDB**
   - Ensure MongoDB is running on localhost:27017
   - The application will create necessary collections automatically

3. **Build the project**
   ```bash
   mvn clean install
   ```

4. **Run the application**
   ```bash
   mvn spring-boot:run
   ```

## Configuration

The application can be configured through `application.properties` or environment variables:

```properties
# MongoDB Configuration
spring.data.mongodb.uri=${SPRING_DATA_MONGODB_URI:mongodb://localhost:27017/kchange}
spring.data.mongodb.auto-index-creation=${SPRING_DATA_MONGODB_AUTO_INDEX_CREATION:true}

# Logging Configuration
logging.level.com.kchange.dataretention=DEBUG
logging.level.org.springframework.data.mongodb.core.MongoTemplate=DEBUG
logging.level.org.springframework.data.mongodb.repository.query=DEBUG
logging.level.org.mongodb.driver=DEBUG
logging.pattern.console=%d{yyyy-MM-dd HH:mm:ss} [%thread] %-5level %logger{36} - %msg%n

# Scheduler Configuration
spring.task.scheduling.pool.size=2
app.scheduler.data-retention.cron=${DATA_RETENTION_CRON:0 * * * * *}

# Retention Configuration
app.retention.period-days=${RETENTION_PERIOD_DAYS:180}

# Application Configuration
spring.main.allow-bean-definition-overriding=true
```

### Environment Variables

- `SPRING_DATA_MONGODB_URI`: MongoDB connection URI
- `SPRING_DATA_MONGODB_AUTO_INDEX_CREATION`: Enable/disable auto-index creation
- `DATA_RETENTION_CRON`: Cron expression for data retention scheduler
- `RETENTION_PERIOD_DAYS`: Number of days to retain data

## Project Structure

```
src/main/java/com/kchange/dataretention/
├── config/           # Configuration classes
├── lock/            # Distributed locking implementation
├── model/           # Data models
├── repository/      # MongoDB repositories
├── scheduler/       # Scheduled tasks
└── service/         # Business logic
```

## Key Components

### Data Models

- **UserRetentionData**: Represents user data subject to retention policies
- **UserDeidentifiedData**: Stores de-identified versions of user data

### Services

- **DataRetentionService**: Core service handling data retention logic
- **MongoDistributedLock**: Implements distributed locking mechanism using MongoDB

### Schedulers

- **DataRetentionScheduler**: Triggers retention processes based on configured cron expression

## Data Retention Process

1. **Status Check**: System checks for data with "DELETED" status
2. **Processing**: Data is processed based on retention policies
3. **De-identification**: After retention period, personal data is removed
4. **Finalization**: Non-retained data is permanently deleted

## Distributed Locking

The system uses MongoDB for distributed locking to ensure only one instance processes data at a time:

- Locks are automatically renewed to prevent expiration
- Each lock has a unique ID to prevent accidental unlocking
- Expired locks are automatically cleaned up
- Lock operations are logged for monitoring

## Logging

The application uses SLF4J for logging with the following levels:
- DEBUG: Detailed operational information
- INFO: General operational information
- ERROR: Error conditions and exceptions

## Security Considerations

- Personal data is de-identified after retention period
- Access to retained data requires proper authorization
- Distributed locking prevents concurrent processing issues
- MongoDB authentication and authorization are supported

## Contributing

1. Fork the repository
2. Create a feature branch
3. Commit your changes
4. Push to the branch
5. Create a Pull Request

## License

This project is licensed under the MIT License - see the LICENSE file for details.

## Support

For support, please open an issue in the repository or contact the maintainers. 