package com.example.stadium.ticket.booking.Service;

import com.example.stadium.ticket.booking.Entity.*;
import com.example.stadium.ticket.booking.Enums.BookingStatus;
import com.example.stadium.ticket.booking.Enums.HoldStatus;
import com.example.stadium.ticket.booking.Repository.*;
import jakarta.transaction.Transactional;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Service;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.*;
@Service
public class SeatManagementService {

    private final SeatRepository seatRepository;
    private final SeatHoldRepository seatHoldRepository;

    public SeatManagementService(SeatRepository seatRepository,
                                 SeatHoldRepository seatHoldRepository) {
        this.seatRepository = seatRepository;
        this.seatHoldRepository = seatHoldRepository;
    }

    // Release all expired holds every 1 minute
    @Scheduled(fixedRate = 60000)
    @Transactional
    public void releaseExpiredHolds() {
        List<SeatHold> expiredHolds = seatHoldRepository
                .findByExpiryTimeBeforeAndStatus(LocalDateTime.now(), HoldStatus.ACTIVE);

        for (SeatHold hold : expiredHolds) {
            for (String seatNo : hold.getSeatNumbers()) {
                Seat seat = seatRepository.findByMatchIdAndSeatNumber(hold.getMatchId(), seatNo)
                        .orElseThrow(() -> new NoSuchElementException("Seat not found: " + seatNo));
                seat.setIsbooked(false); // free up seat
                seatRepository.save(seat);
            }
            hold.setStatus(HoldStatus.EXPIRED);
            seatHoldRepository.save(hold);
        }
    }

    // Confirm a hold (called by BookingService when booking is created)
    @Transactional
    public void confirmHold(String holdId) {
        SeatHold hold = seatHoldRepository.findById(holdId)
                .orElseThrow(() -> new NoSuchElementException("SeatHold not found"));

        if (hold.getStatus() != HoldStatus.ACTIVE) {
            throw new IllegalStateException("Hold cannot be confirmed. Current status: " + hold.getStatus());
        }

        hold.setStatus(HoldStatus.CONVERTED);
        seatHoldRepository.save(hold);
    }
}
