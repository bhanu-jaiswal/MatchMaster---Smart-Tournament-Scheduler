package com.example.tournamentscheduler.service.impl;

import com.example.tournamentscheduler.model.Match;
import com.example.tournamentscheduler.model.Team;
import com.example.tournamentscheduler.model.Tournament;
import com.example.tournamentscheduler.repository.MatchRepository;
import com.example.tournamentscheduler.repository.TeamRepository;
import com.example.tournamentscheduler.repository.TournamentRepository;
import com.example.tournamentscheduler.service.TeamService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Service;

import java.util.*;

@Service
public class TeamServiceImpl implements TeamService {

    @Autowired private TeamRepository teamRepository;
    @Autowired private TournamentRepository tournamentRepository;
    @Autowired private MatchRepository matchRepository;

    private final List<String> VALID_STANDINGS = List.of("winner", "runnerUp", "semiFinalist1", "semiFinalist2", "none");

    // ============================================
    // 1. GET ALL TEAMS IN TOURNAMENT
    // ============================================
    @Override
    public ResponseEntity<?> getTeamsInTournament(String tournamentId) {
        if (!tournamentRepository.existsById(tournamentId)) {
            return ResponseEntity.status(404).body(Map.of("success", false, "message", "Tournament not found"));
        }
        List<Team> teams = teamRepository.findByTournamentId(tournamentId);
        return ResponseEntity.ok(Map.of("success", true, "data", teams, "count", teams.size()));
    }

    // ============================================
    // 2. GET SINGLE TEAM DETAILS
    // ============================================
    @Override
    public ResponseEntity<?> getTeamDetails(String teamId) {
        Optional<Team> teamOpt = teamRepository.findById(teamId);
        if (teamOpt.isEmpty()) {
            return ResponseEntity.status(404).body(Map.of("success", false, "message", "Team not found"));
        }
        // Populate Tournament info manually
        Team team = teamOpt.get();
        Optional<Tournament> tournOpt = tournamentRepository.findById(team.getTournamentId());

        Map<String, Object> response = new HashMap<>();
        response.put("team", team);
        tournOpt.ifPresent(t -> response.put("tournament", Map.of("name", t.getName(), "status", t.getStatus())));

        return ResponseEntity.ok(Map.of("success", true, "data", response));
    }

    // ============================================
    // 3. GET TEAMS WITH BYE STATUS
    // ============================================
    @Override
    public ResponseEntity<?> getTeamsWithBye(String tournamentId) {
        Optional<Tournament> tOpt = tournamentRepository.findById(tournamentId);
        if (tOpt.isEmpty()) {
            return ResponseEntity.status(404).body(Map.of("success", false, "message", "Tournament not found"));
        }

        // In MERN you populated 'teamsWithBye'. Here we must fetch them manually using the ID list.
        List<String> byeTeamIds = tOpt.get().getTeamsWithBye();
        List<Team> byeTeams = (List<Team>) teamRepository.findAllById(byeTeamIds);

        return ResponseEntity.ok(Map.of(
                "success", true,
                "data", byeTeams,
                "count", byeTeams.size(),
                "message", byeTeams.size() + " teams received bye"
        ));
    }

    // ============================================
    // 4. GET TEAMS BY STANDING
    // ============================================
    @Override
    public ResponseEntity<?> getTeamsByStanding(String tournamentId, String standing) {
        if (standing != null && !VALID_STANDINGS.contains(standing)) {
            return ResponseEntity.badRequest().body(Map.of("success", false, "message", "Invalid standing"));
        }

        List<Team> teams;
        if (standing != null) {
            teams = teamRepository.findByTournamentIdAndPreviousStanding(tournamentId, standing);
        } else {
            teams = teamRepository.findByTournamentId(tournamentId);
        }

        return ResponseEntity.ok(Map.of("success", true, "data", teams, "count", teams.size()));
    }

    // ============================================
    // 5. UPDATE TEAM
    // ============================================
    @Override
    public ResponseEntity<?> updateTeam(String teamId, Team teamData) {
        Optional<Team> tOpt = teamRepository.findById(teamId);
        if (tOpt.isEmpty()) return ResponseEntity.status(404).body(Map.of("message", "Team not found"));

        Team team = tOpt.get();

        if (teamData.getPreviousStanding() != null && !VALID_STANDINGS.contains(teamData.getPreviousStanding())) {
            return ResponseEntity.badRequest().body(Map.of("message", "Invalid standing"));
        }

        if (teamData.getName() != null) team.setName(teamData.getName().trim());
        if (teamData.getPreviousStanding() != null) team.setPreviousStanding(teamData.getPreviousStanding());

        teamRepository.save(team);
        return ResponseEntity.ok(Map.of("success", true, "message", "Team updated", "data", team));
    }

