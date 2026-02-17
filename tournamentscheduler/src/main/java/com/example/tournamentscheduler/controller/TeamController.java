package com.example.tournamentscheduler.controller;

import com.example.tournamentscheduler.model.Team;
import com.example.tournamentscheduler.service.TeamService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/teams")
public class TeamController {

    @Autowired
    private TeamService teamService;

    // ============================================
    // PUBLIC ROUTES
    // ============================================

    // Route: GET /tournament/:tournamentId
    @GetMapping("/tournament/{tournamentId}")
    public ResponseEntity<?> getTeamsInTournament(@PathVariable String tournamentId) {
        return teamService.getTeamsInTournament(tournamentId);
    }

    // Route: GET /:teamId
    @GetMapping("/{teamId}")
    public ResponseEntity<?> getTeamDetails(@PathVariable String teamId) {
        return teamService.getTeamDetails(teamId);
    }

    // Route: GET /tournament/:tournamentId/bye
    @GetMapping("/tournament/{tournamentId}/bye")
    public ResponseEntity<?> getTeamsWithBye(@PathVariable String tournamentId) {
        return teamService.getTeamsWithBye(tournamentId);
    }

    // Route: GET /tournament/:tournamentId/standing
    @GetMapping("/tournament/{tournamentId}/standing")
    public ResponseEntity<?> getTeamsByStanding(
            @PathVariable String tournamentId,
            @RequestParam(required = false) String standing) {
        return teamService.getTeamsByStanding(tournamentId, standing);
    }

    // Route: GET /:teamId/stats
    @GetMapping("/{teamId}/stats")
    public ResponseEntity<?> getTeamStats(@PathVariable String teamId) {
        return teamService.getTeamStats(teamId);
    }

    // Route: GET /tournament/:tournamentId/search
    @GetMapping("/tournament/{tournamentId}/search")
    public ResponseEntity<?> searchTeams(
            @PathVariable String tournamentId,
            @RequestParam String query) {
        return teamService.searchTeams(tournamentId, query);
    }

    // ============================================
    // ADMIN ROUTES (Protected)
    // ============================================

    // Route: PATCH /:teamId
    @PatchMapping("/{teamId}")
    public ResponseEntity<?> updateTeam(@PathVariable String teamId, @RequestBody Team team) {
        return teamService.updateTeam(teamId, team);
    }

    // Route: DELETE /:teamId
    @DeleteMapping("/{teamId}")
    public ResponseEntity<?> deleteTeam(@PathVariable String teamId) {
        return teamService.deleteTeam(teamId);
    }

    // Route: PATCH /tournament/:tournamentId/bulk-update-standing
    @PatchMapping("/tournament/{tournamentId}/bulk-update-standing")
    public ResponseEntity<?> bulkUpdateStanding(
            @PathVariable String tournamentId,
            @RequestBody Map<String, List<Map<String, String>>> body) {
        // Body expected: { "updates": [ ... ] }
        return teamService.bulkUpdateStanding(tournamentId, body.get("updates"));
    }
}