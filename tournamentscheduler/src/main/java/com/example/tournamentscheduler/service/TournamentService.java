package com.example.tournamentscheduler.service;

import com.example.tournamentscheduler.model.Team;
import com.example.tournamentscheduler.model.Tournament;
import org.springframework.http.ResponseEntity;

import java.util.List;

public interface TournamentService {

    // Create a new tournament
    ResponseEntity<?> createTournament(Tournament tournament);

    // Add a list of teams to an existing tournament
    ResponseEntity<?> addTeams(String tournamentId, List<Team> teamsData);

    // Generate the bracket (Rounds, Byes, Matches)
    ResponseEntity<?> generateBracket(String tournamentId);

    // Get single tournament details (with populated teams)
    ResponseEntity<?> getTournament(String id);

    // Get all tournaments for a specific Event
    ResponseEntity<?> getTournamentsByEvent(String eventId);

    // Update status (upcoming -> ongoing -> completed)
    ResponseEntity<?> updateTournamentStatus(String id, String status);

    // Delete tournament and all cascading data (Teams, Matches, Bracket)
    ResponseEntity<?> deleteTournament(String id);
}