package com.example.stadium.ticket.booking.Service;

import com.example.stadium.ticket.booking.Entity.*;
import com.example.stadium.ticket.booking.Enums.BookingStatus;
import com.example.stadium.ticket.booking.Enums.HoldStatus;
import com.example.stadium.ticket.booking.Exception.BookingException;
import com.example.stadium.ticket.booking.Exception.ResourceNotFoundException;
import com.example.stadium.ticket.booking.Repository.*;
import jakarta.transaction.Transactional;
import org.springframework.stereotype.Service;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.*;

@Service
public class BookingService {

    private final BookingRepository bookingRepository;
    private final SeatRepository seatRepository;
    private final TicketRepository ticketRepository;
    private final UserRepository userRepository;
    private final MatchRepository matchRepository;

    // In-memory SeatHold store (for demo). Ideally Redis with TTL
    private final Map<String, SeatHold> holdStore = new HashMap<>();

    public BookingService(BookingRepository bookingRepository,
                          SeatRepository seatRepository,
                          TicketRepository ticketRepository,
                          UserRepository userRepository,
                          MatchRepository matchRepository) {
        this.bookingRepository = bookingRepository;
        this.seatRepository = seatRepository;
        this.ticketRepository = ticketRepository;
        this.userRepository = userRepository;
        this.matchRepository = matchRepository;
    }

    // API 4: Hold seats for 10 minutes
    public SeatHold holdSeats(Long userId, Long matchId, List<String> seatNumbers) {
        List<Seat> seats = seatRepository.findByMatchId(matchId);

        if (seats.isEmpty()) {
            throw new ResourceNotFoundException("No seats found for match id: " + matchId);
        }

        // Check availability
        for (Seat seat : seats) {
            if (seatNumbers.contains(seat.getSeatNumber()) && seat.getIsbooked()) {
                throw new BookingException("Seat already booked: " + seat.getSeatNumber());
            }
        }

        Match match = matchRepository.findById(matchId)
                .orElseThrow(() -> new ResourceNotFoundException("Match not found with id: " + matchId));

        BigDecimal totalAmount = match.getBasePrice().multiply(BigDecimal.valueOf(seatNumbers.size()));

        SeatHold hold = new SeatHold();
        hold.setHoldId(UUID.randomUUID().toString());
        hold.setUserId(userId);
        hold.setMatchId(matchId);
        hold.setSeatNumbers(seatNumbers);
        hold.setExpiryTime(LocalDateTime.now().plusMinutes(10));
        hold.setTotalAmount(totalAmount);
        hold.setStatus(HoldStatus.ACTIVE);

        holdStore.put(hold.getHoldId(), hold);

        return hold;
    }

    // API 5: Confirm booking from hold
    @Transactional
    public Booking createBooking(String holdId) {
        SeatHold hold = holdStore.get(holdId);

        if (hold == null) {
            throw new BookingException("Invalid holdId: " + holdId);
        }

        if (hold.getStatus() != HoldStatus.ACTIVE) {
            throw new BookingException("Hold is no longer active for id: " + holdId);
        }

        if (hold.getExpiryTime().isBefore(LocalDateTime.now())) {
            throw new BookingException("Hold expired for id: " + holdId);
        }

        // Mark hold as converted
        hold.setStatus(HoldStatus.CONVERTED);

        Booking booking = new Booking();
        booking.getUser().setId(hold.getUserId());
        booking.getMatch().setId(hold.getMatchId());
        booking.getMatch().setTotalSeats(hold.getSeatNumbers().size());
        booking.setTotalAmount(hold.getTotalAmount());
        booking.setStatus(BookingStatus.CONFIRMED); // temporarily confirmed, payment can update
        booking.setCreatedAt(LocalDateTime.now());

        Booking savedBooking = bookingRepository.save(booking);

        // Mark seats booked & create tickets
        for (String seatNo : hold.getSeatNumbers()) {
            Seat seat = seatRepository.findByMatchIdAndSeatNumber(hold.getMatchId(), seatNo)
                    .orElseThrow(() -> new ResourceNotFoundException("Seat not found: " + seatNo));
            seat.setIsbooked(true);
            seatRepository.save(seat);

            Ticket ticket = new Ticket();
            ticket.getBooking().setId(savedBooking.getId());
            ticket.getSeat().setId(savedBooking.getId());
            ticket.setQrCode(generateQRCode(savedBooking.getId(), seatNo));
            ticketRepository.save(ticket);
        }

        return savedBooking;
    }

    // API 7: Get user bookings
    public List<Booking> getUserBookings(Long userId) {
        List<Booking> bookings = bookingRepository.findByUserId(userId);
        if (bookings.isEmpty()) {
            throw new ResourceNotFoundException("No bookings found for user id: " + userId);
        }
        return bookings;
    }

    // API 8: Cancel booking
    @Transactional
    public void cancelBooking(Long bookingId) {
        Booking booking = bookingRepository.findById(bookingId)
                .orElseThrow(() -> new ResourceNotFoundException("Booking not found with id: " + bookingId));

        if (booking.getStatus() == BookingStatus.CANCELLED) {
            throw new BookingException("Booking already cancelled with id: " + bookingId);
        }

        booking.setStatus(BookingStatus.CANCELLED);
        bookingRepository.save(booking);

        // Free up seats
        List<Ticket> tickets = ticketRepository.findByBookingId(bookingId);
        for (Ticket ticket : tickets) {
            Seat seat = seatRepository.findById(ticket.getSeat().getId())
                    .orElseThrow(() -> new ResourceNotFoundException("Seat not found for ticket id: " + ticket.getId()));
            seat.setIsbooked(false);
            seatRepository.save(seat);
        }
    }

    private String generateQRCode(Long bookingId, String seatNumber) {
        return "QR-" + bookingId + "-" + seatNumber + "-" + UUID.randomUUID();
    }
}
