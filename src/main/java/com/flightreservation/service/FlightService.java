package com.flightreservation.service;

import com.flightreservation.model.Flight;
import com.flightreservation.model.Reservation;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;
import java.util.stream.Collectors;

public class FlightService {
    private List<Flight> flights;
    private List<Reservation> reservations;

    public FlightService() {
        this.flights = new ArrayList<>();
        this.reservations = new ArrayList<>();
    }

    public void addFlight(Flight flight) {
        flights.add(flight);
    }

    public List<Flight> searchFlights(String destination, LocalDateTime date) {
        LocalDate searchDate = date.toLocalDate();
        return flights.stream()
                .filter(flight -> flight.getDestination().equalsIgnoreCase(destination))
                .filter(flight -> flight.getDepartureTime().toLocalDate().equals(searchDate))
                .filter(flight -> flight.getAvailableSeats() > 0)
                .collect(Collectors.toList());
    }

    public Reservation bookFlight(String customerName, Flight flight, int seats) {
        if (seats <= 0) {
            throw new IllegalArgumentException("Number of seats must be greater than zero");
        }

        Flight existingFlight = flights.stream()
                .filter(f -> f.equals(flight))
                .findFirst()
                .orElseThrow(() -> new IllegalArgumentException("Flight not found"));

        if (existingFlight.getAvailableSeats() < seats) {
            throw new IllegalStateException("Not enough available seats. Available: " + 
                    existingFlight.getAvailableSeats() + ", Requested: " + seats);
        }

        existingFlight.setAvailableSeats(existingFlight.getAvailableSeats() - seats);
        Reservation reservation = new Reservation(customerName, existingFlight, seats);
        reservations.add(reservation);
        return reservation;
    }

    public List<Reservation> getReservationsByCustomer(String customerName) {
        return reservations.stream()
                .filter(reservation -> reservation.getCustomerName().equalsIgnoreCase(customerName))
                .collect(Collectors.toList());
    }

    public List<Flight> getAllFlights() {
        return new ArrayList<>(flights);
    }

    public List<Reservation> getAllReservations() {
        return new ArrayList<>(reservations);
    }
}



