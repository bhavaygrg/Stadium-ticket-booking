Task : Design a simplified system for a 'Book ticket'

feature. What are the key components, how would they interact, and what

considerations would you have for data storage and user experience?

# **Approach**

The Stadium Ticket Booking System is designed to handle user authentication, browsing of matches, seat selection, booking, payment, and post-booking management (view/cancel).

This document covers the system architecture, API contracts, database schema, and flow diagrams.

# Analysis

![Untitled diagram _ Mermaid Chart-2025-09-09-090032.png](attachment:f3487a76-e782-49d5-ad79-c56d75153600:Untitled_diagram___Mermaid_Chart-2025-09-09-090032.png)

![Untitled diagram _ Mermaid Chart-2025-09-09-090136.png](attachment:8e27877e-fc2c-4fa3-bfd3-6c223cce6ef0:Untitled_diagram___Mermaid_Chart-2025-09-09-090136.png)

![Untitled diagram _ Mermaid Chart-2025-09-09-090229.png](attachment:892cb5a9-8062-4eb0-99f0-46cbe2ac3e15:Untitled_diagram___Mermaid_Chart-2025-09-09-090229.png)

# **Authentication & Authorization**

- Implemented with **Spring Security + JWT** (or can integrate with Keycloak).
- Roles:
    - **USER** → browse matches, book tickets, manage own bookings
    - **ADMIN** → create matches, manage stadium data

# Core User Flow

### Phase 1: Browse & Select

1. User opens app → **API 1**: Get matches
2. User selects match → **API 2**: Get available seats
3. User views details → **API 3**: Match info

### Phase 2: Book & Hold

1. User selects seats → **API 4**: Hold seats (10 min hold to avoid double booking)
2. User sees booking summary + countdown

### Phase 3: Payment & Confirmation

1. User clicks "Proceed to Pay" → **API 5**: Create booking
2. User pays → **API 6**: Process payment
3. System confirms booking + generates QR ticket

### Phase 4: Manage Bookings

1. User views all bookings → **API 7**
2. User cancels booking → **API 8**

# API Contracts

- **API 1**: `GET /api/matches` → List matches
- **API 2**: `GET /api/matches/{matchId}/seats` → Available seats
- **API 3**: `GET /api/matches/{matchId}` → Match info
- **API 4**: `POST /api/seats/hold` → Temp hold seats
- **API 5**: `POST /api/bookings` → Confirm booking
- **API 6**: `POST /api/payments` → Process payment
- **API 7**: `GET /api/bookings/user/{userId}` → Get user bookings
- **API 8**: `DELETE /api/bookings/{bookingId}` → Cancel booking

# **Service Layer Architecture**

- **MatchService**
    - `getAllMatches()`
    - `getAvailableSeats(matchId)`
    - `getMatchDetails(matchId)`
- **BookingService**
    - `holdSeats(request)`
    - `createBooking(holdId)`
    - `getUserBookings(userId)`
    - `cancelBooking(bookingId)`
- **PaymentService**
    - `processPayment(bookingId, paymentDetails)`
    - `processRefund(bookingId)`
- **SeatManagementService**
    - `checkSeatAvailability(matchId, seatIds)`
    - `holdSeats(matchId, seatIds, userId)`
    - `releaseExpiredHolds()` (background job)
    - `confirmSeatBooking(holdId)`

# Database Design

![Untitled diagram _ Mermaid Chart-2025-09-09-112711.png](attachment:6f206c93-3af6-411d-91ef-a4a58013b227:Untitled_diagram___Mermaid_Chart-2025-09-09-112711.png)

### Relationships

- **User (1) → (N) Booking**
- **Match (1) → (N) Seat**
- **Match (1) → (N) Booking**
- **Booking (1) → (1) Payment**
- **Booking (1) → (N) Seat (via bookingId)**
- **User (1) → (N) SeatHold**

# Entities

User

 Match

 Booking

Seat

SeatHold

 Payment

# **Data Storage**

- **PostgreSQL** → persistent storage for matches, seats, bookings, payments, audit
- **Redis** → active seat holds with TTL (10 mins)
    - Key format: `hold:{matchId}:{seatNumber}` → value = `{holdId,userId}` with `EX=600`

# **Double Booking Protection**

- On Hold: Redis `SET NX EX` per seat → prevents duplicates
- On Confirm: DB transaction checks via `SELECT ... FOR UPDATE` or unique `(bookingId, seatId)`

# Some Critical functionality:

## **Transaction Managemen**

- **Spring @Transactional** will be used for atomic operations.
- Critical flows:
    - **Seat Hold**: must ensure seats are locked for only 1 user
    - **Booking Confirmation**: insert Booking, update Seat status, insert Payment — all inside **1 transaction**
- Rollback strategy:
    - If payment fails → rollback booking, release seats
    - If DB update fails → rollback entire transaction

## Exception Handling

### Custom Exceptions

- **ResourceNotFoundException** → Thrown when requested data (Match, Seat, Booking, etc.) does not exist in the database.
- **BookingException** → Raised for booking-related errors (e.g., seat already booked, hold expired).
- **PaymentException** → Used when payment gateway/transaction fails.

---

### Global Exception Handler

The `GlobalExceptionHandler` class intercepts exceptions and sends a structured response.

Each response typically contains:

- `timestamp` – When the error occurred.
- `status` – HTTP status code.
- `error` – Type of error.
- `message` – Human-readable explanation.
- `path` – The API endpoint that caused the error.

## Some things I would like to add but didn’t have enough time:

### Concurrency Control

- **Optimistic Locking**
    - Add `@Version` field in entities like `Seat` and `Booking`.
    - Prevents multiple updates on the same seat at the same time.

```java
@Version
private Long version;

```

- **Pessimistic Locking**
    - While confirming a booking → `SELECT ... FOR UPDATE` on seat rows to block concurrent writes.
    - Ensures two users cannot book the same seat simultaneously.
- **Redis Locks**
    - During hold, use `SETNX` (SET if not exists) with TTL=600 sec.
    - Prevents race conditions for seat reservation.

### Caching

- **Use Redis / Spring Cache** for performance:
    - Cache match listings → `@Cacheable("matches")`
    - Cache seat availability queries per match (refresh after booking).
    - Store active holds in Redis with expiry (10 minutes).
- **Cache invalidation strategy**:
    - On booking confirmation → invalidate cache for that match’s seat availability.
    - On cancellation/hold expiry → refresh seat availability cache.
