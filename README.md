# Course Search Application - Spring Boot + Elasticsearch

A REST API for searching educational courses with advanced filtering, pagination, and sorting capabilities using **Spring Boot 3.3.5**, **Elasticsearch 8.11.0**, **Java 24**, and **Gradle**.

## 📋 Prerequisites

- **Java 24** (JDK 24)
- **Gradle 8.x** or use the Gradle Wrapper
- **Docker** and **Docker Compose**
- Git

## 🚀 Quick Start Guide

### Step 1: Clone the Repository

```bash
git clone <your-repository-url>
cd course-search-app
```

### Step 2: Verify Java Version

```bash
java -version
# Should show: java version "24" or higher
```

### Step 3: Start Elasticsearch

Launch Elasticsearch using Docker Compose:

```bash
docker-compose up -d
```

Wait for 30 seconds, then verify Elasticsearch is running:

```bash
curl http://localhost:9200
```

Expected response:
```json
{
  "name" : "...",
  "cluster_name" : "docker-cluster",
  "version" : {
    "number" : "8.11.0",
    ...
  }
}
```

Check container status:
```bash
docker ps
```

### Step 4: Build the Application with Gradle

```bash
# Using Gradle Wrapper (recommended)
./gradlew clean build

# Or if Gradle is installed globally
gradle clean build
```

### Step 5: Run the Application

```bash
# Using Gradle Wrapper
./gradlew bootRun

# Or run the generated JAR
java -jar build/libs/course-search-app-1.0.0.jar
```

The application will:
1. Start on port **8080**
2. Connect to Elasticsearch at **localhost:9200**
3. Automatically index **52 sample courses** from `sample-courses.json`

Check the logs to confirm data indexing:
```
2025-10-07 10:15:30 - Starting to index sample course data...
2025-10-07 10:15:31 - Successfully indexed 52 courses into Elasticsearch
```

## 📚 API Documentation

### Base URL
```
http://localhost:8080/api
```

### Endpoints

#### 1. Health Check - `GET /api/health`

Check if the API is running:

```bash
curl http://localhost:8080/api/health
```

Response:
```json
{
  "status": "UP",
  "service": "Course Search API"
}
```

#### 2. Search Courses - `GET /api/search`

Search courses with multiple filters, sorting, and pagination.

**Query Parameters:**

| Parameter | Type | Required | Description | Example |
|-----------|------|----------|-------------|---------|
| `q` | String | No | Search keyword (searches title & description) | `physics` |
| `minAge` | Integer | No | Minimum age filter | `12` |
| `maxAge` | Integer | No | Maximum age filter | `16` |
| `category` | String | No | Filter by category (Math/Science/Art) | `Science` |
| `type` | String | No | Filter by type (COURSE/ONE_TIME/CLUB) | `COURSE` |
| `minPrice` | Double | No | Minimum price filter | `500.0` |
| `maxPrice` | Double | No | Maximum price filter | `2000.0` |
| `startDate` | DateTime | No | Filter courses on/after this date (ISO-8601) | `2025-10-15T00:00:00Z` |
| `sort` | String | No | Sort order: `upcoming`, `priceAsc`, `priceDesc` | `priceAsc` |
| `page` | Integer | No | Page number (0-indexed) | `0` |
| `size` | Integer | No | Page size | `10` |

**Response Format:**

```json
{
  "total": 15,
  "courses": [
    {
      "id": "1",
      "title": "Physics 101",
      "description": "Introduction to basic physics concepts...",
      "category": "Science",
      "type": "COURSE",
      "gradeRange": "9th-12th",
      "minAge": 14,
      "maxAge": 18,
      "price": 1500.00,
      "nextSessionDate": "2025-10-15T15:00:00Z"
    }
  ]
}
```

## 🧪 Example API Calls

### Example 1: Get All Courses (Default Sort - Upcoming)

```bash
curl "http://localhost:8080/api/search"
```

### Example 2: Search by Keyword

Search for courses containing "physics":

```bash
curl "http://localhost:8080/api/search?q=physics"
```

### Example 3: Filter by Category and Type

Find all Science courses:

```bash
curl "http://localhost:8080/api/search?category=Science&type=COURSE"
```

### Example 4: Age Range Filter

Find courses suitable for ages 10-14:

```bash
curl "http://localhost:8080/api/search?minAge=10&maxAge=14"
```

### Example 5: Price Range Filter

Find courses between $500 and $1500:

```bash
curl "http://localhost:8080/api/search?minPrice=500&maxPrice=1500"
```

### Example 6: Sort by Price (Low to High)

```bash
curl "http://localhost:8080/api/search?sort=priceAsc"
```

### Example 7: Sort by Price (High to Low)

