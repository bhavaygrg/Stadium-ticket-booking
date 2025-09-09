package com.example.stadium.ticket.booking.Repository;
import com.example.stadium.ticket.booking.Entity.Match;
import com.example.stadium.ticket.booking.Entity.User;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;
import java.time.LocalDateTime;
import java.util.List;

@Repository
public interface MatchRepository extends JpaRepository<Match, Long> {
    List<Match> findByStadium(String stadium);
    List<Match> findByMatchDateBetween(LocalDateTime start, LocalDateTime end);
}
