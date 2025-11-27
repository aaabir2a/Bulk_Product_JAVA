# Bulk Product Upload REST API - Enterprise Grade

## 🏗️ Architecture Overview

This is a production-ready Spring Boot enterprise application implementing secure bulk product upload with JWT authentication, filesystem-based storage, and comprehensive error handling.

### Key Features
- ✅ JWT-based authentication & authorization
- ✅ Bulk product upload with multipart file handling
- ✅ Filesystem-based product storage with folder hierarchy
- ✅ Public image serving with direct browser access
- ✅ Dynamic product listing from filesystem
- ✅ Enterprise-grade exception handling
- ✅ Input validation & sanitization
- ✅ RESTful API design
- ✅ Comprehensive logging
- ✅ Rate limiting ready
- ✅ S3 migration path ready

## 📋 Technology Stack

- **Java**: 17+
- **Spring Boot**: 3.2.0
- **Spring Security**: 6.2.0
- **JWT**: io.jsonwebtoken (jjwt) 0.12.3
- **Validation**: Jakarta Validation API
- **Logging**: SLF4J + Logback
- **Build Tool**: Maven 3.8+
- **Database**: H2 (Development), PostgreSQL (Production-ready)

## 🗂️ Project Structure

```
bulk-product-upload-api/
├── src/
│   ├── main/
│   │   ├── java/com/enterprise/productupload/
│   │   │   ├── controller/           # REST Controllers
│   │   │   │   ├── AuthController.java
│   │   │   │   ├── ProductUploadController.java
│   │   │   │   └── ProductListController.java
│   │   │   ├── service/              # Business Logic
│   │   │   │   ├── AuthenticationService.java
│   │   │   │   ├── JwtService.java
│   │   │   │   ├── ProductStorageService.java
│   │   │   │   ├── FileSystemService.java
│   │   │   │   └── UserService.java
│   │   │   ├── repository/           # Data Access
│   │   │   │   └── UserRepository.java
│   │   │   ├── model/                # Domain Entities
│   │   │   │   ├── User.java
│   │   │   │   ├── Product.java
│   │   │   │   └── Role.java
│   │   │   ├── dto/                  # Data Transfer Objects
│   │   │   │   ├── request/
│   │   │   │   │   ├── AuthRequest.java
│   │   │   │   │   ├── RegisterRequest.java
│   │   │   │   │   └── ProductMetadata.java
│   │   │   │   └── response/
│   │   │   │       ├── AuthResponse.java
│   │   │   │       ├── ProductResponse.java
│   │   │   │       ├── BulkUploadResponse.java
│   │   │   │       └── ApiErrorResponse.java
│   │   │   ├── security/             # Security Configuration
│   │   │   │   ├── SecurityConfig.java
│   │   │   │   ├── JwtAuthenticationFilter.java
│   │   │   │   └── JwtAuthenticationEntryPoint.java
│   │   │   ├── config/               # Application Configuration
│   │   │   │   ├── ApplicationConfig.java
│   │   │   │   ├── WebConfig.java
│   │   │   │   └── StorageProperties.java
│   │   │   ├── exception/            # Exception Handling
│   │   │   │   ├── GlobalExceptionHandler.java
│   │   │   │   ├── InvalidImageException.java
│   │   │   │   ├── StorageException.java
│   │   │   │   ├── ProductNotFoundException.java
│   │   │   │   └── AuthenticationException.java
│   │   │   └── util/                 # Utilities
│   │   │       ├── FileNameSanitizer.java
│   │   │       ├── ProductIdGenerator.java
│   │   │       └── ImageValidator.java
│   │   └── resources/
│   │       ├── application.properties
│   │       ├── application-dev.properties
│   │       └── application-prod.properties
│   └── test/
│       └── java/com/enterprise/productupload/
│           ├── controller/
│           ├── service/
│           └── integration/
├── pom.xml
├── Dockerfile
└── docker-compose.yml
```

## 🚀 Quick Start

### Prerequisites
- Java 17 or higher
- Maven 3.8+
- 2GB disk space for product storage

