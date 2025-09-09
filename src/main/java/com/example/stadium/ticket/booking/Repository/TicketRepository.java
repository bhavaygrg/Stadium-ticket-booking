package com.example.stadium.ticket.booking.Repository;
import com.example.stadium.ticket.booking.Entity.Ticket;
import com.example.stadium.ticket.booking.Entity.User;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;
@Repository
public interface TicketRepository extends JpaRepository<Ticket, Long> {
    List<Ticket> findByBookingId(Long bookingId);
}

