package com.example.stadium.ticket.booking.Entity;

import com.example.stadium.ticket.booking.Enums.PaymentMethod;
import com.example.stadium.ticket.booking.Enums.PaymentStatus;
import jakarta.persistence.*;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.math.BigDecimal;
import java.time.LocalDateTime;

@AllArgsConstructor
@NoArgsConstructor
@Getter
@Setter
@Entity
@Table(name = "payments")
public class Payment {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;


    @OneToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "booking_id", nullable = false)
    private Booking booking;


    private BigDecimal amount;


    @Enumerated(EnumType.STRING)
    private PaymentMethod method;


    @Enumerated(EnumType.STRING)
    private PaymentStatus status;


    private String provider;
    private String providerPaymentId;
    private LocalDateTime paymentTime;
    private String transactionId;


// Getters & Setters
}
