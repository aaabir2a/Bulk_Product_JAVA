# Bulk Product Upload REST API

A production-ready Spring Boot REST API for bulk product uploads with JWT authentication and secure file handling.

## Design Decisions

### Architecture
- **Layered Architecture**: Controllers → Services → Repositories for clear separation of concerns
- **DTOs**: Separate request/response objects to decouple API from internal models
- **JWT Authentication**: Stateless authentication using JSON Web Tokens
- **File System Storage**: Simple, reliable local file storage with organized folder structure

### Security
- **JWT-based Auth**: Secure token-based authentication with BCrypt password hashing
- **Password Validation**: Strong password requirements (uppercase, lowercase, digit, special char)
- **Filename Sanitization**: Protection against path traversal attacks
- **Image Validation**: MIME type and content verification for uploaded images
- **CORS Configuration**: Controlled cross-origin access

### Technology Stack
- **Spring Boot 3.2.0**: Modern Java framework with excellent ecosystem
- **Java 21 (LTS)**: Latest long-term support version for stability and performance
- **Spring Security 6**: Industry-standard security framework
- **JPA/Hibernate**: Object-relational mapping for database operations
- **H2/PostgreSQL**: H2 for development, PostgreSQL for production
- **JJWT 0.12.3**: JWT token generation and validation
- **Maven**: Dependency management and build tool

### API Design
- **RESTful Endpoints**: Standard HTTP methods and status codes
- **OpenAPI/Swagger**: Auto-generated interactive API documentation
- **Multipart Upload**: Handles file + JSON metadata in single request
- **Atomic Operations**: All-or-nothing approach for batch uploads with rollback
- **Public Image Access**: Images accessible without authentication via `/products/{id}/image`

---

## How to Run

### Prerequisites
- Java 21 (LTS)
- Maven 3.6+

### Quick Start

1. **Clone and navigate to the project**
   ```bash
   cd bulk-product-upload-api
   ```

2. **Build the project**
   ```bash
   mvn clean package -DskipTests
   ```

3. **Run the application**
   ```bash
   mvn spring-boot:run
   ```
   
   Or run the JAR directly:
   ```bash
   java -jar target/bulk-product-upload-api-1.0.0.jar
   ```

4. **Access the API**
   - Base URL: http://localhost:8080
   - Swagger UI: http://localhost:8080/swagger-ui.html
   - API Docs: http://localhost:8080/v3/api-docs
   - Health: http://localhost:8080/actuator/health

### Using Docker

```bash
# Build and run with Docker Compose
docker-compose up --build

# Or build Docker image
docker build -t product-upload-api .
docker run -p 8080:8080 product-upload-api
```

### Configuration

Default configuration uses H2 in-memory database. For PostgreSQL:

1. Update `application.yml`:
   ```yaml
   spring:
     profiles:
       active: prod
   ```

2. Configure database connection in `application-prod.yml`

### Test the API

1. **Register a user**
   ```bash
   curl -X POST http://localhost:8080/api/v1/auth/register \
     -H "Content-Type: application/json" \
     -d '{
       "username": "testuser",
       "email": "test@example.com",
       "password": "Test123!"
     }'
   ```

2. **Login to get JWT token**
   ```bash
   curl -X POST http://localhost:8080/api/v1/auth/login \
     -H "Content-Type: application/json" \
     -d '{
       "username": "testuser",
       "password": "Test123!"
     }'
   ```

3. **Upload products** (use token from login)
   ```bash
   curl -X POST http://localhost:8080/api/v1/products/bulk-upload \
     -H "Authorization: Bearer YOUR_JWT_TOKEN" \
     -F "files=@product1.jpg" \
     -F "files=@product2.jpg" \
     -F 'metadata=[{"name":"Product 1","price":99.99,"category":"Electronics","sku":"SKU-001"}]'
   ```

### Helper Scripts

- `test-api.sh` - Automated API testing script
- `quick-start.sh` - Interactive menu for common tasks

---

## Project Structure

```
src/main/java/com/enterprise/productupload/
├── controller/         # REST API endpoints
├── service/           # Business logic
├── repository/        # Database access
├── model/             # Entity classes
├── dto/               # Data transfer objects
├── config/            # Configuration classes
├── security/          # Security & JWT handling
├── util/              # Utility classes
└── exception/         # Exception handling
```

---

## Key Features

✅ JWT Authentication  
✅ Bulk Product Upload  
✅ File Validation (Type, Size, Content)  
✅ Atomic Operations with Rollback  
✅ Public Image URLs  
✅ Pagination Support  
✅ Swagger Documentation  
✅ Exception Handling  
✅ CORS Configuration  

---

## Default Credentials

For testing with H2 database (in-memory):
- Register new users via `/api/v1/auth/register`
- No default credentials (fresh start)

---

## Storage Location

Uploaded files are stored in: `./uploads/`

Folder structure:
```
uploads/
└── {username}/
    └── {productId}/
        └── image.{ext}
```

---

## API Endpoints

| Method | Endpoint | Description | Auth Required |
|--------|----------|-------------|---------------|
| POST | `/api/v1/auth/register` | Register user | No |
| POST | `/api/v1/auth/login` | Login | No |
| POST | `/api/v1/products/bulk-upload` | Upload products | Yes |
| GET | `/api/v1/products` | List all products | Yes |
| GET | `/api/v1/products/{id}` | Get product by ID | Yes |
| GET | `/api/v1/products/{id}/image` | Get product image | No |
| DELETE | `/api/v1/products/{id}` | Delete product | Yes |

---

## Troubleshooting

### Java Version Issues
If you see compilation errors, ensure Java 21 is active:
```bash
java -version  # Should show "21.x.x"

# Switch Java version (Ubuntu/Debian)
sudo update-alternatives --config java
```

### Port Already in Use
Change the port in `application.yml`:
```yaml
server:
  port: 8081
```

### Storage Permissions
Ensure write permissions for uploads directory:
```bash
chmod -R 755 ./uploads
```

---

**Built with ❤️ using Spring Boot 3.2.0 and Java 21**
