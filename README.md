# Kira Notification Service 🚀

A high-performance, enterprise-grade notification microservice built with Spring Boot, designed to handle multi-channel notifications at scale.

## 🌟 Features

### Core Capabilities
- **Multi-Channel Notifications**: Email, SMS, Push notifications
- **Event-Driven Architecture**: Kafka-based asynchronous processing
- **High Availability**: Circuit breakers, retries, and failover mechanisms
- **Real-time Processing**: Instant notification delivery with DLQ support
- **Scalable Design**: Horizontal scaling with load balancing

### Technical Stack
- **Framework**: Spring Boot 3.5.5 with Spring Cloud
- **Messaging**: Apache Kafka with consumer groups
- **Database**: MongoDB for persistence, Redis for caching
- **Security**: JWT authentication with role-based access
- **Monitoring**: Actuator endpoints, metrics, and health checks
- **Communication**: Twilio SMS, SMTP email integration

### Advanced Features
- **Dead Letter Queue (DLQ)**: Failed message handling and retry mechanisms
- **Rate Limiting**: Configurable notification throttling
- **Circuit Breaker**: Resilience4j for fault tolerance
- **Caching**: Redis-based performance optimization
- **Async Processing**: Non-blocking notification delivery
- **Admin Controls**: Bulk operations and system management

## 🏗️ Architecture

```
┌─────────────────┐    ┌──────────────────┐    ┌─────────────────┐
│   API Gateway   │───▶│ Notification API │───▶│   Kafka Topics  │
└─────────────────┘    └──────────────────┘    └─────────────────┘
                                │                        │
                                ▼                        ▼
┌─────────────────┐    ┌──────────────────┐    ┌─────────────────┐
│ Customer/Vendor │    │   MongoDB Store  │    │ Event Consumers │
│    Services     │    │                  │    │                 │
└─────────────────┘    └──────────────────┘    └─────────────────┘
                                                         │
                                                         ▼
                               ┌─────────────────────────────────────┐
                               │        Channel Providers            │
                               │  ┌─────────┐ ┌─────────┐ ┌────────┐ │
                               │  │  Email  │ │   SMS   │ │  Push  │ │
                               │  └─────────┘ └─────────┘ └────────┘ │
                               └─────────────────────────────────────┘
```

## 🚀 Quick Start

### Prerequisites
- Java 21+
- Docker & Docker Compose
- Maven 3.9+

### Local Development Setup

1. **Clone and Setup**
```bash
git clone https://gitlab.com/sumeetkb/kira-microservices-backend.git
cd kira-microservices-backend
git checkout dev-soumyadeep
```

2. **Start Infrastructure**
```bash
docker-compose up -d
```

3. **Run Application**
```bash
mvn spring-boot:run
```

4. **Verify Setup**
- API: http://localhost:8080/actuator/health
- Swagger: http://localhost:8080/swagger-ui.html

## 📋 API Endpoints

### Notification Management
```http
POST   /api/notifications/send          # Send notification
GET    /api/notifications               # Query notifications
GET    /api/notifications/{id}          # Get notification details
PUT    /api/notifications/{id}/retry    # Retry failed notification
```

### Event Processing
```http
POST   /api/events/publish              # Publish custom event
GET    /api/events/status               # Event processing status
```

### Admin Operations
```http
GET    /api/admin/metrics               # System metrics
POST   /api/admin/cache/clear           # Clear cache
GET    /api/admin/dlq                   # Dead letter queue status
POST   /api/admin/dlq/retry             # Retry DLQ messages
```

## ⚙️ Configuration

### Environment Variables
```bash
# Database
MONGODB_URI=mongodb://localhost:27017/kira_notifications
REDIS_HOST=localhost
REDIS_PORT=6379

# Messaging
KAFKA_BOOTSTRAP_SERVERS=localhost:9092

# External Services
TWILIO_ACCOUNT_SID=your_account_sid
TWILIO_AUTH_TOKEN=your_auth_token
TWILIO_PHONE_NUMBER=your_phone_number

# Email
SPRING_MAIL_HOST=smtp.gmail.com
SPRING_MAIL_USERNAME=your_email
SPRING_MAIL_PASSWORD=your_app_password
```

### Kafka Topics
- `customer.events` - Customer lifecycle events
- `order.events` - Order processing events
- `payment.events` - Payment notifications
- `product.events` - Product updates
- `system.events` - System alerts
- `*.DLT` - Dead letter topics for failed messages

## 🔧 Development

### Project Structure
```
src/main/java/com/example/kira/notificationservice/
├── config/          # Configuration classes
├── controller/      # REST API controllers
├── service/         # Business logic services
├── kafka/           # Kafka consumers and producers
├── data/            # Data models and DTOs
├── security/        # Authentication and authorization
└── utility/         # Helper utilities
```

