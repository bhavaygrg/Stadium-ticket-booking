package com.example.stadium.ticket.booking.Controller;

import com.example.stadium.ticket.booking.Entity.Match;
import com.example.stadium.ticket.booking.Entity.Seat;
import com.example.stadium.ticket.booking.Service.MatchService;
import org.springframework.web.bind.annotation.*;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;

@RestController
@RequestMapping("/api")
public class MatchController {

    private final MatchService matchService;

    public MatchController(MatchService matchService) {
        this.matchService = matchService;
    }

    // API 1: Get all matches
    @GetMapping("/matches")
    public List<Match> getAllMatches() {
        return matchService.getAllMatches();
    }

    // Filter by stadium
    @GetMapping("/stadium/{stadium}")
    public List<Match> getMatchesByStadium(@PathVariable String stadium) {
        return matchService.getMatchesByStadium(stadium);
    }

    // Filter by date range
    @GetMapping("/daterange")
    public List<Match> getMatchesByDateRange(@RequestParam LocalDateTime start,
                                             @RequestParam LocalDateTime end) {
        return matchService.getMatchesByDateRange(start, end);
    }

    // API 2: Get available seats for a match
    @GetMapping("/{matchId}/seats")
    public List<Seat> getAvailableSeats(@PathVariable Long matchId) {
        return matchService.getAvailableSeats(matchId);
    }

    // API 3: Get match details
    @GetMapping("/{matchId}")
    public Optional<Match> getMatchDetails(@PathVariable Long matchId) {
        return Optional.ofNullable(matchService.getMatchDetails(matchId));
    }
    // ✅ API 4: Create a new match (POST)
    @PostMapping("/create")
    public Match createMatch(@RequestBody Match match) {
        return matchService.createMatch(match);
    }
}
