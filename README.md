# Car Management & Fuel Tracking System

## Overview

This is a multi-module Maven project implementing a car fuel management system with:

- **Backend**: Spring Boot REST API with manual servlet implementation
- **CLI Client**: Standalone Java application for command-line interaction

## Prerequisites

Please verify the following are installed before proceeding:

```bash
java -version   # Should show Java 17 or higher
mvn -version    # Should show Maven 3.6 or higher
```

---

## Instructions 

### Part 1: Start the Backend Server

**Step 1:** Navigate to the backend directory:

```bash
cd backend
```

**Step 2:** Start the Spring Boot application:

```bash
mvn install
mvn spring-boot:run
```

**Step 3:** Wait for the application to start. You should see:

```
Started BackendApplication in X.XXX seconds
```

**Step 4:** Verify the backend is running by opening a new terminal and running:

```bash
curl http://localhost:8080/api/cars
```

Expected response: `[]` (empty array - this is correct for a fresh start)

**Note:** Keep this terminal window open - the backend must remain running for the CLI to work.

---

### Part 2: Build and Test the CLI Client

**Step 1:** Open a **new terminal window** (keep backend running in the first terminal).

**Step 2:** Navigate to the CLI client directory:

```bash
cd cli-client
```

**Step 3:** Build the CLI application:

```bash
mvn clean package
```

Wait for `BUILD SUCCESS` message.

**Step 4:** Test the CLI commands (run these from the `cli-client` directory):

#### Test 1: Create a Car

```bash
java -jar target/cli-client-1.0.0.jar create-car --brand Toyota --model Corolla --year 2018
```

**Expected Output:**

```
✓ Car created successfully!
  ID: 1
  Brand: Toyota
  Model: Corolla
  Year: 2018
```

**Note:** Save the car ID (e.g., `1`) for the next steps.

#### Test 2: Add Fuel Entries

```bash
java -jar target/cli-client-1.0.0.jar add-fuel --carId 1 --liters 40 --price 52.5 --odometer 45000
java -jar target/cli-client-1.0.0.jar add-fuel --carId 1 --liters 35 --price 48.0 --odometer 45500
java -jar target/cli-client-1.0.0.jar add-fuel --carId 1 --liters 42 --price 55.0 --odometer 46000
```

**Expected Output (for each command):**

```
✓ Fuel entry added successfully!
  Entry ID: X
  Liters: XX.X
  Price: $XX.XX
  Odometer: XXXX km
```

#### Test 3: View Fuel Statistics

```bash
java -jar target/cli-client-1.0.0.jar fuel-stats --carId 1
```

**Expected Output:**

```
=== Fuel Statistics for Car #1 ===
Total fuel: 117.0 L
Total cost: 155.50
Average consumption: 11.7 L/100km
```

---

### Part 3: Test REST API Endpoints

You can test the REST API using `curl` or any HTTP client (Postman, etc.).

**Test 1: List All Cars**

```bash
curl http://localhost:8080/api/cars
```

**Test 2: Create a Car via REST API**

```bash
curl -X POST http://localhost:8080/api/cars \
  -H "Content-Type: application/json" \
  -d '{"brand":"Honda","model":"Civic","year":2020}'
```

**Test 3: Add Fuel Entry via REST API**

```bash
curl -X POST http://localhost:8080/api/cars/1/fuel \
  -H "Content-Type: application/json" \
  -d '{"liters":45,"price":58.5,"odometer":46500}'
```

**Test 4: Get Fuel Statistics via REST API**

```bash
curl http://localhost:8080/api/cars/1/fuel/stats
```

---

### Part 4: Test Servlet Endpoint

The servlet endpoint demonstrates manual servlet implementation separate from REST controllers.

**Test Servlet Endpoint:**

```bash
curl "http://localhost:8080/servlet/fuel-stats?carId=1"
```

**Expected Response:** JSON with fuel statistics (same format as REST endpoint)

