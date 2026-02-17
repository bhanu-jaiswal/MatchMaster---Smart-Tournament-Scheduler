package com.example.tournamentscheduler.utils;

import com.example.tournamentscheduler.model.Match;
import com.example.tournamentscheduler.model.Team;
import org.springframework.stereotype.Component;

import java.util.*;

@Component
public class BracketGenerator {

    // ============================================
    // 1. CALCULATE TOTAL ROUNDS
    // JS: Math.ceil(Math.log2(teamCount));
    // ============================================
    public int calculateTotalRounds(int teamCount) {
        if (teamCount == 0) return 0;
        return (int) Math.ceil(Math.log(teamCount) / Math.log(2));
    }

    // ============================================
    // 2. CALCULATE BYES
    // JS: nextPowerOf2 - teamCount
    // ============================================
    public int calculateByes(int teamCount) {
        int rounds = calculateTotalRounds(teamCount);
        int nextPowerOf2 = (int) Math.pow(2, rounds);
        return nextPowerOf2 - teamCount;
    }

    // ============================================
    // 3. ASSIGN BYES BY PRIORITY
    // JS: Checks previousStanding ('winner', 'runnerUp'...) then random
    // ============================================
    public Map<String, List<Team>> assignByesByPriority(List<Team> teams, int byeCount) {
        List<String> priorityOrder = List.of("winner", "runnerUp", "semiFinalist1", "semiFinalist2");
        List<Team> teamsWithBye = new ArrayList<>();
        List<Team> remainingTeams = new ArrayList<>(teams); // Copy to allow modification

        // 1. Assign based on Priority Strings
        for (String priority : priorityOrder) {
            if (teamsWithBye.size() >= byeCount) break;

            // Find index of team with specific priority
            int teamIndex = -1;
            for (int i = 0; i < remainingTeams.size(); i++) {
                if (priority.equals(remainingTeams.get(i).getPreviousStanding())) {
                    teamIndex = i;
                    break;
                }
            }

            // Move team to bye list
            if (teamIndex != -1) {
                teamsWithBye.add(remainingTeams.get(teamIndex));
                remainingTeams.remove(teamIndex);
            }
        }

        // 2. Fill remaining slots randomly
        // JS uses Math.random inside a while loop.
        // In Java, shuffling remainingTeams is cleaner and achieves the same random result.
        if (teamsWithBye.size() < byeCount) {
            Collections.shuffle(remainingTeams);
            while (teamsWithBye.size() < byeCount && !remainingTeams.isEmpty()) {
                teamsWithBye.add(remainingTeams.remove(0)); // Remove from head
            }
        }

        // Return Map (Java equivalent of JS Object)
        Map<String, List<Team>> result = new HashMap<>();
        result.put("teamsWithBye", teamsWithBye);
        result.put("teamsInRound1", remainingTeams);
        return result;
    }

    // ============================================
    // 4. GENERATE ROUND 1 MATCHES
    // JS: Creates match objects linking team IDs
    // ============================================
    public List<Match> generateRound1Matches(List<Team> teamsInRound1) {
        List<Match> matches = new ArrayList<>();
        int matchCount = teamsInRound1.size() / 2;

        for (int i = 0; i < matchCount; i++) {
            Match match = new Match();
            match.setRound(1);
            match.setMatchNumber(i + 1);

            // Set Team IDs
            match.setTeam1(teamsInRound1.get(i * 2).getId());
            match.setTeam2(teamsInRound1.get(i * 2 + 1).getId());

            // Defaults
            match.setStatus("pending");
            match.setWinner(null);
            match.setLoser(null);

            matches.add(match);
        }
        return matches;
    }

    // ============================================
    // 5. LINK MATCHES TO NEXT ROUND
    // JS: match.nextMatchId = nextRoundMatches[nextMatchIndex]._id
    // ============================================
    public List<Match> linkMatchesToNextRound(List<Match> currentRoundMatches, List<Match> nextRoundMatches) {
        for (int i = 0; i < currentRoundMatches.size(); i++) {
            Match match = currentRoundMatches.get(i);

            // Math.floor(i / 2)
            int nextMatchIndex = i / 2;

            // i % 2 === 0 ? 'team1' : 'team2'
            String nextMatchSlot = (i % 2 == 0) ? "team1" : "team2";

            // Safety check to ensure next round exists (e.g. Finals don't have a next round)
            if (nextMatchIndex < nextRoundMatches.size()) {
                Match nextMatch = nextRoundMatches.get(nextMatchIndex);

                // CRITICAL: Next Match MUST have an ID (saved in DB) before this runs
                match.setNextMatchId(nextMatch.getId());
                match.setNextMatchSlot(nextMatchSlot);
            }
        }
        return currentRoundMatches;
    }
}