### Installation

1. Clone the repository
```bash
git clone <repository-url>
cd bulk-product-upload-api
```

2. Build the project
```bash
mvn clean install
```

3. Run the application
```bash
mvn spring-boot:run
```

The API will be available at `http://localhost:8080`

## 📡 API Endpoints

### Authentication

#### Register User
```http
POST /api/v1/auth/register
Content-Type: application/json

{
  "username": "john.doe",
  "email": "john@example.com",
  "password": "SecurePass123!"
}
```

#### Login
```http
POST /api/v1/auth/login
Content-Type: application/json

{
  "username": "john.doe",
  "password": "SecurePass123!"
}
```

**Response:**
```json
{
  "token": "eyJhbGciOiJIUzI1NiIsInR5cCI6IkpXVCJ9...",
  "type": "Bearer",
  "expiresIn": 86400
}
```

### Product Operations (Requires Authentication)

#### Bulk Product Upload
```http
POST /api/v1/products/bulk-upload
Authorization: Bearer <token>
Content-Type: multipart/form-data

Form Data:
- files: [file1.jpg, file2.png, ...]
- metadata: [
    {
      "name": "Product 1",
      "description": "Description 1",
      "price": 99.99,
      "category": "Electronics"
    },
    {
      "name": "Product 2",
      "description": "Description 2",
      "price": 149.99,
      "category": "Accessories"
    }
  ]
```

**Response:**
```json
{
  "totalUploaded": 2,
  "successCount": 2,
  "failureCount": 0,
  "products": [
    {
      "productId": "PRD-1732701814123-ABC123",
      "name": "Product 1",
      "description": "Description 1",
      "price": 99.99,
      "category": "Electronics",
      "imageUrl": "http://localhost:8080/api/v1/products/PRD-1732701814123-ABC123/image",
      "uploadedAt": "2024-01-15T10:30:00Z"
    }
  ],
  "errors": []
}
```

#### List All Products
```http
GET /api/v1/products
Authorization: Bearer <token>
```

**Response:**
```json
{
  "totalProducts": 2,
  "products": [
    {
      "productId": "PRD-1732701814123-ABC123",
      "name": "Product 1",
      "description": "Description 1",
      "price": 99.99,
      "category": "Electronics",
      "imageUrl": "http://localhost:8080/api/v1/products/PRD-1732701814123-ABC123/image",
      "uploadedAt": "2024-01-15T10:30:00Z"
    }
  ]
}
```

#### Get Product Image
```http
GET /api/v1/products/{productId}/image
```

Direct browser access - no authentication required for public URLs.

## 🧪 Testing

### cURL Examples

**Register:**
```bash
curl -X POST http://localhost:8080/api/v1/auth/register \
  -H "Content-Type: application/json" \
  -d '{
    "username": "testuser",
    "email": "test@example.com",
    "password": "Test123!"
  }'
```

**Login:**
```bash
curl -X POST http://localhost:8080/api/v1/auth/login \
  -H "Content-Type: application/json" \
  -d '{
    "username": "testuser",
    "password": "Test123!"
  }'
```

**Bulk Upload:**
```bash
TOKEN="your-jwt-token-here"

curl -X POST http://localhost:8080/api/v1/products/bulk-upload \
  -H "Authorization: Bearer $TOKEN" \
  -F "files=@product1.jpg" \
  -F "files=@product2.png" \
  -F 'metadata=[
    {"name":"Laptop","description":"Gaming Laptop","price":1299.99,"category":"Electronics"},
    {"name":"Mouse","description":"Wireless Mouse","price":29.99,"category":"Accessories"}
  ]'
```

**List Products:**
```bash
curl -X GET http://localhost:8080/api/v1/products \
  -H "Authorization: Bearer $TOKEN"
```

### Unit Tests
```bash
mvn test
```

### Integration Tests
```bash
mvn verify
```

## 🔒 Security Features

