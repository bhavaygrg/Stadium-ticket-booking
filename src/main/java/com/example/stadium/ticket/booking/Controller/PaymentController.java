package com.example.stadium.ticket.booking.Controller;

import com.example.stadium.ticket.booking.Entity.Match;
import com.example.stadium.ticket.booking.Entity.Payment;
import com.example.stadium.ticket.booking.Entity.Seat;
import com.example.stadium.ticket.booking.Enums.PaymentMethod;
import com.example.stadium.ticket.booking.Service.MatchService;
import com.example.stadium.ticket.booking.Service.PaymentService;
import org.springframework.web.bind.annotation.*;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;

@RestController
@RequestMapping("/api/payments")
public class PaymentController {

    private final PaymentService paymentService;

    public PaymentController(PaymentService paymentService) {
        this.paymentService = paymentService;
    }

    // API 6: Process payment
    @PostMapping("/process")
    public Payment processPayment(@RequestParam Long bookingId,
                                  @RequestParam BigDecimal amount,
                                  @RequestParam PaymentMethod method) {
        return paymentService.processPayment(bookingId, amount, method);
    }

    // Refund (if booking cancelled)
    @PostMapping("/refund/{bookingId}")
    public Payment processRefund(@PathVariable Long bookingId) {
        return paymentService.processRefund(bookingId);
    }
}