    // ============================================
    // 6. DELETE TEAM (Logic: Check bracket -> Update Tournament -> Delete Team)
    // ============================================
    @Override
    public ResponseEntity<?> deleteTeam(String teamId) {
        Optional<Team> teamOpt = teamRepository.findById(teamId);
        if (teamOpt.isEmpty()) return ResponseEntity.status(404).body(Map.of("message", "Team not found"));
        Team team = teamOpt.get();

        Optional<Tournament> tournOpt = tournamentRepository.findById(team.getTournamentId());
        if (tournOpt.isPresent()) {
            Tournament tournament = tournOpt.get();
            if (tournament.getTotalRounds() > 0) {
                return ResponseEntity.badRequest().body(Map.of("success", false, "message", "Cannot delete team after bracket generation"));
            }
            // Remove from tournament lists
            tournament.getTeams().remove(teamId);
            tournament.setTotalTeams(tournament.getTotalTeams() - 1);
            tournamentRepository.save(tournament);
        }

        teamRepository.deleteById(teamId);
        return ResponseEntity.ok(Map.of("success", true, "message", "Team deleted successfully"));
    }

    // ============================================
    // 7. GET TEAM STATS
    // ============================================
    @Override
    public ResponseEntity<?> getTeamStats(String teamId) {
        Optional<Team> teamOpt = teamRepository.findById(teamId);
        if (teamOpt.isEmpty()) return ResponseEntity.status(404).body(Map.of("message", "Team not found"));
        Team team = teamOpt.get();

        // Logic: Find matches where team is either team1 or team2
        List<Match> allMatches = matchRepository.findByTeam1OrTeam2(teamId, teamId);

        int wins = 0;
        int losses = 0;
        int completed = 0;
        int pending = 0;

        for (Match m : allMatches) {
            if ("completed".equals(m.getStatus())) {
                completed++;
                if (teamId.equals(m.getWinner())) {
                    wins++;
                } else {
                    losses++;
                }
            } else {
                pending++;
            }
        }

        // Determine Position (Champion check)
        String position = null;
        // Optimization: In a real app we might query the Bracket, but here we can check if they won the final round match?
        // Or simpler: Check tournament logic if we stored 'champion' there?
        // Your MERN Code: checks tournament.champion
        // We haven't added 'champion' to Tournament model yet, but Bracket has it.
        // For now, let's leave it null or add champion field to Tournament model update.

        Map<String, Object> stats = new HashMap<>();
        stats.put("totalMatches", allMatches.size());
        stats.put("completedMatches", completed);
        stats.put("pendingMatches", pending);
        stats.put("wins", wins);
        stats.put("losses", losses);
        stats.put("winPercentage", completed > 0 ? String.format("%.2f", (double) wins / completed * 100) : 0);

        Map<String, Object> data = new HashMap<>();
        data.put("teamId", team.getId());
        data.put("name", team.getName());
        data.put("statistics", stats);
        data.put("position", position);

        return ResponseEntity.ok(Map.of("success", true, "data", data));
    }

    // ============================================
    // 8. SEARCH TEAMS
    // ============================================
    @Override
    public ResponseEntity<?> searchTeams(String tournamentId, String query) {
        if (query == null || query.trim().isEmpty()) {
            return ResponseEntity.badRequest().body(Map.of("message", "Search query required"));
        }
        List<Team> teams = teamRepository.searchByName(tournamentId, query);
        return ResponseEntity.ok(Map.of("success", true, "data", teams, "count", teams.size(), "searchQuery", query));
    }

    // ============================================
    // 9. BULK UPDATE STANDING
    // ============================================
    @Override
    public ResponseEntity<?> bulkUpdateStanding(String tournamentId, List<Map<String, String>> updates) {
        if (updates == null || updates.isEmpty()) {
            return ResponseEntity.badRequest().body(Map.of("message", "Updates array required"));
        }

        List<Map<String, Object>> results = new ArrayList<>();

        for (Map<String, String> update : updates) {
            String teamId = update.get("teamId");
            String standing = update.get("previousStanding");

            if (!VALID_STANDINGS.contains(standing)) {
                results.add(Map.of("teamId", teamId, "success", false, "message", "Invalid standing"));
                continue;
            }

            Optional<Team> tOpt = teamRepository.findById(teamId);
            if (tOpt.isPresent()) {
                Team team = tOpt.get();
                team.setPreviousStanding(standing);
                teamRepository.save(team);
                results.add(Map.of("teamId", teamId, "success", true, "message", "Updated to " + standing));
            } else {
                results.add(Map.of("teamId", teamId, "success", false, "message", "Team not found"));
            }
        }

        return ResponseEntity.ok(Map.of("success", true, "message", "Bulk update completed", "results", results));
    }
}