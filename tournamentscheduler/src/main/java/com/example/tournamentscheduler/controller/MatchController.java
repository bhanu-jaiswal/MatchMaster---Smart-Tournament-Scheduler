package com.example.tournamentscheduler.controller;

import com.example.tournamentscheduler.service.MatchService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.Map;

@RestController
@RequestMapping("/api/matches")
public class MatchController {

    @Autowired
    private MatchService matchService;

    // ============================================
    // PUBLIC ROUTES
    // ============================================

    // Route: GET /tournament/:tournamentId
    @GetMapping("/tournament/{tournamentId}")
    public ResponseEntity<?> getAllMatches(
            @PathVariable String tournamentId,
            @RequestParam(required = false) Integer round) {
        return matchService.getAllMatches(tournamentId, round);
    }

    // Route: GET /:matchId
    @GetMapping("/{matchId}")
    public ResponseEntity<?> getMatchDetails(@PathVariable String matchId) {
        return matchService.getMatchDetails(matchId);
    }

    // ============================================
    // ADMIN ROUTES (Protected)
    // ============================================

    // Route: PATCH /:matchId/winner
    @PatchMapping("/{matchId}/winner")
    public ResponseEntity<?> markWinner(
            @PathVariable String matchId,
            @RequestBody Map<String, String> body) {
        // Express: const { winnerTeamId } = req.body
        return matchService.markWinner(matchId, body.get("winnerTeamId"));
    }

    // Route: PATCH /:matchId/edit-winner
    @PatchMapping("/{matchId}/edit-winner")
    public ResponseEntity<?> editWinner(
            @PathVariable String matchId,
            @RequestBody Map<String, String> body) {
        // Express: const { newWinnerTeamId } = req.body
        return matchService.editWinner(matchId, body.get("newWinnerTeamId"));
    }
}