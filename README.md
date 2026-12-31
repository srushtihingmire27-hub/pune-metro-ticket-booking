# Pune Metro Ticket Booking System

A Java-based metro ticket booking project that models a small metro network, finds routes between stations using **Breadth-First Search (BFS)**, calculates fares, and manages ticket bookings and cancellations.

The project is being developed in stages as a way to practise Java, object-oriented programming, data structures, and graph algorithms.

## Features

- **Metro network:** Stores stations and their connections.
- **Route finding:** Uses BFS to find a route between a source and destination station.
- **Fare calculation:** Calculates a fare based on the number of stops.
- **Ticket booking:** Creates tickets with passenger, source, destination, fare, and booking status.
- **Booking history:** Keeps booked tickets in an in-memory collection and displays them.
- **Ticket cancellation:** Changes a ticket's status to `CANCELLED` and prevents cancelling it again.

## Tech Stack

- Java
- Object-Oriented Programming (OOP)
- Collections Framework (`HashMap`, `ArrayList`, `Queue`, `HashSet`)
- Graph traversal: Breadth-First Search (BFS)

## Project Structure

```text
src/
├── algo/
│   └── routeFinder.java       # BFS route-finding logic
├── model/
│   ├── Main.java              # Demo entry point
│   ├── Station.java            # Station model and connections
│   ├── passenger.java          # Passenger details
│   └── ticket.java             # Ticket details and status
├── network/
│   └── metronetwork.java       # Stores stations in the metro network
└── service/
    ├── farecalc.java            # Fare calculation
    └── ticketmanager.java       # Booking, history, and cancellation
```

## Getting Started

### Prerequisites

- Java Development Kit (JDK) installed
- A terminal or Java IDE (such as IntelliJ IDEA or VS Code)

Check that Java is available:

```bash
java -version
javac -version
```

### Compile

Run these commands from the repository root:

```bash
mkdir -p out
javac -d out $(find src -name "*.java")
```

### Run

```bash
java -cp out model.Main
```

The current `Main` class runs a sample booking flow using the stations configured in the source code. It prints ticket details, booking history, and cancellation results.

## Fare Calculation

The current fare calculator uses this simple example rule:

- First stop: ₹10
- Every additional stop: ₹5

This is a learning-project fare rule and is not intended to represent official Pune Metro fares.

## Current Project Status

The current source code contains the core Java models and services, BFS route finding, and a console-based demonstration. A complete interactive passenger-facing GUI and persistent database are not included in this source version yet.

## Future Improvements

- Build an interactive booking interface where passengers can choose their source and destination.
- Expand the station network and validate station connections.
- Add persistent storage for tickets and booking history.
- Add automated tests for route finding, fare calculation, booking, and cancellation.
- Improve input validation and error handling.

---

This project is maintained as a learning and development project.
