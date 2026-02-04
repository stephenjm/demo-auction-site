# Contributing to Auction Platform

Thank you for considering contributing to the Auction Platform! This document provides guidelines and instructions for contributing.

## Development Setup

### Prerequisites
- Java 17+
- Maven 3.6+
- Docker and Docker Compose
- Git
- Your favorite IDE (IntelliJ IDEA, Eclipse, VS Code)

### Getting Started

1. **Fork the repository**
   ```bash
   git clone https://github.com/yourusername/demo-auction-site.git
   cd demo-auction-site
   ```

2. **Start the databases**
   ```bash
   ./start.sh
   # Or manually:
   docker-compose up -d
   ```

3. **Build the project**
   ```bash
   mvn clean install
   ```

4. **Run tests**
   ```bash
   mvn test
   ```

5. **Start the application**
   ```bash
   mvn spring-boot:run
   ```

## Code Style Guidelines

### Java Code Style
- Follow standard Java naming conventions
- Use meaningful variable and method names
- Keep methods focused and concise (Single Responsibility Principle)
- Add Javadoc comments for public APIs
- Use Lombok annotations to reduce boilerplate

### Code Formatting
- Indentation: 4 spaces (no tabs)
- Line length: Maximum 120 characters
- Braces: Opening brace on same line

### Example
```java
@Service
@RequiredArgsConstructor
@Slf4j
public class ExampleService {
    
    private final ExampleRepository repository;
    
    /**
     * Retrieves an example by ID.
     *
     * @param id the example ID
     * @return the example entity
     * @throws NotFoundException if example not found
     */
    public Example getById(String id) {
        log.info("Fetching example with id: {}", id);
        return repository.findById(id)
                .orElseThrow(() -> new NotFoundException("Example not found: " + id));
    }
}
```

## Testing Guidelines

### Unit Tests
- Write unit tests for all business logic
- Use JUnit 5 and Mockito
- Aim for at least 80% code coverage
- Test edge cases and error conditions

### Test Structure
```java
@ExtendWith(MockitoExtension.class)
class ServiceTest {
    
    @Mock
    private Repository repository;
    
    @InjectMocks
    private Service service;
    
    @BeforeEach
    void setUp() {
        // Setup test data
    }
    
    @Test
    void testMethodName_Scenario_ExpectedResult() {
        // Arrange
        // Act
        // Assert
    }
}
```

### Integration Tests
- Test controller endpoints with MockMvc
- Test database operations
- Use `@SpringBootTest` when necessary

## Commit Message Guidelines

Follow the [Conventional Commits](https://www.conventionalcommits.org/) specification:

```
<type>(<scope>): <subject>

<body>

<footer>
```

### Types
- `feat`: New feature
- `fix`: Bug fix
- `docs`: Documentation changes
- `style`: Code style changes (formatting, etc.)
- `refactor`: Code refactoring
- `test`: Adding or updating tests
- `chore`: Maintenance tasks

### Examples
```
feat(auction): add auction closing scheduler

Implement scheduled task to automatically close auctions when
the end time is reached.

Closes #123
```

```
fix(bid): prevent race condition in atomic bid processing

Update Lua script to handle concurrent bids properly by checking
auction status before accepting bid.
```

## Pull Request Process

1. **Create a feature branch**
   ```bash
   git checkout -b feature/your-feature-name
   ```

2. **Make your changes**
   - Write clean, tested code
   - Update documentation as needed
   - Add tests for new functionality

3. **Commit your changes**
   ```bash
   git commit -m "feat(scope): description"
   ```

4. **Push to your fork**
   ```bash
   git push origin feature/your-feature-name
   ```

5. **Create a Pull Request**
   - Provide a clear description of changes
   - Reference any related issues
   - Ensure CI/CD checks pass

### Pull Request Checklist
- [ ] Code follows style guidelines
- [ ] Tests added/updated and passing
- [ ] Documentation updated
- [ ] No breaking changes (or clearly documented)
- [ ] Commit messages follow guidelines
- [ ] All CI checks pass

## Architecture Guidelines

### Layered Architecture
Follow the existing layered architecture:
```
Controller → Service → Repository → Database
```

### Best Practices

#### Controllers
- Keep controllers thin (delegate to services)
- Validate input with `@Valid`
- Return appropriate HTTP status codes
- Use DTOs for request/response

#### Services
- Contain business logic
- Handle transactions
- Call repositories
- Log important operations

#### Repositories
- Simple data access methods
- Use Spring Data JPA/MongoDB query methods
- Custom queries when needed

#### Models
- Use `@Entity` for JPA entities
- Use `@Document` for MongoDB documents
- Use DTOs for API contracts
- Validate with Jakarta Bean Validation

### Database Guidelines

#### Redis
- Use for caching and real-time data
- Set appropriate TTLs
- Use Lua scripts for atomic operations

#### MongoDB
- Design denormalized schemas
- Use indexes for frequently queried fields
- Embed related data when appropriate

#### PostgreSQL
- Use for transactional data
- Ensure proper foreign keys
- Use optimistic locking for concurrency

## Security Guidelines

- Never commit secrets or credentials
- Use environment variables for configuration
- Validate all user input
- Use parameterized queries (prevent SQL injection)
- Implement proper authentication and authorization
- Follow OWASP security guidelines

## Questions or Issues?

If you have questions or encounter issues:
- Check existing issues on GitHub
- Create a new issue with detailed description
- Join our community discussions

Thank you for contributing! 🎉
