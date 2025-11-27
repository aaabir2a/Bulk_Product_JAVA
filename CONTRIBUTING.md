# Contributing to Bulk Product Upload API

Thank you for your interest in contributing to this project! This document provides guidelines and instructions for contributing.

---

## Table of Contents

1. [Code of Conduct](#code-of-conduct)
2. [Getting Started](#getting-started)
3. [Development Setup](#development-setup)
4. [Coding Standards](#coding-standards)
5. [Branch Strategy](#branch-strategy)
6. [Commit Guidelines](#commit-guidelines)
7. [Testing Requirements](#testing-requirements)
8. [Pull Request Process](#pull-request-process)
9. [Code Review Guidelines](#code-review-guidelines)

---

## Code of Conduct

- Be respectful and constructive
- Focus on the code, not the person
- Accept constructive criticism gracefully
- Prioritize security and quality
- Document your changes thoroughly

---

## Getting Started

### Prerequisites

Before you begin, ensure you have:
- Java 17 or higher
- Maven 3.8+
- Git
- Your favorite IDE (IntelliJ IDEA recommended)
- Docker (optional, for integration testing)

### Fork and Clone

```bash
# Fork the repository on your version control platform

# Clone your fork
git clone <your-fork-url>
cd bulk-product-upload-api

# Add upstream remote
git remote add upstream <original-repo-url>
```

---

## Development Setup

### 1. Install Dependencies

```bash
mvn clean install
```

### 2. Configure Environment

Copy the example environment file:
```bash
cp .env.example .env
```

Edit `.env` with your local settings.

### 3. Run the Application

```bash
mvn spring-boot:run
```

### 4. Verify Setup

- Application: http://localhost:8080
- Swagger UI: http://localhost:8080/swagger-ui.html
- H2 Console: http://localhost:8080/h2-console

---

## Coding Standards

### Java Code Style

We follow the **Google Java Style Guide** with minor modifications:

#### Formatting
- **Indentation**: 4 spaces (not tabs)
- **Line length**: 120 characters maximum
- **Braces**: K&R style (opening brace on same line)

#### Naming Conventions
- **Classes**: PascalCase (`ProductStorageService`)
- **Methods**: camelCase (`uploadProduct`)
- **Constants**: UPPER_SNAKE_CASE (`MAX_FILE_SIZE`)
- **Variables**: camelCase (`productId`)
- **Packages**: lowercase (`com.enterprise.productupload`)

#### Example
```java
public class ProductStorageService {
    private static final int MAX_FILE_SIZE = 10485760;
    
    public ProductResponse uploadProduct(MultipartFile file) {
        String productId = ProductIdGenerator.generate();
        // Implementation
        return response;
    }
}
```

### Documentation

#### JavaDoc Requirements

All public classes and methods must have JavaDoc:

```java
/**
 * Service for product storage operations.
 * Handles bulk product upload and retrieval.
 * 
 * @author Your Name
 * @version 1.0
 */
@Service
public class ProductStorageService {
    
    /**
     * Upload a single product.
     * 
     * @param file image file to upload
     * @param metadata product metadata
     * @return product response with URL
     * @throws InvalidImageException if image validation fails
     * @throws StorageException if storage operation fails
     */
    public ProductResponse uploadProduct(MultipartFile file, ProductMetadata metadata) {
        // Implementation
    }
}
```

### Spring Boot Conventions

#### Dependency Injection
- Use **constructor injection** (required dependencies)
- Use `@RequiredArgsConstructor` from Lombok
- Avoid field injection

```java
@Service
@RequiredArgsConstructor
public class ProductStorageService {
    private final FileSystemService fileSystemService;
    private final ImageValidator imageValidator;
}
```

#### Controller Design
- Use `@RestController` for REST APIs
- Use `@RequestMapping` for base paths
- Return `ResponseEntity<T>` for explicit status codes
- Include OpenAPI annotations

```java
@RestController
@RequestMapping("/api/v1/products")
@RequiredArgsConstructor
public class ProductController {
    
    @PostMapping
    @Operation(summary = "Create product")
    public ResponseEntity<ProductResponse> createProduct(@Valid @RequestBody ProductRequest request) {
        ProductResponse response = productService.create(request);
        return ResponseEntity.status(HttpStatus.CREATED).body(response);
    }
}
```

#### Service Layer
- Keep services focused (Single Responsibility)
- Use `@Transactional` for database operations
- Handle business logic validation
- Don't expose implementation details

#### Exception Handling
- Create custom exceptions that extend RuntimeException
- Use GlobalExceptionHandler for centralized handling
- Return standardized error responses

---

## Branch Strategy

### Branch Types

- `main` - Production-ready code
- `develop` - Integration branch
- `feature/*` - New features
- `bugfix/*` - Bug fixes
- `hotfix/*` - Critical production fixes
- `release/*` - Release preparation

### Branch Naming

```
feature/user-authentication
feature/bulk-upload-api
bugfix/image-validation-error
hotfix/security-vulnerability
release/v1.1.0
```

### Workflow

```bash
# Create feature branch from develop
git checkout develop
git pull upstream develop
git checkout -b feature/my-feature

# Make changes and commit
git add .
git commit -m "feat: add new feature"

# Push to your fork
git push origin feature/my-feature

# Create pull request to upstream develop
```

---

## Commit Guidelines

We follow **Conventional Commits** specification.

### Commit Message Format

```
<type>(<scope>): <subject>

<body>

<footer>
```

### Types

- `feat`: New feature
- `fix`: Bug fix
- `docs`: Documentation changes
- `style`: Code style changes (formatting)
- `refactor`: Code refactoring
- `test`: Adding or updating tests
- `chore`: Maintenance tasks
- `perf`: Performance improvements
- `ci`: CI/CD changes

### Examples

```bash
# Feature
git commit -m "feat(upload): add bulk product upload API"

# Bug fix
git commit -m "fix(auth): resolve JWT token expiration issue"

# Documentation
git commit -m "docs(readme): update installation instructions"

# Breaking change
git commit -m "feat(api): change response format

BREAKING CHANGE: API response structure has changed"
```

### Commit Best Practices

- Write clear, concise commit messages
- Use present tense ("add" not "added")
- Keep subject line under 50 characters
- Separate subject from body with blank line
- Reference issues in footer (`Fixes #123`)

---

## Testing Requirements

### Test Coverage

All new code must include tests:
- **Minimum coverage**: 70%
- **Critical paths**: 90%+ coverage
- **Public APIs**: 100% coverage

### Test Structure

```
src/test/java/
└── com/enterprise/productupload/
    ├── controller/     # Controller tests
    ├── service/        # Service tests (unit + integration)
    ├── util/           # Utility tests
    └── integration/    # End-to-end tests
```

### Writing Tests

#### Unit Test Example

```java
@ExtendWith(MockitoExtension.class)
class ProductStorageServiceTest {
    
    @Mock
    private FileSystemService fileSystemService;
    
    @InjectMocks
    private ProductStorageService productStorageService;
    
    @Test
    @DisplayName("Should upload product successfully")
    void shouldUploadProductSuccessfully() {
        // Given
        MultipartFile file = createMockFile();
        ProductMetadata metadata = createMockMetadata();
        
        when(fileSystemService.createProductFolder(any()))
            .thenReturn(Paths.get("/test/folder"));
        
        // When
        ProductResponse response = productStorageService.uploadProduct(file, metadata);
        
        // Then
        assertThat(response).isNotNull();
        assertThat(response.getProductId()).isNotEmpty();
        verify(fileSystemService).createProductFolder(any());
    }
}
```

#### Integration Test Example

```java
@SpringBootTest(webEnvironment = WebEnvironment.RANDOM_PORT)
class ProductUploadIntegrationTest {
    
    @Autowired
    private TestRestTemplate restTemplate;
    
    @Test
    void shouldUploadProductViaAPI() {
        // Given
        String token = authenticateAndGetToken();
        
        // When
        HttpHeaders headers = new HttpHeaders();
        headers.setBearerAuth(token);
        
        ResponseEntity<ProductResponse> response = restTemplate
            .postForEntity("/api/v1/products", request, ProductResponse.class);
        
        // Then
        assertThat(response.getStatusCode()).isEqualTo(HttpStatus.CREATED);
    }
}
```

### Running Tests

```bash
# Run all tests
mvn test

# Run specific test class
mvn test -Dtest=ProductStorageServiceTest

# Run with coverage
mvn test jacoco:report

# Run integration tests
mvn verify
```

---

## Pull Request Process

### Before Creating PR

1. ✅ Update from upstream
2. ✅ Run all tests (`mvn test`)
3. ✅ Check code style
4. ✅ Update documentation
5. ✅ Add changelog entry (if applicable)

### PR Template

```markdown
## Description
Brief description of changes

## Type of Change
- [ ] Bug fix
- [ ] New feature
- [ ] Breaking change
- [ ] Documentation update

## Testing
- [ ] Unit tests added/updated
- [ ] Integration tests added/updated
- [ ] Manual testing completed

## Checklist
- [ ] Code follows style guidelines
- [ ] Self-review completed
- [ ] Documentation updated
- [ ] No new warnings
- [ ] Tests pass locally

## Related Issues
Fixes #123
Related to #456
```

### PR Guidelines

- Keep PRs focused and small (< 400 lines preferred)
- Write clear PR description
- Include screenshots for UI changes
- Reference related issues
- Respond to review comments promptly

---

## Code Review Guidelines

### For Authors

- Respond to comments within 24 hours
- Ask questions if feedback is unclear
- Be open to suggestions
- Update PR based on feedback
- Resolve conversations when addressed

### For Reviewers

- Review within 48 hours
- Be constructive and respectful
- Focus on important issues first
- Explain reasoning for suggestions
- Approve when satisfied

### Review Checklist

- [ ] Code follows project standards
- [ ] Tests are comprehensive
- [ ] Documentation is clear
- [ ] No security vulnerabilities
- [ ] Performance is acceptable
- [ ] Error handling is proper
- [ ] Logging is appropriate

---

## Development Tools

### Recommended IDE Settings (IntelliJ IDEA)

```
Settings > Editor > Code Style > Java
- Tab size: 4
- Indent: 4
- Continuation indent: 8

Settings > Editor > Inspections
- Enable all Spring-related inspections
- Enable Java > Code maturity issues
```

### Useful Maven Commands

```bash
# Clean and build
mvn clean install

# Run with spring-boot-devtools
mvn spring-boot:run

# Skip tests
mvn clean install -DskipTests

# Run specific test
mvn test -Dtest=TestClassName

# Generate site documentation
mvn site

# Check for dependency updates
mvn versions:display-dependency-updates
```

### Pre-commit Hooks (Optional)

Create `.git/hooks/pre-commit`:

```bash
#!/bin/sh
echo "Running pre-commit checks..."

# Run tests
mvn test -q
if [ $? -ne 0 ]; then
    echo "Tests failed. Commit aborted."
    exit 1
fi

echo "All checks passed!"
```

---

## Project Structure Guidelines

### Adding New Features

When adding a new feature:

1. **Controller**: Add endpoint in appropriate controller
2. **DTO**: Create request/response DTOs
3. **Service**: Implement business logic in service layer
4. **Repository**: Add data access if needed
5. **Exception**: Create custom exceptions if needed
6. **Tests**: Write comprehensive tests
7. **Docs**: Update OpenAPI spec and guides

### File Organization

```
New feature: Product Categories
├── controller/
│   └── CategoryController.java
├── dto/
│   ├── request/
│   │   └── CategoryRequest.java
│   └── response/
│       └── CategoryResponse.java
├── service/
│   └── CategoryService.java
├── repository/
│   └── CategoryRepository.java
├── model/
│   └── Category.java
└── test/
    └── service/
        └── CategoryServiceTest.java
```

---

## Getting Help

- Check existing issues and PRs
- Read the implementation guide
- Ask in team chat
- Tag maintainers in PR comments

---

## Recognition

Contributors will be recognized in:
- README.md Contributors section
- Release notes
- Team meetings

---

**Thank you for contributing to make this project better!** 🎉
