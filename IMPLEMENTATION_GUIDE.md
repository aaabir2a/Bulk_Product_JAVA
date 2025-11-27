# API Implementation Guide

## Overview
This document provides detailed implementation guidance for the Bulk Product Upload API.

## Table of Contents
1. [Project Setup](#project-setup)
2. [Authentication Flow](#authentication-flow)
3. [Product Upload Flow](#product-upload-flow)
4. [Error Handling](#error-handling)
5. [Best Practices](#best-practices)
6. [Migration to Cloud Storage](#migration-to-cloud-storage)

---

## Project Setup

### Prerequisites
- Java 17 or higher
- Maven 3.8+
- PostgreSQL (for production) or H2 (for development)
- 2GB free disk space

### Building the Project
```bash
# Clone repository
git clone <repository-url>
cd bulk-product-upload-api

# Build with Maven
mvn clean install

# Run tests
mvn test

# Run application
mvn spring-boot:run
```

### Using Docker
```bash
# Build and run with Docker Compose
docker-compose up -d

# View logs
docker-compose logs -f app

# Stop
docker-compose down
```

---

## Authentication Flow

### Registration Flow

```mermaid
sequenceDiagram
    participant Client
    participant API
    participant Database
    participant JWT Service
    
    Client->>API: POST /api/v1/auth/register
    API->>API: Validate input
    API->>Database: Check username/email exists
    Database-->>API: Not exists
    API->>API: Hash password (BCrypt)
    API->>Database: Save user
    Database-->>API: User created
    API->>JWT Service: Generate token
    JWT Service-->>API: JWT token
    API-->>Client: 201 Created + token
```

### Login Flow

```mermaid
sequenceDiagram
    participant Client
    participant API
    participant Database
    participant JWT Service
    
    Client->>API: POST /api/v1/auth/login
    API->>Database: Find user by username
    Database-->>API: User found
    API->>API: Verify password (BCrypt)
    API->>JWT Service: Generate token
    JWT Service-->>API: JWT token
    API->>Database: Update last login
    API-->>Client: 200 OK + token
```

### Usage Example
```bash
# Register
TOKEN=$(curl -X POST http://localhost:8080/api/v1/auth/register \
  -H "Content-Type: application/json" \
  -d '{
    "username": "john.doe",
    "email": "john@example.com",
    "password": "SecurePass123!"
  }' | jq -r '.token')

# Use token
curl -X GET http://localhost:8080/api/v1/products \
  -H "Authorization: Bearer $TOKEN"
```

---

## Product Upload Flow

### Bulk Upload Architecture

```mermaid
graph TD
    A[Client] -->|Multipart Request| B[Controller]
    B -->|Validate| C[ProductStorageService]
    C -->|For each file| D{Validate Image}
    D -->|Valid| E[Generate Product ID]
    D -->|Invalid| F[Add Error]
    E --> G[Create Folder]
    G --> H[Store Image]
    H --> I[Store Metadata JSON]
    I --> J[Generate URL]
    J --> K[Add Success]
    F --> L{More files?}
    K --> L
    L -->|Yes| D
    L -->|No| M[Return Response]
    M --> A
```

### Storage Structure
```
storage/
└── products/
    ├── PRD-1732701814123-ABC123/
    │   ├── metadata.json          # Product metadata
    │   └── image.jpg              # Product image
    ├── PRD-1732701814456-DEF456/
    │   ├── metadata.json
    │   └── image.png
    └── ...
```

### Metadata JSON Format
```json
{
  "productId": "PRD-1732701814123-ABC123",
  "name": "Gaming Laptop",
  "description": "High-performance gaming laptop",
  "price": 1299.99,
  "category": "Electronics",
  "imageFilename": "image.jpg",
  "imageExtension": "jpg",
  "imageUrl": "http://localhost:8080/api/v1/products/PRD-1732701814123-ABC123/image",
  "fileSize": 2457600,
  "contentType": "image/jpeg",
  "uploadedAt": "2024-01-15T10:30:00Z",
  "uploadedBy": "john.doe",
  "additionalMetadata": {
    "sku": "LAPTOP-001",
    "brand": "TechBrand",
    "weight": 2.5,
    "stockQuantity": 50
  }
}
```

---

## Error Handling

### Standard Error Response
```json
{
  "status": 400,
  "error": "Validation Failed",
  "message": "Invalid request parameters",
  "details": "Additional error details",
  "path": "/api/v1/products/bulk-upload",
  "timestamp": "2024-01-15T10:30:00Z",
  "traceId": "A7B3C9D2",
  "fieldErrors": [
    {
      "field": "price",
      "rejectedValue": -10,
      "message": "Price must be greater than 0"
    }
  ]
}
```

### Common Error Codes

| Code | Description | HTTP Status |
|------|-------------|-------------|
| `INVALID_IMAGE` | Invalid image format or corrupted | 400 |
| `FILE_TOO_LARGE` | File exceeds size limit | 400 |
| `STORAGE_ERROR` | Filesystem operation failed | 500 |
| `PRODUCT_NOT_FOUND` | Product doesn't exist | 404 |
| `AUTHENTICATION_FAILED` | Invalid credentials | 401 |
| `USERNAME_EXISTS` | Username already taken | 400 |

---

## Best Practices

### 1. Security

**JWT Secret Management**
```bash
# Generate secure secret (256-bit)
openssl rand -base64 64

# Set in environment variable
export JWT_SECRET="your-generated-secret"
```

**Password Requirements**
- Minimum 8 characters
- At least one uppercase letter
- At least one lowercase letter
- At least one digit
- At least one special character

### 2. Image Upload

**Client-Side Validation**
```javascript
function validateImage(file) {
  // Check file type
  const validTypes = ['image/jpeg', 'image/png'];
  if (!validTypes.includes(file.type)) {
    throw new Error('Invalid file type');
  }
  
  // Check file size (10MB max)
  const maxSize = 10 * 1024 * 1024;
  if (file.size > maxSize) {
    throw new Error('File too large');
  }
  
  return true;
}
```

**FormData Construction**
```javascript
const formData = new FormData();

// Add files
files.forEach(file => {
  formData.append('files', file);
});

// Add metadata as JSON string
const metadata = [
  {
    name: 'Product 1',
    description: 'Description',
    price: 99.99,
    category: 'Electronics'
  }
];
formData.append('metadata', JSON.stringify(metadata));

// Send request
fetch('http://localhost:8080/api/v1/products/bulk-upload', {
  method: 'POST',
  headers: {
    'Authorization': `Bearer ${token}`
  },
  body: formData
});
```

### 3. Performance Optimization

**Batch Processing**
- Maximum 100 products per request
- Use pagination for listing (future enhancement)
- Implement caching for frequently accessed products

**File Size Limits**
- Per file: 10MB
- Per request: 50MB
- Adjust in `application.properties` if needed

### 4. Monitoring

**Logging Levels**
```properties
# Development
logging.level.com.enterprise.productupload=DEBUG

# Production
logging.level.com.enterprise.productupload=INFO
logging.level.root=WARN
```

**Health Check Monitoring**
```bash
# Basic health check
curl http://localhost:8080/actuator/health

# Detailed health (requires authentication)
curl http://localhost:8080/actuator/health \
  -H "Authorization: Bearer $TOKEN"
```

---

## Migration to Cloud Storage

### Current: Filesystem Storage

**Pros:**
- Simple implementation
- No external dependencies
- Fast local access
- No additional costs

**Cons:**
- Not horizontally scalable
- Backup complexity
- Single point of failure

### Future: Amazon S3 Storage

**Implementation Steps:**

1. **Add S3 Dependencies**
```xml
<dependency>
    <groupId>com.amazonaws</groupId>
    <artifactId>aws-java-sdk-s3</artifactId>
    <version>1.12.529</version>
</dependency>
```

2. **Create S3StorageService**
```java
@Service
public class S3StorageService {
    
    @Value("${aws.s3.bucket-name}")
    private String bucketName;
    
    private final AmazonS3 s3Client;
    
    public String uploadFile(MultipartFile file, String key) {
        ObjectMetadata metadata = new ObjectMetadata();
        metadata.setContentType(file.getContentType());
        metadata.setContentLength(file.getSize());
        
        s3Client.putObject(new PutObjectRequest(
            bucketName, 
            key, 
            file.getInputStream(), 
            metadata
        ).withCannedAcl(CannedAccessControlList.PublicRead));
        
        return s3Client.getUrl(bucketName, key).toString();
    }
}
```

3. **Update Configuration**
```properties
# AWS S3 Configuration
aws.s3.bucket-name=product-images
aws.s3.region=us-east-1
aws.access-key-id=${AWS_ACCESS_KEY_ID}
aws.secret-access-key=${AWS_SECRET_ACCESS_KEY}
```

4. **Benefits**
- Horizontal scalability
- Built-in redundancy
- CDN integration (CloudFront)
- Automatic backups
- Pay-as-you-grow pricing

**Estimated Migration Time:** 2-3 days

---

## Rate Limiting

### Implementation with Bucket4j

```java
// Add dependency
<dependency>
    <groupId>com.github.vladimir-bukhtoyarov</groupId>
    <artifactId>bucket4j-core</artifactId>
    <version>8.1.0</version>
</dependency>

// Rate limit configuration
@Component
public class RateLimitInterceptor implements HandlerInterceptor {
    
    private final Map<String, Bucket> buckets = new ConcurrentHashMap<>();
    
    @Override
    public boolean preHandle(HttpServletRequest request, 
                            HttpServletResponse response, 
                            Object handler) {
        String username = getCurrentUsername(request);
        Bucket bucket = resolveBucket(username);
        
        if (bucket.tryConsume(1)) {
            return true;
        }
        
        response.setStatus(429);
        return false;
    }
    
    private Bucket resolveBucket(String username) {
        return buckets.computeIfAbsent(username, key -> {
            Bandwidth limit = Bandwidth.classic(100, 
                Refill.intervally(100, Duration.ofMinutes(1)));
            return Bucket.builder()
                .addLimit(limit)
                .build();
        });
    }
}
```

---

## Conclusion

This API provides a solid foundation for bulk product management with:
- ✅ Enterprise-grade security (JWT)
- ✅ Scalable architecture
- ✅ Comprehensive error handling
- ✅ Production-ready patterns
- ✅ Easy cloud migration path

For questions or support, contact the backend team.
