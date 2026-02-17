package com.example.tournamentscheduler.service;

import com.example.tournamentscheduler.model.Team;
import org.springframework.http.ResponseEntity;
import java.util.List;
import java.util.Map;

public interface TeamService {
    ResponseEntity<?> getTeamsInTournament(String tournamentId);
    ResponseEntity<?> getTeamDetails(String teamId);
    ResponseEntity<?> getTeamsWithBye(String tournamentId);
    ResponseEntity<?> getTeamsByStanding(String tournamentId, String standing);
    ResponseEntity<?> updateTeam(String teamId, Team teamData);
    ResponseEntity<?> deleteTeam(String teamId);
    ResponseEntity<?> getTeamStats(String teamId);
    ResponseEntity<?> searchTeams(String tournamentId, String query);
    ResponseEntity<?> bulkUpdateStanding(String tournamentId, List<Map<String, String>> updates);
}