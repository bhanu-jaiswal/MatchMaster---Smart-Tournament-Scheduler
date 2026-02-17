package com.example.tournamentscheduler.repository;

import com.example.tournamentscheduler.model.Match;
import org.springframework.data.mongodb.repository.MongoRepository;
import org.springframework.stereotype.Repository;
import java.util.List;

@Repository
public interface MatchRepository extends MongoRepository<Match, String> {

    // Used by BracketService to fetch the whole bracket
    List<Match> findByTournamentId(String tournamentId);

    // Used by MatchService to fetch specific rounds
    // FIX: Changed 'int' to 'Integer' to match Match.java model
    List<Match> findByTournamentIdAndRound(String tournamentId, Integer round);

    // Used when deleting a tournament to clean up orphans
    void deleteByTournamentId(String tournamentId);

    // Useful for "Team Stats" page later: Find all matches a team played in
    List<Match> findByTeam1OrTeam2(String team1, String team2);
}