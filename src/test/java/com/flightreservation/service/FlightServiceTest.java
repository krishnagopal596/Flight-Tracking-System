package com.flightreservation.service;

import com.flightreservation.model.Flight;
import com.flightreservation.model.Reservation;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.time.LocalDateTime;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

class FlightServiceTest {
    private FlightService flightService;
    private Flight flight1;
    private Flight flight2;
    private Flight flight3;

    @BeforeEach
    void setUp() {
        flightService = new FlightService();
        
        LocalDateTime date1 = LocalDateTime.of(2024, 12, 25, 10, 0);
        LocalDateTime date2 = LocalDateTime.of(2024, 12, 25, 15, 30);
        LocalDateTime date3 = LocalDateTime.of(2024, 12, 26, 8, 0);
        
        flight1 = new Flight("AA101", "New York", date1, 50);
        flight2 = new Flight("AA102", "New York", date2, 30);
        flight3 = new Flight("BA201", "London", date3, 40);
        
        flightService.addFlight(flight1);
        flightService.addFlight(flight2);
        flightService.addFlight(flight3);
    }

    @Test
    void testSearchFlights_ValidDestinationAndDate_ReturnsMatchingFlights() {
        LocalDateTime searchDate = LocalDateTime.of(2024, 12, 25, 0, 0);
        List<Flight> results = flightService.searchFlights("New York", searchDate);
        
        assertEquals(2, results.size());
        assertTrue(results.contains(flight1));
        assertTrue(results.contains(flight2));
        assertFalse(results.contains(flight3));
    }

    @Test
    void testSearchFlights_NoMatchingDestination_ReturnsEmptyList() {
        LocalDateTime searchDate = LocalDateTime.of(2024, 12, 25, 0, 0);
        List<Flight> results = flightService.searchFlights("Paris", searchDate);
        
        assertTrue(results.isEmpty());
    }

    @Test
    void testSearchFlights_NoMatchingDate_ReturnsEmptyList() {
        LocalDateTime searchDate = LocalDateTime.of(2024, 12, 27, 0, 0);
        List<Flight> results = flightService.searchFlights("New York", searchDate);
        
        assertTrue(results.isEmpty());
    }

    @Test
    void testSearchFlights_CaseInsensitiveDestination_ReturnsMatchingFlights() {
        LocalDateTime searchDate = LocalDateTime.of(2024, 12, 25, 0, 0);
        List<Flight> results = flightService.searchFlights("new york", searchDate);
        
        assertEquals(2, results.size());
    }

    @Test
    void testBookFlight_ValidBooking_ReturnsReservation() {
        Reservation reservation = flightService.bookFlight("John Doe", flight1, 5);
        
        assertNotNull(reservation);
        assertEquals("John Doe", reservation.getCustomerName());
        assertEquals(flight1, reservation.getFlight());
        assertEquals(5, reservation.getSeatsBooked());
        assertEquals(45, flight1.getAvailableSeats());
    }

    @Test
    void testBookFlight_ValidBooking_ReducesAvailableSeats() {
        int initialSeats = flight1.getAvailableSeats();
        flightService.bookFlight("John Doe", flight1, 10);
        
        assertEquals(initialSeats - 10, flight1.getAvailableSeats());
    }

    @Test
    void testBookFlight_MoreSeatsThanAvailable_ThrowsException() {
        assertThrows(IllegalStateException.class, () -> {
            flightService.bookFlight("John Doe", flight1, 100);
        });
        
        assertEquals(50, flight1.getAvailableSeats());
    }

    @Test
    void testBookFlight_ZeroSeats_ThrowsException() {
        assertThrows(IllegalArgumentException.class, () -> {
            flightService.bookFlight("John Doe", flight1, 0);
        });
    }

    @Test
    void testBookFlight_NegativeSeats_ThrowsException() {
        assertThrows(IllegalArgumentException.class, () -> {
            flightService.bookFlight("John Doe", flight1, -5);
        });
    }

    @Test
    void testBookFlight_ExactAvailableSeats_Succeeds() {
        Reservation reservation = flightService.bookFlight("John Doe", flight1, 50);
        
        assertNotNull(reservation);
        assertEquals(0, flight1.getAvailableSeats());
    }

    @Test
    void testBookFlight_OneMoreThanAvailable_ThrowsException() {
        assertThrows(IllegalStateException.class, () -> {
            flightService.bookFlight("John Doe", flight1, 51);
        });
    }

    @Test
    void testBookFlight_NonExistentFlight_ThrowsException() {
        Flight nonExistentFlight = new Flight("XX999", "Nowhere", LocalDateTime.now(), 10);
        
        assertThrows(IllegalArgumentException.class, () -> {
            flightService.bookFlight("John Doe", nonExistentFlight, 5);
        });
    }

    @Test
    void testBookFlight_MultipleBookings_AllSuccessful() {
        flightService.bookFlight("John Doe", flight1, 10);
        flightService.bookFlight("Jane Smith", flight1, 15);
        flightService.bookFlight("Bob Johnson", flight1, 5);
        
        assertEquals(20, flight1.getAvailableSeats());
        List<Reservation> reservations = flightService.getAllReservations();
        assertEquals(3, reservations.size());
    }

    @Test
    void testGetReservationsByCustomer_ValidCustomer_ReturnsReservations() {
        flightService.bookFlight("John Doe", flight1, 5);
        flightService.bookFlight("John Doe", flight2, 3);
        flightService.bookFlight("Jane Smith", flight1, 2);
        
        List<Reservation> johnReservations = flightService.getReservationsByCustomer("John Doe");
        
        assertEquals(2, johnReservations.size());
        assertTrue(johnReservations.stream().allMatch(r -> r.getCustomerName().equals("John Doe")));
    }

    @Test
    void testGetReservationsByCustomer_NoReservations_ReturnsEmptyList() {
        List<Reservation> reservations = flightService.getReservationsByCustomer("Unknown");
        
        assertTrue(reservations.isEmpty());
    }

    @Test
    void testGetReservationsByCustomer_CaseInsensitive_ReturnsReservations() {
        flightService.bookFlight("John Doe", flight1, 5);
        
        List<Reservation> reservations = flightService.getReservationsByCustomer("john doe");
        
        assertEquals(1, reservations.size());
    }

    @Test
    void testSearchFlights_NoAvailableSeats_ExcludedFromResults() {
        flight1.setAvailableSeats(0);
        
        LocalDateTime searchDate = LocalDateTime.of(2024, 12, 25, 0, 0);
        List<Flight> results = flightService.searchFlights("New York", searchDate);
        
        assertEquals(1, results.size());
        assertTrue(results.contains(flight2));
        assertFalse(results.contains(flight1));
    }
}



