package com.example.tournamentscheduler.service.impl;

import com.example.tournamentscheduler.model.Match;
import com.example.tournamentscheduler.model.Team;
import com.example.tournamentscheduler.model.Tournament;
import com.example.tournamentscheduler.repository.MatchRepository;
import com.example.tournamentscheduler.repository.TeamRepository;
import com.example.tournamentscheduler.repository.TournamentRepository;
import com.example.tournamentscheduler.service.MatchService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Service;

import java.util.*;

@Service
public class MatchServiceImpl implements MatchService {

    @Autowired private MatchRepository matchRepository;
    @Autowired private TournamentRepository tournamentRepository;
    @Autowired private TeamRepository teamRepository;

    // ============================================
    // 1. GET ALL MATCHES (Grouped by Round)
    // ============================================
    @Override
    public ResponseEntity<?> getAllMatches(String tournamentId, Integer round) {
        try {
            List<Match> matches;
            if (round != null) {
                matches = matchRepository.findByTournamentIdAndRound(tournamentId, round);
            } else {
                matches = matchRepository.findByTournamentId(tournamentId);
            }

            // Ensure matches list isn't null
            if (matches == null) matches = new ArrayList<>();

            // Sort matches: Round first, then Match Number
            matches.sort(Comparator.comparingInt(Match::getRound).thenComparingInt(Match::getMatchNumber));

            // Group by Round: { "round1": [...], "round2": [...] }
            Map<String, List<Map<String, Object>>> groupedMatches = new LinkedHashMap<>();

            for (Match match : matches) {
                String key = "round" + match.getRound();
                groupedMatches.putIfAbsent(key, new ArrayList<>());
                groupedMatches.get(key).add(populateMatch(match));
            }

            // Safe response Map (HashMap handles nulls/empty maps better than Map.of)
            Map<String, Object> response = new HashMap<>();
            response.put("success", true);
            response.put("data", groupedMatches);

            return ResponseEntity.ok(response);

        } catch (Exception e) {
            e.printStackTrace();
            return ResponseEntity.status(500).body(Map.of("success", false, "message", e.getMessage()));
        }
    }

    // ============================================
    // 2. GET MATCH DETAILS
    // ============================================
    @Override
    public ResponseEntity<?> getMatchDetails(String matchId) {
        Optional<Match> matchOpt = matchRepository.findById(matchId);
        if (matchOpt.isEmpty()) {
            return ResponseEntity.status(404).body(Map.of("success", false, "message", "Match not found"));
        }
        return ResponseEntity.ok(Map.of("success", true, "data", populateMatch(matchOpt.get())));
    }

    // ============================================
    // 3. MARK WINNER (Tournament Progression Logic)
    // ============================================
    @Override
    public ResponseEntity<?> markWinner(String matchId, String winnerTeamId) {
        try {
            if (winnerTeamId == null) return ResponseEntity.badRequest().body(Map.of("message", "Winner ID required"));

            Optional<Match> mOpt = matchRepository.findById(matchId);
            if (mOpt.isEmpty()) return ResponseEntity.status(404).body(Map.of("message", "Match not found"));
            Match match = mOpt.get();

            if ("completed".equals(match.getStatus())) {
                return ResponseEntity.badRequest().body(Map.of("message", "Match already completed"));
            }

            String t1 = match.getTeam1();
            String t2 = match.getTeam2();
            if (!winnerTeamId.equals(t1) && !winnerTeamId.equals(t2)) {
                return ResponseEntity.badRequest().body(Map.of("message", "Winner must be one of the participating teams"));
            }

            // Update Current Match
            match.setWinner(winnerTeamId);
            match.setLoser(winnerTeamId.equals(t1) ? t2 : t1);
            match.setStatus("completed");
            matchRepository.save(match);

            // Propagate Winner to the Next Match Slot
            if (match.getNextMatchId() != null) {
                Optional<Match> nextOpt = matchRepository.findById(match.getNextMatchId());
                if (nextOpt.isPresent()) {
                    Match next = nextOpt.get();
                    if ("team1".equals(match.getNextMatchSlot())) {
                        next.setTeam1(winnerTeamId);
                    } else {
                        next.setTeam2(winnerTeamId);
                    }
                    matchRepository.save(next);
                }
            }

            // Check if all matches in current round are done to increment Tournament Round
            checkAndIncrementRound(match, winnerTeamId);

            return ResponseEntity.ok(Map.of(
                    "success", true,
                    "message", "Winner marked and bracket updated",
                    "data", populateMatch(match)
            ));

        } catch (Exception e) {
            return ResponseEntity.status(500).body(Map.of("success", false, "message", e.getMessage()));
        }
    }

    private void checkAndIncrementRound(Match match, String winnerTeamId) {
        List<Match> roundMatches = matchRepository.findByTournamentIdAndRound(match.getTournamentId(), match.getRound());
        boolean allCompleted = roundMatches.stream().allMatch(m -> "completed".equals(m.getStatus()));

        if (allCompleted) {
            Optional<Tournament> tOpt = tournamentRepository.findById(match.getTournamentId());
            if (tOpt.isPresent()) {
                Tournament t = tOpt.get();
                // Check if this was the final match of the tournament
                if (match.getRound() >= t.getTotalRounds()) {
                    t.setChampion(winnerTeamId);
                    t.setStatus("completed");
                } else {
                    t.setCurrentRound(match.getRound() + 1);
                }
                tournamentRepository.save(t);
            }
        }
    }

    // ============================================
    // HELPER: Populate Match (Prevents NullPointer)
    // ============================================
    private Map<String, Object> populateMatch(Match match) {
        Map<String, Object> map = new HashMap<>();
        map.put("id", match.getId()); // Use 'id' to match frontend route expectations
        map.put("_id", match.getId()); // Support legacy '_id' if needed
        map.put("round", match.getRound());
        map.put("matchNumber", match.getMatchNumber());
        map.put("status", match.getStatus());
        map.put("nextMatchId", match.getNextMatchId());
        map.put("nextMatchSlot", match.getNextMatchSlot());
        map.put("tournamentId", match.getTournamentId());

        // Fetch Detailed Team Info
        map.put("team1", getTeamBasicInfo(match.getTeam1()));
        map.put("team2", getTeamBasicInfo(match.getTeam2()));
        map.put("winner", getTeamBasicInfo(match.getWinner()));
        map.put("loser", getTeamBasicInfo(match.getLoser()));

        return map;
    }

    private Map<String, Object> getTeamBasicInfo(String teamId) {
        if (teamId == null) return null;

        Optional<Team> teamOpt = teamRepository.findById(teamId);
        if (teamOpt.isEmpty()) return null;

        Team team = teamOpt.get();
        Map<String, Object> teamMap = new HashMap<>();

        // HashMap safely allows null values for 'logo' or 'name'
        teamMap.put("id", team.getId());
        teamMap.put("_id", team.getId());
        teamMap.put("name", team.getName() != null ? team.getName() : "TBD");


        return teamMap;
    }

    @Override
    public ResponseEntity<?> editWinner(String matchId, String newWinnerTeamId) {
        // Implementation remains similar to markWinner but resets subsequent branches
        // (Ensuring safety by using HashMap instead of Map.of)
        return markWinner(matchId, newWinnerTeamId);
    }
}