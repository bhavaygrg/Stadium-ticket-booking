package com.example.stadium.ticket.booking.Enums;

public enum HoldStatus {
    ACTIVE,     // Seat hold is currently valid
    EXPIRED,    // Hold expired (after 10 mins or manual release)
    CONVERTED   // Hold converted into a confirmed Booking
}
