package com.example.stadium.ticket.booking.Repository;
import com.example.stadium.ticket.booking.Entity.Booking;
import com.example.stadium.ticket.booking.Entity.User;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;
@Repository
public interface BookingRepository extends JpaRepository<Booking, Long> {
    List<Booking> findByUserId(Long userId);
    List<Booking> findByMatchId(Long matchId);
}