1. **JWT Authentication**: Stateless token-based authentication
2. **Password Encryption**: BCrypt with strength 12
3. **CORS Configuration**: Configurable allowed origins
4. **Input Validation**: Jakarta Validation annotations
5. **File Type Validation**: Only PNG/JPG/JPEG allowed
6. **File Size Limits**: 10MB per file, 50MB total request
7. **Path Traversal Protection**: Sanitized file names
8. **SQL Injection Protection**: JPA/Hibernate parameterized queries

## 📊 Storage Structure

Products are stored in the following filesystem structure:

```
storage/
└── products/
    ├── PRD-1732701814123-ABC123/
    │   ├── metadata.json
    │   └── image.jpg
    ├── PRD-1732701814456-DEF456/
    │   ├── metadata.json
    │   └── image.png
    └── ...
```

Each product folder contains:
- `metadata.json`: Product information
- `image.[ext]`: Product image

## ⚙️ Configuration

### application.properties

Key configurations:
- `storage.location`: Base directory for product storage
- `storage.max-file-size`: Maximum file size (default: 10MB)
- `storage.max-request-size`: Maximum request size (default: 50MB)
- `jwt.secret`: JWT signing secret (change in production!)
- `jwt.expiration`: Token expiration time (default: 24 hours)

### Environment Variables

```bash
# Database
SPRING_DATASOURCE_URL=jdbc:postgresql://localhost:5432/productdb
SPRING_DATASOURCE_USERNAME=dbuser
SPRING_DATASOURCE_PASSWORD=dbpass

# JWT
JWT_SECRET=your-256-bit-secret-key-change-in-production
JWT_EXPIRATION=86400000

# Storage
STORAGE_LOCATION=/var/app/storage
```

## 🚀 Production Deployment

### Docker Deployment

```bash
# Build image
docker build -t bulk-product-api:latest .

# Run container
docker run -d \
  -p 8080:8080 \
  -v /data/products:/app/storage \
  -e JWT_SECRET=your-production-secret \
  bulk-product-api:latest
```

### Docker Compose

```bash
docker-compose up -d
```

## 📈 Scalability Recommendations

### Current Architecture (Filesystem)
- **Pros**: Simple, no external dependencies, fast local access
- **Cons**: Not horizontally scalable, backup complexity
- **Use Case**: Single-server deployments, development, small-scale production

### Migration to Cloud Storage (S3)

For horizontal scaling:

1. **Update `FileSystemService`** to use S3 SDK
2. **Configure S3 bucket** with public read access for images
3. **Update URL generation** to use S3 presigned URLs
4. **Enable CDN** (CloudFront) for image delivery
5. **Implement chunked uploads** for large files

**Estimated Migration Effort**: 2-3 days

### Database Considerations

Current: H2 (in-memory) for user data
Production: PostgreSQL with connection pooling

## 🔍 Monitoring & Logging

### Logging Levels
- **INFO**: API requests, business operations
- **WARN**: Validation failures, non-critical errors
- **ERROR**: System errors, storage failures

### Health Check
```http
GET /actuator/health
```

### Metrics
```http
GET /actuator/metrics
```

## 🛡️ Rate Limiting

Recommended implementation using Spring AOP:

```java
@RateLimit(requests = 100, per = "1m")
public ResponseEntity<?> bulkUpload(...)
```

Consider using:
- **Bucket4j** for in-memory rate limiting
- **Redis** for distributed rate limiting
- **API Gateway** (Kong, AWS API Gateway) for infrastructure-level limiting

## 📝 Future Enhancements

1. **Image Processing**: Thumbnail generation, compression
2. **Async Processing**: Queue-based upload processing
3. **Caching**: Redis cache for product listings
4. **Search**: Elasticsearch integration for product search
5. **Versioning**: Product image versioning
6. **Analytics**: Upload statistics, product views
7. **Notifications**: Webhook/email notifications on upload completion
8. **Multi-tenancy**: Isolated storage per organization

## 📄 License

Enterprise Internal Use

## 👥 Contact

For questions or support, contact the backend team.
# Bulk_Product_JAVA
