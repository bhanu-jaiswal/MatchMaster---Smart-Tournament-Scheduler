package com.example.tournamentscheduler.repository;

import com.example.tournamentscheduler.model.Bracket;
import org.springframework.data.mongodb.repository.MongoRepository;
import java.util.Optional;

public interface BracketRepository extends MongoRepository<Bracket, String> {

    // Find the bracket for a specific tournament
    Optional<Bracket> findByTournamentId(String tournamentId);

    // Delete the bracket associated with a specific tournament
    void deleteByTournamentId(String tournamentId);
}