package com.example.tournamentscheduler.service.impl;

import com.example.tournamentscheduler.model.*;
import com.example.tournamentscheduler.repository.*;
import com.example.tournamentscheduler.service.TournamentService;
import com.example.tournamentscheduler.utils.BracketGenerator;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Service;
import java.util.*;
import java.util.stream.Collectors;



@Service

public class TournamentServiceImpl implements TournamentService {

    @Autowired private TournamentRepository tournamentRepository;
    @Autowired private TeamRepository teamRepository;
    @Autowired private MatchRepository matchRepository;
    @Autowired private BracketRepository bracketRepository;
    @Autowired private BracketGenerator bracketUtils; // Inject the Utils



// ============================================
// CREATE TOURNAMENT
// ============================================

    public ResponseEntity<?> createTournament(Tournament tournament) {
        try {
            if (tournament.getEventId() == null || tournament.getName() == null) {
                return ResponseEntity.badRequest().body(Map.of("success", false, "message", "Event ID and name are required"));
            }
// Defaults
            tournament.setTeams(new ArrayList<>());
            tournament.setStatus("upcoming");
            tournament.setCurrentRound(1);

            Tournament saved = tournamentRepository.save(tournament);

            return ResponseEntity.status(201).body(Map.of("success", true, "message", "Tournament created successfully", "data", saved));

        } catch (Exception e) {

            return ResponseEntity.status(500).body(Map.of("success", false, "message", e.getMessage()));
        }
    }

// ============================================
// ADD TEAMS
// ============================================

    public ResponseEntity<?> addTeams(String tournamentId, List<Team> teamsData) {
        try {
            if (teamsData == null || teamsData.isEmpty()) {
                return ResponseEntity.badRequest().body(Map.of("success", false, "message", "Teams array is required"));

            }
            Optional<Tournament> tOpt = tournamentRepository.findById(tournamentId);
            if (tOpt.isEmpty()) return ResponseEntity.status(404).body(Map.of("success", false, "message", "Tournament not found"));
            Tournament tournament = tOpt.get();
            List<Team> savedTeams = new ArrayList<>();
            for (Team t : teamsData) {
                t.setTournamentId(tournamentId);

// Handle optional fields

                if (t.getPreviousStanding() == null) t.setPreviousStanding("none");
                savedTeams.add(teamRepository.save(t));
            }
// Update tournament
            List<String> teamIds = savedTeams.stream().map(Team::getId).collect(Collectors.toList());
            tournament.setTeams(teamIds);
            tournament.setTotalTeams(teamIds.size());
            tournamentRepository.save(tournament);
            return ResponseEntity.ok(Map.of("success", true, "message", savedTeams.size() + " teams added successfully", "data", tournament));
        } catch (Exception e) {
            return ResponseEntity.status(500).body(Map.of("success", false, "message", e.getMessage()));
        }
    }

// ============================================
// GENERATE BRACKET (The Logic from your Controller)
// ============================================

