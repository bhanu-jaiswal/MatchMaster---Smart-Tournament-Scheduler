package com.example.tournamentscheduler.controller;

import com.example.tournamentscheduler.model.Team;
import com.example.tournamentscheduler.model.Tournament;
import com.example.tournamentscheduler.service.impl.TournamentServiceImpl;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/tournaments") // Base path
public class TournamentController {

    @Autowired
    private TournamentServiceImpl tournamentService;

    // ============================================
    // 1. CREATE TOURNAMENT
    // Route: POST /
    // ============================================
    @PostMapping
    public ResponseEntity<?> createTournament(@RequestBody Tournament tournament) {
        return tournamentService.createTournament(tournament);
    }

    // ============================================
    // 2. ADD TEAMS
    // Route: POST /:tournamentId/teams
    // ============================================
    @PostMapping("/{tournamentId}/teams")
    public ResponseEntity<?> addTeamsToTournament(
            @PathVariable String tournamentId,
            @RequestBody Map<String, List<Team>> body) {

        List<Team> teams = body.get("teams");
        return tournamentService.addTeams(tournamentId, teams);
    }

    // ============================================
    // 3. GENERATE BRACKET
    // Route: POST /:tournamentId/generate-bracket
    // ============================================
    @PostMapping("/{tournamentId}/generate-bracket")
    public ResponseEntity<?> generateBracket(@PathVariable String tournamentId) {
        return tournamentService.generateBracket(tournamentId);
    }

    // ============================================
    // 4. UPDATE STATUS
    // Route: PATCH /:tournamentId/status
    // ============================================
    @PatchMapping("/{tournamentId}/status")
    public ResponseEntity<?> updateTournamentStatus(
            @PathVariable String tournamentId,
            @RequestBody Map<String, String> body) {

        String status = body.get("status");
        return tournamentService.updateTournamentStatus(tournamentId, status);
    }

    // ============================================
    // 5. DELETE TOURNAMENT
    // Route: DELETE /:tournamentId
    // ============================================
    @DeleteMapping("/{tournamentId}")
    public ResponseEntity<?> deleteTournament(@PathVariable String tournamentId) {
        return tournamentService.deleteTournament(tournamentId);
    }

    // ============================================
    // 6. GET BY EVENT (Public)
    // Route: GET /by-event/:eventId
    // ============================================
    @GetMapping("/by-event/{eventId}")
    public ResponseEntity<?> getTournamentsByEvent(@PathVariable String eventId) {
        return tournamentService.getTournamentsByEvent(eventId);
    }

    // ============================================
    // 7. GET DETAILS (Public)
    // Route: GET /:tournamentId
    // ============================================
    @GetMapping("/{tournamentId}")
    public ResponseEntity<?> getTournament(@PathVariable String tournamentId) {
        return tournamentService.getTournament(tournamentId);
    }
}