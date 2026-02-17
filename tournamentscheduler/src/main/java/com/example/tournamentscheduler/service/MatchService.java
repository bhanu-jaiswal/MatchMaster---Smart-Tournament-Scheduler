package com.example.tournamentscheduler.service;

import org.springframework.http.ResponseEntity;

public interface MatchService {
    ResponseEntity<?> getAllMatches(String tournamentId, Integer round);
    ResponseEntity<?> getMatchDetails(String matchId);
    ResponseEntity<?> markWinner(String matchId, String winnerTeamId);
    ResponseEntity<?> editWinner(String matchId, String newWinnerTeamId);
}