    public ResponseEntity<?> generateBracket(String tournamentId) {
        try {
            Optional<Tournament> tOpt = tournamentRepository.findById(tournamentId);
            if (tOpt.isEmpty()) return ResponseEntity.status(404).body(Map.of("success", false, "message", "Tournament not found"));
            Tournament tournament = tOpt.get();
            List<Team> teams = teamRepository.findByTournamentId(tournamentId);
            if (teams.isEmpty()) return ResponseEntity.badRequest().body(Map.of("success", false, "message", "Cannot generate bracket without teams"));

// Step 1: Calculate rounds and byes

            int totalRounds = bracketUtils.calculateTotalRounds(teams.size());
            int totalByes = bracketUtils.calculateByes(teams.size());

// Step 2: Assign byes
            Map<String, List<Team>> byeData = bracketUtils.assignByesByPriority(teams, totalByes);
            List<Team> teamsWithBye = byeData.get("teamsWithBye");
            List<Team> teamsInRound1 = byeData.get("teamsInRound1");

// Step 3: Round 1 Matches
            List<Match> round1Matches = bracketUtils.generateRound1Matches(teamsInRound1);
// Step 4: Prepare Round 2
            int round2Count = (int) Math.ceil(( (teamsInRound1.size() / 2.0) + teamsWithBye.size() ) / 2.0);
            List<Match> round2Matches = new ArrayList<>();
            for (int i = 0; i < round2Count; i++) {
                Match m = new Match();
                m.setRound(2);
                m.setMatchNumber(i + 1);
                m.setStatus("pending");
                m.setTournamentId(tournamentId);
                round2Matches.add(m);
            }

// SAVE R2 Matches first to get IDs for linking
            round2Matches = matchRepository.saveAll(round2Matches);
// Step 5: Link R1 -> R2
            bracketUtils.linkMatchesToNextRound(round1Matches, round2Matches);
            round1Matches.forEach(m -> m.setTournamentId(tournamentId));
// Save R1 (now linked)
            matchRepository.saveAll(round1Matches);
// Step 6: Create subsequent rounds (R3 to Total)
            List<Match> previousRoundMatches = round2Matches;
            for (int r = 3; r <= totalRounds; r++) {
                int nextRoundCount = previousRoundMatches.size() / 2;
                List<Match> nextRoundMatches = new ArrayList<>();
                for (int i = 0; i < nextRoundCount; i++) {
                    Match m = new Match();
                    m.setRound(r);
                    m.setMatchNumber(i + 1);
                    m.setStatus("pending");
                    m.setTournamentId(tournamentId);
                    nextRoundMatches.add(m);
                }
                nextRoundMatches = matchRepository.saveAll(nextRoundMatches);
// Link Prev -> Next
// bracketUtils.linkMatchesToNextRound(previousRoundMatches, nextRoundMatches);
                matchRepository.saveAll(previousRoundMatches); // Update links
                previousRoundMatches = nextRoundMatches;
            }
// Step 7: Update Tournament Metadata
            tournament.setTotalRounds(totalRounds);
            tournament.setTotalByes(totalByes);
            tournament.setTeamsWithBye(teamsWithBye.stream().map(Team::getId).collect(Collectors.toList()));
            tournament.setStatus("ongoing");
            tournamentRepository.save(tournament);

// Step 8: Populate Bye teams into Round 2
            int byeIndex = 0;
            for (Match match : round2Matches) {
                if (byeIndex < teamsWithBye.size()) {
                    if (match.getTeam1() == null) {
                        match.setTeam1(teamsWithBye.get(byeIndex).getId());
                        byeIndex++;
                    } else if (match.getTeam2() == null) {
                        match.setTeam2(teamsWithBye.get(byeIndex).getId());
                        byeIndex++;
                    }
                    matchRepository.save(match);
                }
            }
// Step 9: Create Bracket Document
            Bracket bracket = new Bracket();
            bracket.setTournamentId(tournamentId);
            Map<String, List<String>> structure = new HashMap<>();
            for(int i=1; i<=totalRounds; i++) {
                List<Match> roundMatches = matchRepository.findByTournamentIdAndRound(tournamentId, i);
                structure.put("round" + i, roundMatches.stream().map(Match::getId).collect(Collectors.toList()));
            }
            bracket.setStructure(structure);
            bracketRepository.save(bracket);
            return ResponseEntity.ok(Map.of(
                    "success", true, "message", "Bracket generated successfully", "data", Map.of("totalRounds", totalRounds, "teamsWithBye", teamsWithBye.stream().map(Team::getName).collect(Collectors.toList()))
            ));
        } catch (Exception e) {
            e.printStackTrace();
            return ResponseEntity.status(500).body(Map.of("success", false, "message", e.getMessage()));
        }
    }
// ============================================
// HELPER: GET TOURNAMENT (Public)
// ============================================
    public ResponseEntity<?> getTournament(String id) {
        Optional<Tournament> tOpt = tournamentRepository.findById(id);
        if (tOpt.isEmpty()) return ResponseEntity.status(404).body(Map.of("success", false, "message", "Tournament not found"));

// Manual Populate Logic

        Map<String, Object> data = new HashMap<>();
        data.put("id", tOpt.get().getId());
        data.put("name", tOpt.get().getName());
        data.put("status", tOpt.get().getStatus());
        data.put("description", tOpt.get().getDescription());
        data.put("startDate", tOpt.get().getStartDate());
        data.put("teams", teamRepository.findByTournamentId(id));

// Add other fields as needed
        return ResponseEntity.ok(Map.of("success", true, "data", data));

    }

    public ResponseEntity<?> getTournamentsByEvent(String eventId) {
        List<Tournament> list = tournamentRepository.findByEventId(eventId);
        return ResponseEntity.ok(Map.of("success", true, "data", list, "count", list.size()));
    }
    public ResponseEntity<?> updateTournamentStatus(String id, String status) {

        Optional<Tournament> t = tournamentRepository.findById(id);
        if(t.isEmpty()) return ResponseEntity.status(404).body(Map.of("message", "Not found"));
        t.get().setStatus(status);
        tournamentRepository.save(t.get());
        return ResponseEntity.ok(Map.of("success", true, "message", "Status updated"));

    }
    public ResponseEntity<?> deleteTournament(String id) {

        if(!tournamentRepository.existsById(id)) return ResponseEntity.status(404).body(Map.of("message", "Not found"));
        teamRepository.deleteByTournamentId(id);
        matchRepository.deleteByTournamentId(id);
        bracketRepository.deleteByTournamentId(id);
        tournamentRepository.deleteById(id);
        return ResponseEntity.ok(Map.of("success", true, "message", "Deleted successfully"));

    }

}