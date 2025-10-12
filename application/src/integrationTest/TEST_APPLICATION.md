# Test Application with Testcontainers

The `TestApplication` class provides an easy way to run the Bookmark application locally with fully containerized dependencies, eliminating the need to install and configure SQL Server and Keycloak manually.

## What It Does

When you run `TestApplication`, it:

1. **Starts a SQL Server container** (mcr.microsoft.com/mssql/server:2022-latest)
   - Automatically connected via Spring Boot's `@ServiceConnection`
   - Database schema created and migrated by Flyway
   - Test data can be added via SQL scripts or API calls

2. **Starts a Keycloak container** (Keycloak 25.0)
   - Pre-configured with the `bookmark` realm
   - Includes test users with different permission levels
   - OAuth2/JWT authentication ready to use

3. **Runs the main application** with all dependencies wired up
   - Full Spring Boot application context
   - All endpoints secured with OAuth2
   - Swagger UI available for API exploration

## Usage

### Option 1: Run from IDE

Simply run the `TestApplication` class as a Java application from your IDE (IntelliJ IDEA, Eclipse, VS Code, etc.)

**Location:** `application/src/test/java/com/markgravestock/bookmark/TestApplication.java`

### Option 2: Run from Gradle

```bash
./gradlew :application:bootTestRun
```

This starts the application with Testcontainers. Press `Ctrl+C` to stop.

## What You Get

### SQL Server
- **Container**: SQL Server 2022
- **Connection**: Automatically configured by Spring Boot
- **Database**: Fresh database with Flyway migrations applied
- **Persistence**: Data is ephemeral (lost when container stops)

### Keycloak
- **Admin Console**: http://localhost:{random-port}/admin
  - Username: `admin`
  - Password: `admin`
- **Realm**: `bookmark`
- **Test Users**:
  - **test-user-read** / `password`
    - Roles: `read_bookmarks`
    - Can: GET bookmarks
    - Cannot: POST/PUT/DELETE bookmarks
  - **test-user-write** / `password`
    - Roles: `read_bookmarks`, `write_bookmarks`
    - Can: All bookmark operations

### Application Endpoints

Once started, the application runs on http://localhost:8080 (or random port if 8080 is busy)

**Key endpoints:**
- **Swagger UI**: http://localhost:8080/swagger-ui/index.html
- **OpenAPI Docs**: http://localhost:8080/v3/api-docs
- **Actuator**: http://localhost:8080/actuator
- **Bookmarks API**: http://localhost:8080/bookmarks

## How to Test with OAuth2

### 1. Get an Access Token

Use the password grant flow to get a JWT token:

```bash
# For read-only user
curl -X POST http://localhost:{keycloak-port}/realms/bookmark/protocol/openid-connect/token \
  -H "Content-Type: application/x-www-form-urlencoded" \
  -d "grant_type=password" \
  -d "client_id=bookmark-service" \
  -d "client_secret=bookmark-service-secret" \
  -d "username=test-user-read" \
  -d "password=password"

# For write user
curl -X POST http://localhost:{keycloak-port}/realms/bookmark/protocol/openid-connect/token \
  -H "Content-Type: application/x-www-form-urlencoded" \
  -d "grant_type=password" \
  -d "client_id=bookmark-service" \
  -d "client_secret=bookmark-service-secret" \
  -d "username=test-user-write" \
  -d "password=password"
```

The response includes an `access_token` field - copy this value.

### 2. Use the Token in API Requests

```bash
# Get bookmarks (requires read_bookmarks role)
curl -H "Authorization: Bearer YOUR_ACCESS_TOKEN" \
  http://localhost:8080/users/test-user-read/bookmarks

# Create bookmark (requires write_bookmarks role)
curl -X POST http://localhost:8080/bookmarks \
  -H "Authorization: Bearer YOUR_ACCESS_TOKEN" \
  -H "Content-Type: application/json" \
  -d '{
    "userId": "test-user-write",
    "title": "Spring Boot Docs",
    "url": "https://spring.io/projects/spring-boot",
    "description": "Official Spring Boot documentation"
  }'
```

### 3. Use Swagger UI

1. Open http://localhost:8080/swagger-ui/index.html
2. Click "Authorize" button
3. Get a token (see step 1)
4. Paste the token in the "Value" field
5. Click "Authorize"
6. Now you can execute API requests directly from Swagger UI

## Architecture

```
┌─────────────────────────────────────────────────────────────┐
│                      TestApplication                         │
│  (runs BookmarkApplication with TestcontainersConfiguration)│
└─────────────────────────────────────────────────────────────┘
                            │
                            ├─────────────────┐
                            ↓                 ↓
              ┌──────────────────────┐  ┌──────────────────┐
              │  SQL Server          │  │    Keycloak      │
              │  Container           │  │    Container     │
              │                      │  │                  │
              │  - Database          │  │  - OAuth2 Server │
              │  - Flyway migrations │  │  - JWT tokens    │
              │  - Test data         │  │  - Test users    │
              └──────────────────────┘  └──────────────────┘
                      ↑                          ↑
                      │                          │
                      └──────────┬───────────────┘
                                 │
                    ┌────────────────────────┐
                    │  BookmarkApplication   │
                    │                        │
                    │  - REST Controllers    │
                    │  - Security Config     │
                    │  - Business Logic      │
                    └────────────────────────┘
```

## Benefits

1. **No Manual Setup**: No need to install SQL Server or Keycloak
2. **Isolated Environment**: Each run starts fresh containers
3. **Realistic Testing**: Uses real databases and OAuth2, not mocks
4. **Fast Development**: Quickly test changes with real dependencies
5. **CI/CD Ready**: Same Testcontainers approach used in integration tests
6. **Reproducible**: Everyone on the team gets the same environment

## Requirements

- Docker Desktop (or Docker daemon) running
- Java 21+
- Gradle 8.0+
- Sufficient memory for containers (~2GB recommended)

## Troubleshooting

### Port Conflicts
If ports are already in use, Testcontainers will automatically select different ports. Check the console output for actual ports.

### Container Startup Time
First run may be slow while Docker pulls images. Subsequent runs are much faster as images are cached.

### Memory Issues
If containers fail to start, ensure Docker has enough memory allocated:
- Docker Desktop → Settings → Resources → Memory (increase to 4GB+)

### Keycloak Admin Console Not Loading
The Keycloak port is random. Check the console output for the actual URL:
```
=== Testcontainers Started ===
Keycloak Admin Console: http://localhost:XXXXX/admin
```

## Comparison with Other Approaches

| Approach | Setup | Isolation | Realistic | Speed |
|----------|-------|-----------|-----------|-------|
| TestApplication (Testcontainers) | ✅ None | ✅ Perfect | ✅ Yes | ⚠️ Moderate |
| Docker Compose | ⚠️ Manual config | ✅ Good | ✅ Yes | ✅ Fast |
| Local Installation | ❌ Complex | ❌ Shared | ✅ Yes | ✅ Fast |
| Mocks/H2 | ✅ None | ✅ Perfect | ❌ No | ✅ Very Fast |

## Related Files

- **TestApplication.java**: Main class that starts containers
- **IntegrationTest.java**: Base class for integration tests (uses same containers)
- **keycloak-realm.json**: Keycloak realm configuration
- **SecurityConfiguration.java**: OAuth2 security setup
- **application.yml**: Main application configuration
- **application-test.properties**: Test-specific configuration (if needed)
