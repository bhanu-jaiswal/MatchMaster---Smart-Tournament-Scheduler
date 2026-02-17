package com.example.tournamentscheduler.repository;

import com.example.tournamentscheduler.model.Team;
import org.springframework.data.mongodb.repository.MongoRepository;
import org.springframework.data.mongodb.repository.Query;
import java.util.List;

public interface TeamRepository extends MongoRepository<Team, String> {
    List<Team> findByTournamentId(String tournamentId);
    void deleteByTournamentId(String tournamentId);

    // New: For filtering by standing
    List<Team> findByTournamentIdAndPreviousStanding(String tournamentId, String previousStanding);

    // New: For Search (Case Insensitive Regex)
    @Query("{ 'tournamentId': ?0, 'name': { $regex: ?1, $options: 'i' } }")
    List<Team> searchByName(String tournamentId, String name);
}