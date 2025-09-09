package com.example.stadium.ticket.booking.Service;

import com.example.stadium.ticket.booking.Entity.Match;
import com.example.stadium.ticket.booking.Entity.Seat;
import com.example.stadium.ticket.booking.Exception.ResourceNotFoundException;
import com.example.stadium.ticket.booking.Repository.MatchRepository;
import com.example.stadium.ticket.booking.Repository.SeatRepository;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;
import java.util.List;

@Service
public class MatchService {

    private final MatchRepository matchRepository;
    private final SeatRepository seatRepository;

    public MatchService(MatchRepository matchRepository, SeatRepository seatRepository) {
        this.matchRepository = matchRepository;
        this.seatRepository = seatRepository;
    }

    // API 1: Get all matches (filter by stadium/date if needed)
    public List<Match> getAllMatches() {
        List<Match> matches = matchRepository.findAll();
        if (matches.isEmpty()) {
            throw new ResourceNotFoundException("No matches found");
        }
        return matches;
    }

    public List<Match> getMatchesByStadium(String stadium) {
        List<Match> matches = matchRepository.findByStadium(stadium);
        if (matches.isEmpty()) {
            throw new ResourceNotFoundException("No matches found in stadium: " + stadium);
        }
        return matches;
    }

    public Match getMatchById(Long matchId) {
        return matchRepository.findById(matchId)
                .orElseThrow(() -> new ResourceNotFoundException("Match not found with id: " + matchId));
    }

    public List<Match> getMatchesByDateRange(LocalDateTime start, LocalDateTime end) {
        List<Match> matches = matchRepository.findByMatchDateBetween(start, end);
        if (matches.isEmpty()) {
            throw new ResourceNotFoundException("No matches found between " + start + " and " + end);
        }
        return matches;
    }

    // API 2: Get available seats for a match
    public List<Seat> getAvailableSeats(Long matchId) {
        List<Seat> seats = seatRepository.findByMatchIdAndIsbookedFalse(matchId);
        if (seats.isEmpty()) {
            throw new ResourceNotFoundException("No available seats for match id: " + matchId);
        }
        return seats;
    }

    // API 3: Get match details
    public Match getMatchDetails(Long matchId) {
        return matchRepository.findById(matchId)
                .orElseThrow(() -> new ResourceNotFoundException("Match not found with id: " + matchId));
    }

    // API 4: Create a match
    public Match createMatch(Match match) {
        return matchRepository.save(match);
    }
}