**Test Error Handling:**

```bash
# Missing parameter
curl http://localhost:8080/servlet/fuel-stats

# Invalid car ID
curl http://localhost:8080/servlet/fuel-stats?carId=999
```

## Project Structure

```
car-management/
├── pom.xml                          # Parent POM
├── README.md                        # This file
├── backend/                         # Spring Boot REST API
│   ├── pom.xml
│   └── src/main/java/com/carmanagement/
│       ├── BackendApplication.java
│       ├── config/
│       │   └── ServletConfig.java
│       ├── model/
│       │   ├── Car.java
│       │   ├── FuelEntry.java
│       │   └── FuelStats.java
│       ├── dto/
│       │   ├── CarRequest.java
│       │   ├── FuelRequest.java
│       │   └── ErrorResponse.java
│       ├── service/
│       │   └── CarService.java
│       ├── controller/
│       │   └── CarController.java
│       ├── servlet/
│       │   └── FuelStatsServlet.java
│       └── exception/
│           ├── CarNotFoundException.java
│           └── GlobalExceptionHandler.java
└── cli-client/                      # Standalone CLI application
    ├── pom.xml
    └── src/main/java/com/carmanagement/cli/
        ├── CliApplication.java
        ├── client/
        │   └── BackendClient.java
        ├── command/
        │   ├── CreateCarCommand.java
        │   ├── AddFuelCommand.java
        │   └── FuelStatsCommand.java
        ├── model/
        │   ├── Car.java
        │   ├── FuelEntry.java
        │   └── FuelStats.java
        └── util/
            └── ArgumentParser.java
```

---

## API Endpoints

| Method | Endpoint                         | Description                   |
| ------ | -------------------------------- | ----------------------------- |
| POST   | `/api/cars`                      | Create a new car              |
| GET    | `/api/cars`                      | List all cars                 |
| POST   | `/api/cars/{id}/fuel`            | Add fuel entry to a car       |
| GET    | `/api/cars/{id}/fuel/stats`      | Get fuel statistics for a car |
| GET    | `/servlet/fuel-stats?carId={id}` | Get stats via manual servlet  |

---

## Key Implementation Details

### In-Memory Storage

- Uses `ConcurrentHashMap` for thread-safe car storage
- Uses `AtomicLong` for ID generation (both cars and fuel entries)
- All data is stored in memory (no database)

### Servlet Implementation

- Manual servlet (`FuelStatsServlet`) separate from REST controllers
- Integrated with Spring Boot via `@ServletComponentScan`
- Uses Jackson `ObjectMapper` for JSON serialization
- Demonstrates low-level HTTP handling

### CLI Client

- Standalone Java application (no Spring dependencies)
- Uses Java 11+ `HttpClient` for HTTP communication
- Command pattern for extensibility
- Manual argument parsing

### Average Consumption Calculation

- Formula: `(Total Liters / Distance Traveled) × 100`
- Distance = Highest Odometer - Lowest Odometer
- Returns `0.0` if less than 2 fuel entries
- Returns `0.0` if distance is 0

### Validation

- Car: brand and model required, year > 1900
- Fuel entry: liters > 0, price > 0, odometer >= 0
- Odometer must be >= previous highest reading
- Proper HTTP status codes (400, 404, 500)

---

## Troubleshooting

**Backend won't start:**

- Check if port 8080 is already in use: `netstat -ano | findstr :8080`
- Kill the process if needed: `taskkill /F /PID <PID>`

**CLI can't connect:**

- Ensure backend is running: `curl http://localhost:8080/api/cars`
- Check you're using the correct JAR path based on your directory

**Build errors:**

- Verify Java 17+ is installed: `java -version`
- Clean and rebuild: `mvn clean install`

---

## Technologies Used

- Java 17
- Spring Boot 3.2.0
- Maven
- Jackson (JSON processing)
- Java HttpClient (for CLI)

---

