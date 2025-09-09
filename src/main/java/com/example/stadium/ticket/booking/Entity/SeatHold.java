package com.example.stadium.ticket.booking.Entity;

import com.example.stadium.ticket.booking.Enums.HoldStatus;
import jakarta.persistence.*;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;

@AllArgsConstructor
@NoArgsConstructor
@Getter
@Setter
@Entity
public class SeatHold {
    @Id
    private String holdId;
    private Long userId;
    private Long matchId;
    @ElementCollection
    private List<String> seatNumbers;
    private LocalDateTime expiryTime;
    private BigDecimal totalAmount;
    @Enumerated(EnumType.STRING)
    private HoldStatus status; // ACTIVE, EXPIRED, CONVERTED
}
