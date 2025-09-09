package com.example.stadium.ticket.booking.Repository;
import com.example.stadium.ticket.booking.Entity.Payment;
import com.example.stadium.ticket.booking.Entity.SeatHold;
import com.example.stadium.ticket.booking.Entity.User;
import com.example.stadium.ticket.booking.Enums.HoldStatus;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;
@Repository
public interface SeatHoldRepository extends JpaRepository<SeatHold, String> {

    List<SeatHold> findByStatus(HoldStatus status);

    List<SeatHold> findByExpiryTimeBeforeAndStatus(LocalDateTime expiryTime, HoldStatus status);
}
