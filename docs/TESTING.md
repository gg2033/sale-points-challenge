# Testing Guide

## Table of Contents

1. [Running Tests](#running-tests)
2. [Code Coverage Report](#code-coverage-report)
3. [Test Categories](#test-categories)
4. [Testing Examples](#testing-examples)

---

## Running Tests

### All Tests
```bash
./mvnw clean test
```

### Single Test Class
```bash
./mvnw test -Dtest=SalePointServiceTest
```

### Single Test Method
```bash
./mvnw test -Dtest=DijkstraServiceTest#testShortestPath
```

### Skip Tests During Build
```bash
./mvnw clean package -DskipTests
```

---

## Code Coverage Report

### Generate Report
```bash
./mvnw clean test jacoco:report
```

### View Report

**Linux:**
```bash
xdg-open target/site/jacoco/index.html
```

**macOS:**
```bash
open target/site/jacoco/index.html
```

**Windows:**
```bash
start target/site/jacoco/index.html
```

### Coverage Threshold

The project enforces a minimum of **70% line coverage** per package:

```xml
<configuration>
    <rules>
        <rule>
            <element>PACKAGE</element>
            <limits>
                <limit>
                    <counter>LINE</counter>
                    <value>COVEREDRATIO</value>
                    <minimum>0.70</minimum>
                </limit>
            </limits>
        </rule>
    </rules>
</configuration>
```

### Report Location
```
target/site/jacoco/
├── index.html           # Main report
├── jacoco-sessions.html # Session info
└── com.gennari.demo/    # Package-level reports
    ├── index.html
    ├── SalePointService.html
    ├── DijkstraService.html
    └── ...
```

---

## Test Categories

| Package | Test Class | Focus |
|---------|------------|-------|
| service | SalePointServiceTest | Cache CRUD operations |
| service | CostGraphServiceTest | Graph edge operations |
| service | DijkstraServiceTest | Shortest path algorithm |
| service | AccreditationServiceTest | Enrichment and persistence |
| controller | SalePointControllerTest | REST endpoint integration |
| controller | CostGraphControllerTest | REST endpoint integration |
| controller | AccreditationControllerTest | REST endpoint integration |

---

## Testing Examples

### Unit Test Example (Service Layer)

```java
@ExtendWith(MockitoExtension.class)
class SalePointServiceTest {

    private SalePointService salePointService;

    @BeforeEach
    void setUp() {
        salePointService = new SalePointService();
        salePointService.initializeCache();
    }

    @Test
    void getAllSalePoints_shouldReturnAllSalePointsSortedById() {
        List<SalePointDTO> result = salePointService.getAllSalePoints();

        assertThat(result).hasSize(10);
        assertThat(result.get(0).id()).isEqualTo(1);
        assertThat(result.get(0).name()).isEqualTo("CABA");
    }

    @Test
    void getSalePointById_withInvalidId_shouldThrowException() {
        assertThatThrownBy(() -> salePointService.getSalePointById(999))
            .isInstanceOf(SalePointNotFoundException.class)
            .hasMessageContaining("999");
    }
}
```

### Integration Test Example (Controller Layer)

```java
@SpringBootTest
@AutoConfigureMockMvc
class SalePointControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @Test
    void getAllSalePoints_shouldReturn200AndList() throws Exception {
        mockMvc.perform(get("/api/sale-points")
                .contentType(MediaType.APPLICATION_JSON))
            .andExpect(status().isOk())
            .andExpect(jsonPath("$").isArray())
            .andExpect(jsonPath("$[0].id").value(1))
            .andExpect(jsonPath("$[0].name").value("CABA"));
    }

    @Test
    void createSalePoint_withValidData_shouldReturn201() throws Exception {
        String json = "{\"id\": 11, \"name\": \"Buenos Aires\"}";

        mockMvc.perform(post("/api/sale-points")
                .contentType(MediaType.APPLICATION_JSON)
                .content(json))
            .andExpect(status().isCreated())
            .andExpect(jsonPath("$.id").value(11))
            .andExpect(jsonPath("$.name").value("Buenos Aires"));
    }
}
```

### Dijkstra Algorithm Test

```java
@ExtendWith(MockitoExtension.class)
class DijkstraServiceTest {

    @Mock
    private CostGraphService costGraphService;

    @Mock
    private SalePointService salePointService;

    @InjectMocks
    private DijkstraService dijkstraService;

    @Test
    void findShortestPath_fromCABAtoCordoba_shouldReturnOptimalPath() {
        // Setup: Mock the graph structure
        // ...

        ShortestPathDTO result = dijkstraService.findShortestPath(1, 5);

        assertThat(result.path()).containsExactly(1, 2, 4, 5);
        assertThat(result.totalCost()).isEqualTo(17);
    }

    @Test
    void findShortestPath_withNoPath_shouldThrowException() {
        // Setup: Mock disconnected nodes
        // ...

        assertThatThrownBy(() -> dijkstraService.findShortestPath(1, 9))
            .isInstanceOf(NoPathFoundException.class);
    }
}
```

### Database Integration Test (Testcontainers)

```java
@SpringBootTest
@Testcontainers
class AccreditationServiceIT {

    @Container
    static PostgreSQLContainer<?> postgres = new PostgreSQLContainer<>("postgres:16-alpine")
        .withDatabaseName("testdb")
        .withUsername("test")
        .withPassword("test");

    @DynamicPropertySource
    static void configureProperties(DynamicPropertyRegistry registry) {
        registry.add("spring.datasource.url", postgres::getJdbcUrl);
        registry.add("spring.datasource.username", postgres::getUsername);
        registry.add("spring.datasource.password", postgres::getPassword);
    }

    @Autowired
    private AccreditationService accreditationService;

    @Test
    void createAccreditation_shouldPersistToDatabase() {
        AccreditationRequest request = new AccreditationRequest(
            new BigDecimal("1500.75"), 1);

        AccreditationResponse response = accreditationService.createAccreditation(request);

        assertThat(response.id()).isNotNull();
        assertThat(response.amount()).isEqualByComparingTo("1500.75");
        assertThat(response.salePointName()).isEqualTo("CABA");
    }
}
```

---

## Test Dependencies

The project uses the following testing dependencies:

| Dependency | Purpose |
|------------|---------|
| JUnit 5 (Jupiter) | Test framework |
| Mockito | Mocking framework |
| AssertJ | Fluent assertions |
| Spring Boot Test | Integration testing |
| Testcontainers | PostgreSQL integration tests |
| H2 Database | In-memory database for unit tests |

---

## Continuous Integration

When integrating with CI/CD, use the following command to run tests and generate reports:

```bash
./mvnw clean verify
```

This will:
1. Compile the code
2. Run all tests
3. Generate JaCoCo coverage report
4. Check coverage threshold (70%)
5. Fail build if coverage is below threshold
