package com.example.stadium.ticket.booking.Repository;
import com.example.stadium.ticket.booking.Entity.Seat;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;
@Repository
public interface SeatRepository extends JpaRepository<Seat, Long> {
    List<Seat> findByMatchIdAndIsbookedFalse(Long matchId);
    List<Seat> findByMatchId(Long matchId);
    Optional<Seat> findByMatchIdAndSeatNumber(Long matchId, String seatNumber);
}
