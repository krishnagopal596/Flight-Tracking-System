package com.flightreservation;

import com.flightreservation.model.Flight;
import com.flightreservation.model.Reservation;
import com.flightreservation.service.FlightService;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.time.format.DateTimeParseException;
import java.util.List;
import java.util.Scanner;

public class Main {
    private static FlightService flightService;
    private static Scanner scanner;
    private static final DateTimeFormatter DATE_FORMATTER = DateTimeFormatter.ofPattern("MM/dd/yyyy");
    private static final DateTimeFormatter TIME_FORMATTER = DateTimeFormatter.ofPattern("hh:mm a");
    private static final DateTimeFormatter DATE_TIME_DISPLAY = DateTimeFormatter.ofPattern("MM/dd/yyyy hh:mm a");

    public static void main(String[] args) {
        flightService = new FlightService();
        scanner = new Scanner(System.in);
        
        initializeSampleFlights();
        
        System.out.println("=== Flight Reservation System ===");
        
        boolean running = true;
        while (running) {
            displayMenu();
            int choice = getIntInput("Enter your choice: ");
            
            switch (choice) {
                case 1:
                    searchFlights();
                    break;
                case 2:
                    bookFlight();
                    break;
                case 3:
                    viewReservations();
                    break;
                case 4:
                    running = false;
                    System.out.println("Thank you for using Flight Reservation System!");
                    break;
                default:
                    System.out.println("Invalid choice. Please try again.");
            }
        }
        
        scanner.close();
    }

    private static void initializeSampleFlights() {
        LocalDateTime now = LocalDateTime.now();
        flightService.addFlight(new Flight("AA101", "New York", now.plusDays(1).withHour(10).withMinute(0), 50));
        flightService.addFlight(new Flight("AA102", "New York", now.plusDays(1).withHour(15).withMinute(30), 30));
        flightService.addFlight(new Flight("BA201", "London", now.plusDays(2).withHour(8).withMinute(0), 40));
        flightService.addFlight(new Flight("BA202", "London", now.plusDays(2).withHour(20).withMinute(0), 25));
        flightService.addFlight(new Flight("LH301", "Berlin", now.plusDays(3).withHour(12).withMinute(0), 35));
    }

    private static void displayMenu() {
        System.out.println("\n--- Menu ---");
        System.out.println("1. Search for flights");
        System.out.println("2. Book a flight");
        System.out.println("3. View my reservations");
        System.out.println("4. Exit");
    }

    private static void searchFlights() {
        System.out.println("\n--- Search Flights ---");
        String destination = getStringInput("Enter destination: ");
        LocalDate date = getDateInput();
        
        LocalDateTime dateTime = date.atStartOfDay();
        List<Flight> flights = flightService.searchFlights(destination, dateTime);
        
        if (flights.isEmpty()) {
            System.out.println("\nNo available flights found for " + destination + " on " + 
                    date.format(DATE_FORMATTER) + ".");
        } else {
            System.out.println("\nAvailable flights for " + destination + " on " + date.format(DATE_FORMATTER) + ":");
            System.out.println("------------------------------------------------------------");
            for (int i = 0; i < flights.size(); i++) {
                Flight flight = flights.get(i);
                String time = flight.getDepartureTime().format(TIME_FORMATTER);
                System.out.println((i + 1) + ". Flight " + flight.getFlightNumber() + 
                        " | Departure: " + time + 
                        " | Available seats: " + flight.getAvailableSeats());
            }
            System.out.println("------------------------------------------------------------");
        }
    }

    private static void bookFlight() {
        System.out.println("\n--- Book Flight ---");
        String customerName = getStringInput("Enter your name: ");
        String destination = getStringInput("Enter destination: ");
        LocalDate date = getDateInput();
        
        LocalDateTime dateTime = date.atStartOfDay();
        List<Flight> flights = flightService.searchFlights(destination, dateTime);
        
        if (flights.isEmpty()) {
            System.out.println("\nNo available flights found for " + destination + " on " + 
                    date.format(DATE_FORMATTER) + ".");
            return;
        }
        
        System.out.println("\nAvailable flights for " + destination + " on " + date.format(DATE_FORMATTER) + ":");
        System.out.println("------------------------------------------------------------");
        for (int i = 0; i < flights.size(); i++) {
            Flight flight = flights.get(i);
            String time = flight.getDepartureTime().format(TIME_FORMATTER);
            System.out.println((i + 1) + ". Flight " + flight.getFlightNumber() + 
                    " | Departure: " + time + 
                    " | Available seats: " + flight.getAvailableSeats());
        }
        System.out.println("------------------------------------------------------------");
        
        int flightIndex = getIntInput("\nSelect flight number (1-" + flights.size() + "): ") - 1;
        if (flightIndex < 0 || flightIndex >= flights.size()) {
            System.out.println("Invalid flight selection.");
            return;
        }
        
        Flight selectedFlight = flights.get(flightIndex);
        int seats = getIntInput("Enter number of seats to book: ");
        
        try {
            Reservation reservation = flightService.bookFlight(customerName, selectedFlight, seats);
            System.out.println("\n✓ Booking successful!");
            System.out.println("Reservation Details:");
            System.out.println("  Customer: " + reservation.getCustomerName());
            System.out.println("  Flight: " + reservation.getFlight().getFlightNumber());
            System.out.println("  Destination: " + reservation.getFlight().getDestination());
            System.out.println("  Departure: " + reservation.getFlight().getDepartureTime().format(DATE_TIME_DISPLAY));
            System.out.println("  Seats: " + reservation.getSeatsBooked());
        } catch (IllegalStateException | IllegalArgumentException e) {
            System.out.println("\n✗ Booking failed: " + e.getMessage());
        }
    }

    private static void viewReservations() {
        System.out.println("\n--- View Reservations ---");
        String customerName = getStringInput("Enter your name: ");
        
        List<Reservation> reservations = flightService.getReservationsByCustomer(customerName);
        
        if (reservations.isEmpty()) {
            System.out.println("No reservations found for " + customerName + ".");
        } else {
            System.out.println("\nYour reservations:");
            System.out.println("------------------------------------------------------------");
            for (int i = 0; i < reservations.size(); i++) {
                Reservation reservation = reservations.get(i);
                Flight flight = reservation.getFlight();
                System.out.println((i + 1) + ". Flight " + flight.getFlightNumber() +
                        " | Destination: " + flight.getDestination() +
                        " | Departure: " + flight.getDepartureTime().format(DATE_TIME_DISPLAY) +
                        " | Seats: " + reservation.getSeatsBooked());
            }
            System.out.println("------------------------------------------------------------");
        }
    }

    private static String getStringInput(String prompt) {
        System.out.print(prompt);
        return scanner.nextLine().trim();
    }

    private static int getIntInput(String prompt) {
        while (true) {
            System.out.print(prompt);
            try {
                int value = Integer.parseInt(scanner.nextLine().trim());
                return value;
            } catch (NumberFormatException e) {
                System.out.println("Invalid input. Please enter a number.");
            }
        }
    }

    private static LocalDate getDateInput() {
        System.out.print("Enter date (MM/dd/yyyy, e.g., 12/25/2024): ");
        
        while (true) {
            try {
                String input = scanner.nextLine().trim();
                LocalDate date = LocalDate.parse(input, DATE_FORMATTER);
                return date;
            } catch (DateTimeParseException e) {
                System.out.print("Invalid format. Please use MM/dd/yyyy (e.g., 12/25/2024): ");
            }
        }
    }
}