### Key Components
- **EventConsumer**: Processes Kafka events
- **NotificationService**: Core notification logic
- **ChannelProviders**: Email, SMS, Push implementations
- **DlqService**: Dead letter queue management
- **CacheService**: Redis caching operations

### Testing
```bash
mvn test                    # Run unit tests
mvn integration-test        # Run integration tests
mvn verify                  # Full test suite
```

## 📊 Monitoring & Observability

### Health Checks
- `/actuator/health` - Application health
- `/actuator/metrics` - Performance metrics
- `/actuator/prometheus` - Prometheus metrics

### Logging
- **File**: `logs/kira-notificationservice.log`
- **Format**: Structured JSON logging
- **Levels**: Configurable per package
- **Rotation**: Size and time-based

### Metrics
- Notification delivery rates
- Channel-specific success rates
- Processing latency
- Error rates and types

## 🔒 Security

### Authentication
- JWT-based authentication
- Role-based access control (ADMIN, CUSTOMER, VENDOR)
- Secure API endpoints

### Data Protection
- Encrypted sensitive data
- PII handling compliance
- Audit logging

### Security Implementation (Latest Update)

#### JWT Authentication Filter
- **Custom JWT Filter**: Validates JWT tokens on every request
- **Token Parsing**: Extracts customer ID and role from JWT claims
- **Security Context**: Sets authentication context for downstream processing
- **Error Handling**: Graceful handling of invalid/expired tokens

#### Role-Based Access Control
- **Method-Level Security**: `@PreAuthorize` annotations on sensitive endpoints
- **Admin Endpoints**: `/api/admin/**`, `/api/cache/**`, `/api/dlq/**` restricted to ADMIN role
- **Notification Management**: Resend operations require ADMIN privileges
- **Public Endpoints**: Health checks and API documentation remain accessible

#### Security Configuration
- **Stateless Sessions**: JWT-based authentication without server-side sessions
- **CORS Support**: Configurable cross-origin resource sharing
- **CSRF Protection**: Disabled for API-only service
- **Authorization Rules**: Hierarchical security rules with role-based access

#### MongoDB Auditing
- **Audit Fields**: Automatic tracking of created/modified timestamps and users
- **JWT Integration**: User identification from JWT token for audit trails
- **Error Resilience**: Graceful fallback when JWT context is unavailable

#### External Service Integration
- **CustomerServiceClient**: Feign client for customer service communication
- **Service-to-Service**: Secure inter-service communication patterns
- **Circuit Breaker**: Resilience4j integration for external service calls

## 🚀 Deployment

### Docker
```bash
docker build -t kira-notification-service .
docker run -p 8080:8080 kira-notification-service
```

### Production Considerations
- Environment-specific configurations
- Database connection pooling
- Kafka cluster setup
- Load balancer configuration
- Monitoring and alerting

## 📝 Recent Updates

### Latest Release (v1.2.0) - Enterprise Security Implementation

#### 🔐 Security Enhancements
- **JWT Authentication**: Complete JWT-based authentication system with token validation
- **Role-Based Access**: Implemented `@PreAuthorize` annotations for method-level security
- **Security Filter Chain**: Custom JWT authentication filter with proper error handling
- **MongoDB Auditing**: Automatic audit trails with JWT-based user identification

#### 🔧 Technical Improvements
- **Spring Boot Update**: Upgraded to version 3.5.5 for latest security patches
- **Circular Dependency Fix**: Resolved security configuration circular dependencies
- **Error Handling**: Enhanced error handling and logging throughout the application
- **External Integration**: Added CustomerServiceClient for microservice communication

#### 📦 Infrastructure Updates
- **Docker Scripts**: Added template management scripts for MongoDB operations
- **Configuration**: Updated application.yml with security-related configurations
- **Dependency Management**: Updated Maven dependencies for security compliance

#### 📊 Code Quality
- **Clean Architecture**: Improved separation of concerns in security layer
- **Documentation**: Enhanced inline documentation and code comments
- **Testing**: Maintained test coverage while implementing security features

## 🤝 Contributing

1. Fork the repository
2. Create feature branch (`git checkout -b feature/amazing-feature`)
3. Commit changes (`git commit -m 'Add amazing feature'`)
4. Push to branch (`git push origin feature/amazing-feature`)
5. Open merge request

## 📝 License

This project is licensed under the MIT License - see the [LICENSE](LICENSE) file for details.

## 🆘 Support

- **Documentation**: [Wiki](https://gitlab.com/sumeetkb/kira-microservices-backend/-/wikis/home)
- **Issues**: [GitLab Issues](https://gitlab.com/sumeetkb/kira-microservices-backend/-/issues)
- **Contact**: [Team Email](mailto:team@kira.com)

---

**Built with ❤️ by the Kira Team**