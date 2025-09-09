package com.example.stadium.ticket.booking.Controller;

import com.example.stadium.ticket.booking.Entity.Booking;
import com.example.stadium.ticket.booking.Entity.Match;
import com.example.stadium.ticket.booking.Entity.Seat;
import com.example.stadium.ticket.booking.Entity.SeatHold;
import com.example.stadium.ticket.booking.Service.BookingService;
import com.example.stadium.ticket.booking.Service.MatchService;
import org.springframework.web.bind.annotation.*;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;

@RestController
@RequestMapping("/api/bookings")
public class BookingController {

    private final BookingService bookingService;

    public BookingController(BookingService bookingService) {
        this.bookingService = bookingService;
    }

    // API 4: Hold seats
    @PostMapping("/hold")
    public SeatHold holdSeats(@RequestParam Long userId,
                              @RequestParam Long matchId,
                              @RequestBody List<String> seatNumbers) {
        return bookingService.holdSeats(userId, matchId, seatNumbers);
    }

    // API 5: Confirm booking
    @PostMapping("/confirm/{holdId}")
    public Booking confirmBooking(@PathVariable String holdId) {
        return bookingService.createBooking(holdId);
    }

    // API 7: Get user bookings
    @GetMapping("/user/{userId}")
    public List<Booking> getUserBookings(@PathVariable Long userId) {
        return bookingService.getUserBookings(userId);
    }

    // API 8: Cancel booking
    @PostMapping("/cancel/{bookingId}")
    public String cancelBooking(@PathVariable Long bookingId) {
        bookingService.cancelBooking(bookingId);
        return "Booking cancelled successfully";
    }
}
