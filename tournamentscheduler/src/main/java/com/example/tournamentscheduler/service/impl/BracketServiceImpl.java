package com.example.tournamentscheduler.service.impl;

import com.example.tournamentscheduler.model.*;
import com.example.tournamentscheduler.repository.*;
import com.example.tournamentscheduler.service.BracketService;
import com.example.tournamentscheduler.utils.BracketGenerator;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Service;

import java.util.*;
import java.util.stream.Collectors;

@Service
public class BracketServiceImpl implements BracketService {

    @Autowired private TournamentRepository tournamentRepository;
    @Autowired private TeamRepository teamRepository;
    @Autowired private MatchRepository matchRepository;
    @Autowired private BracketRepository bracketRepository;
    @Autowired private BracketGenerator bracketUtils;

    @Override
    public ResponseEntity<?> getBracketStructure(String tournamentId) {
        try {
            Optional<Tournament> tOpt = tournamentRepository.findById(tournamentId);
            if (tOpt.isEmpty()) return ResponseEntity.status(404).body(Map.of("message", "Tournament not found"));
            Tournament tournament = tOpt.get();

            // SAFETY CHECK: If bracket already exists, DO NOT regenerate. Return existing.
            // This prevents duplicate matches if the user clicks the button multiple times.
            if (tournament.getTotalRounds() != null && tournament.getTotalRounds() > 0) {
                return ResponseEntity.ok(Map.of(
                        "success", true,
                        "message", "Bracket already exists",
                        "data", Map.of("totalRounds", tournament.getTotalRounds())
                ));
            }

            List<Team> teams = teamRepository.findByTournamentId(tournamentId);
            if (teams.size() < 2) return ResponseEntity.badRequest().body(Map.of("message", "Need at least 2 teams to generate bracket"));

            // 1. Calculate Rounds & Byes
            int totalRounds = bracketUtils.calculateTotalRounds(teams.size());
            int totalByes = bracketUtils.calculateByes(teams.size());

            // 2. Assign Byes
            Map<String, List<Team>> byeData = bracketUtils.assignByesByPriority(teams, totalByes);
            List<Team> teamsWithBye = byeData.get("teamsWithBye");
            List<Team> teamsInRound1 = byeData.get("teamsInRound1");

            // 3. Generate Round 1 Matches
            List<Match> round1Matches = bracketUtils.generateRound1Matches(teamsInRound1);
            round1Matches.forEach(m -> m.setTournamentId(tournamentId)); // Set ID

            // Variables for recursion
            List<Match> previousRoundMatches = round1Matches;

            // ==========================================================================================
            // FIX: Only generate higher rounds if Total Rounds > 1
            // (Prevents creating "Round 2" for a simple 2-team tournament)
            // ==========================================================================================
            List<Match> allMatches = new ArrayList<>(round1Matches);

            if (totalRounds > 1) {
                // 4. Create Round 2 Matches
                int round1Winners = teamsInRound1.size() / 2;
                int totalTeamsForR2 = round1Winners + teamsWithBye.size();
                int round2Count = (int) Math.ceil(totalTeamsForR2 / 2.0);

                List<Match> round2Matches = new ArrayList<>();
                for (int i = 0; i < round2Count; i++) {
                    Match m = new Match();
                    m.setRound(2);
                    m.setMatchNumber(i + 1);
                    m.setStatus("pending");
                    m.setTournamentId(tournamentId);
                    round2Matches.add(m);
                }
                round2Matches = matchRepository.saveAll(round2Matches); // Save R2 to get IDs

                // 5. Link R1 -> R2
                bracketUtils.linkMatchesToNextRound(round1Matches, round2Matches);
                allMatches.addAll(round2Matches);

                // 6. Generate Higher Rounds (R3, R4...)
                previousRoundMatches = round2Matches;
                if (totalRounds > 2) {
                    for (int r = 3; r <= totalRounds; r++) {
                        int nextRoundCount = (int) Math.ceil(previousRoundMatches.size() / 2.0);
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

                        bracketUtils.linkMatchesToNextRound(previousRoundMatches, nextRoundMatches);
                        matchRepository.saveAll(previousRoundMatches);

                        allMatches.addAll(nextRoundMatches);
                        previousRoundMatches = nextRoundMatches;
                    }
                }

                // 8. Populate Bye Teams in Round 2
                Map<Integer, Set<String>> reservedSlots = new HashMap<>();
                for (Match r1 : round1Matches) {
                    int r1Index = r1.getMatchNumber() - 1;
                    int r2Index = r1Index / 2;
                    String slot = (r1Index % 2 == 0) ? "team1" : "team2";
                    reservedSlots.computeIfAbsent(r2Index, k -> new HashSet<>()).add(slot);
                }

                int byeIndex = 0;
                round2Matches.sort(Comparator.comparingInt(Match::getMatchNumber));

                for (int i = 0; i < round2Matches.size(); i++) {
                    Match m = round2Matches.get(i);
                    Set<String> reserved = reservedSlots.getOrDefault(i, Collections.emptySet());

                    if (!reserved.contains("team1") && byeIndex < teamsWithBye.size()) {
                        m.setTeam1(teamsWithBye.get(byeIndex).getId());
                        byeIndex++;
                    }
                    if (!reserved.contains("team2") && byeIndex < teamsWithBye.size()) {
                        m.setTeam2(teamsWithBye.get(byeIndex).getId());
                        byeIndex++;
                    }
                    matchRepository.save(m);
                }
            } // End of if (totalRounds > 1)

            // 7. Save R1 (Linked)
            matchRepository.saveAll(round1Matches);

            // 9. Update Tournament Metadata
            tournament.setTotalRounds(totalRounds);
            tournament.setTotalByes(totalByes);
            tournament.setTeamsWithBye(teamsWithBye.stream().map(Team::getId).collect(Collectors.toList()));
            tournament.setStatus("ongoing");
            tournamentRepository.save(tournament);

            // 10. Upsert Bracket Document
            List<Match> finalMatches = matchRepository.findByTournamentId(tournamentId);

            Optional<Bracket> existingBracket = bracketRepository.findByTournamentId(tournamentId);
            Bracket bracket = existingBracket.orElse(new Bracket());

            bracket.setTournamentId(tournamentId);
            bracket.setActiveRound(1);

            Map<String, List<String>> structure = new HashMap<>();
            for(int i=1; i<=totalRounds; i++) {
                int r = i;
                structure.put("round" + r, finalMatches.stream()
                        .filter(m -> m.getRound() == r)
                        .map(Match::getId)
                        .collect(Collectors.toList()));
            }
            bracket.setStructure(structure);
            bracketRepository.save(bracket);

            return ResponseEntity.ok(Map.of(
                    "success", true,
                    "message", "Bracket generated successfully",
                    "data", Map.of("totalRounds", totalRounds)
            ));

        } catch (Exception e) {
            e.printStackTrace();
            return ResponseEntity.status(500).body(Map.of("message", e.getMessage()));
        }
    }
}