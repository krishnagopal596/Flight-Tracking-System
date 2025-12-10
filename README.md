# Flight Reservation System

A console-based Java application for searching and booking flight reservations. This system allows users to search for available flights by destination and date, book flights, and manage their reservations.

## Features

- **Flight Search**: Search for available flights by destination and date
- **Flight Booking**: Book flights with seat availability validation
- **Reservation Management**: View all reservations for a customer
- **Data Validation**: Prevents booking when insufficient seats are available
- **User-Friendly Interface**: Simple console menu with clear prompts

## Requirements

- Java 11 or higher
- Maven 3.6 or higher (for building and testing)

## Project Structure

```
Flight Reservation System/
├── src/
│   ├── main/
│   │   └── java/
│   │       └── com/
│   │           └── flightreservation/
│   │               ├── Main.java                 # Console interface
│   │               ├── model/
│   │               │   ├── Flight.java          # Flight entity
│   │               │   └── Reservation.java     # Reservation entity
│   │               └── service/
│   │                   └── FlightService.java   # Business logic
│   └── test/
│       └── java/
│           └── com/
│               └── flightreservation/
│                   └── service/
│                       └── FlightServiceTest.java  # Unit tests
└── pom.xml
```

## Building the Project

### Using Maven

```bash
mvn clean compile
```

### Manual Compilation

```bash
# Create output directory
mkdir -p target/classes

# Compile source files
javac -d target/classes -encoding UTF-8 \
  src/main/java/com/flightreservation/model/*.java \
  src/main/java/com/flightreservation/service/*.java \
  src/main/java/com/flightreservation/*.java
```

## Running the Application

### Using Maven

```bash
mvn exec:java -Dexec.mainClass="com.flightreservation.Main"
```

### Manual Execution

```bash
java -cp target/classes com.flightreservation.Main
```

## Usage

1. **Search for Flights**
   - Select option 1 from the menu
   - Enter destination (e.g., "New York")
   - Enter date in MM/dd/yyyy format (e.g., 12/25/2024)
   - View all available flights with departure times

2. **Book a Flight**
   - Select option 2 from the menu
   - Enter your name
   - Enter destination and date
   - Select a flight from the numbered list
   - Enter number of seats to book
   - Confirm booking details

3. **View Reservations**
   - Select option 3 from the menu
   - Enter your name
   - View all your reservations

## Date Format

The system uses a single date format: **MM/dd/yyyy**

Examples:
- `12/25/2024` (December 25, 2024)
- `01/15/2025` (January 15, 2025)
- `03/08/2025` (March 8, 2025)

## Running Tests

```bash
mvn test
```

The test suite includes:
- Flight search functionality
- Booking validation
- Edge cases (insufficient seats, invalid inputs)
- Multiple booking scenarios

## Sample Data

The application initializes with sample flights for testing:
- Flights to New York, London, and Berlin
- Various departure times
- Different seat availability

## Technical Details

- **Language**: Java 11
- **Build Tool**: Maven
- **Testing Framework**: JUnit 5
- **Data Storage**: In-memory (List-based)
- **Architecture**: Layered (Model, Service, UI)

## Notes

- Data is stored in-memory and does not persist after application shutdown
- Flight search matches by destination (case-insensitive) and date
- Booking prevents negative available seats
- All reservations are stored in memory during runtime

