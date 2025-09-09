package com.example.stadium.ticket.booking.Service;

import com.example.stadium.ticket.booking.Entity.Booking;
import com.example.stadium.ticket.booking.Entity.Payment;
import com.example.stadium.ticket.booking.Enums.BookingStatus;
import com.example.stadium.ticket.booking.Enums.PaymentMethod;
import com.example.stadium.ticket.booking.Enums.PaymentStatus;
import com.example.stadium.ticket.booking.Exception.ResourceNotFoundException;
import com.example.stadium.ticket.booking.Exception.BookingException;
import com.example.stadium.ticket.booking.Exception.PaymentFailedException;
import com.example.stadium.ticket.booking.Repository.BookingRepository;
import com.example.stadium.ticket.booking.Repository.PaymentRepository;
import jakarta.transaction.Transactional;
import org.springframework.stereotype.Service;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.UUID;

@Service
public class PaymentService {

    private final PaymentRepository paymentRepository;
    private final BookingRepository bookingRepository;

    public PaymentService(PaymentRepository paymentRepository,
                          BookingRepository bookingRepository) {
        this.paymentRepository = paymentRepository;
        this.bookingRepository = bookingRepository;
    }

    // API 6: Process payment for a booking
    @Transactional
    public Payment processPayment(Long bookingId, BigDecimal amount, PaymentMethod method) {
        Booking booking = bookingRepository.findById(bookingId)
                .orElseThrow(() -> new ResourceNotFoundException("Booking not found with id: " + bookingId));

        if (booking.getStatus() == BookingStatus.CANCELLED) {
            throw new BookingException("Cannot pay for a cancelled booking");
        }

        if (amount.compareTo(booking.getTotalAmount()) != 0) {
            throw new BookingException("Payment amount does not match booking total");
        }

        // Create payment record
        Payment payment = new Payment();
        payment.setBooking(booking); // ✅ fixed null pointer
        payment.setAmount(amount);
        payment.setMethod(method);
        payment.setStatus(PaymentStatus.PENDING);
        payment.setTransactionId("TXN-" + UUID.randomUUID());
        payment.setPaymentTime(LocalDateTime.now());

        Payment savedPayment = paymentRepository.save(payment);

        // Simulate external payment gateway call
        boolean gatewaySuccess = simulateGateway();

        if (gatewaySuccess) {
            savedPayment.setStatus(PaymentStatus.SUCCESS);
            booking.setStatus(BookingStatus.CONFIRMED);
        } else {
            savedPayment.setStatus(PaymentStatus.FAILED);
            booking.setStatus(BookingStatus.PENDING); // can retry
            throw new PaymentFailedException("Payment failed for booking id: " + bookingId);
        }

        bookingRepository.save(booking);
        return paymentRepository.save(savedPayment);
    }

    // Refund process (on cancel)
    @Transactional
    public Payment processRefund(Long bookingId) {
        Booking booking = bookingRepository.findById(bookingId)
                .orElseThrow(() -> new ResourceNotFoundException("Booking not found with id: " + bookingId));

        Payment payment = paymentRepository.findByBookingId(bookingId)
                .orElseThrow(() -> new ResourceNotFoundException("No payment found for booking id: " + bookingId));

        if (payment.getStatus() != PaymentStatus.SUCCESS) {
            throw new BookingException("Refund not applicable. Payment not successful");
        }

        payment.setStatus(PaymentStatus.REFUNDED);
        payment.setPaymentTime(LocalDateTime.now());

        booking.setStatus(BookingStatus.CANCELLED);

        bookingRepository.save(booking);
        return paymentRepository.save(payment);
    }

    // Simulated payment gateway response
    private boolean simulateGateway() {
        return Math.random() > 0.2; // 80% success rate for demo
    }
}
