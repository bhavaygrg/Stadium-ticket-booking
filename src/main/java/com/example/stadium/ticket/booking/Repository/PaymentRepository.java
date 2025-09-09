package com.example.stadium.ticket.booking.Repository;
import com.example.stadium.ticket.booking.Entity.Payment;
import com.example.stadium.ticket.booking.Entity.User;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;
import java.util.Optional;
@Repository
public interface PaymentRepository extends JpaRepository<Payment, Long> {
    Optional<Payment> findByBookingId(Long bookingId);
}