```bash
curl "http://localhost:8080/api/search?sort=priceDesc"
```

### Example 8: Filter by Date

Find courses starting on or after October 20, 2025:

```bash
curl "http://localhost:8080/api/search?startDate=2025-10-20T00:00:00Z"
```

### Example 9: Combined Filters with Pagination

Search for Math courses for ages 12-16, price under $2000, sorted by upcoming date, page 1 with 5 results:

```bash
curl "http://localhost:8080/api/search?q=math&category=Math&minAge=12&maxAge=16&maxPrice=2000&sort=upcoming&page=0&size=5"
```

### Example 10: Art Workshops with Price Range

```bash
curl "http://localhost:8080/api/search?category=Art&type=ONE_TIME&minPrice=300&maxPrice=600&sort=priceAsc"
```

## 📂 Complete Project Structure

```
course-search-app/
│
├── src/
│   ├── main/
│   │   ├── java/
│   │   │   └── com/
│   │   │       └── yourcompany/
│   │   │           └── courseapp/
│   │   │               ├── config/
│   │   │               │   └── ElasticsearchConfig.java
│   │   │               ├── controller/
│   │   │               │   └── CourseSearchController.java
│   │   │               ├── document/
│   │   │               │   └── CourseDocument.java
│   │   │               ├── repository/
│   │   │               │   └── CourseRepository.java
│   │   │               ├── service/
│   │   │               │   └── CourseSearchService.java
│   │   │               └── CourseAppApplication.java
│   │   │
│   │   └── resources/
│   │       ├── application.properties
│   │       └── sample-courses.json
│   │
│   └── test/
│       └── java/
│           └── com/
│               └── yourcompany/
│                   └── courseapp/
│                       └── CourseAppApplicationTests.java
│
├── gradle/
│   └── wrapper/
│       ├── gradle-wrapper.jar
│       └── gradle-wrapper.properties
│
├── build.gradle
├── settings.gradle
├── gradle.properties
├── gradlew
├── gradlew.bat
├── docker-compose.yml
├── .gitignore
└── README.md
```

## 🐳 Docker Container Architecture

```
┌─────────────────────────────────────────────────────────┐
│                     HOST MACHINE                         │
│                                                          │
│  ┌────────────────────────────────────────────────┐    │
│  │         Spring Boot Application                 │    │
│  │         (course-search-app)                     │    │
│  │                                                  │    │
│  │  Port: 8080                                      │    │
│  │  Java: 24                                        │    │
│  │  Framework: Spring Boot 3.3.5                   │    │
│  │                                                  │    │
│  │  Components:                                     │    │
│  │  • CourseSearchController (REST API)            │    │
│  │  • CourseSearchService (Business Logic)         │    │
│  │  • CourseRepository (Data Access)               │    │
│  │  • CourseDocument (Entity)                      │    │
│  │                                                  │    │
│  └──────────────────┬───────────────────────────────┘    │
│                     │ HTTP Connection                    │
│                     │ localhost:9200                     │
│                     ↓                                    │
│  ┌────────────────────────────────────────────────┐    │
│  │     Docker Container: Elasticsearch             │    │
│  │                                                  │    │
│  │  Image: elasticsearch:8.11.0                    │    │
│  │  Container Name: elasticsearch                  │    │
│  │  Ports: 9200:9200, 9300:9300                   │    │
│  │  Network: elastic                                │    │
│  │  Volume: elasticsearch_data                      │    │
│  │                                                  │    │
│  │  Configuration:                                  │    │
│  │  • discovery.type=single-node                   │    │
│  │  • xpack.security.enabled=false                 │    │
│  │  • ES_JAVA_OPTS=-Xms512m -Xmx512m              │    │
│  │                                                  │    │
│  │  Index: courses                                  │    │
│  │  Documents: 52 course records                   │    │
│  │                                                  │    │
│  └──────────────────────────────────────────────────┘    │
│                                                          │
└─────────────────────────────────────────────────────────┘
```

## 🔧 Gradle Commands

### Build Commands

```bash
# Clean build artifacts
./gradlew clean

# Compile the project
./gradlew compileJava

# Build JAR (without running tests)
./gradlew build -x test

# Build with tests
./gradlew build

# Run tests only
./gradlew test
```

### Run Commands

```bash
# Run the application
./gradlew bootRun

# Run with specific profile
./gradlew bootRun --args='--spring.profiles.active=dev'

# Run with debug mode
./gradlew bootRun --debug-jvm
```

### Dependency Commands

```bash
# List all dependencies
./gradlew dependencies

# Check for dependency updates
./gradlew dependencyUpdates

# View dependency tree
./gradlew dependencies --configuration compileClasspath
```

### Other Useful Commands

```bash
# List all available tasks
./gradlew tasks