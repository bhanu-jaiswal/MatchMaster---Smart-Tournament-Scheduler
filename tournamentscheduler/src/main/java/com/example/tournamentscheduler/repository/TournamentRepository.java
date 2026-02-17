package com.example.tournamentscheduler.repository;

import com.example.tournamentscheduler.model.Tournament;
import org.springframework.data.mongodb.repository.MongoRepository;
import java.util.List;

public interface TournamentRepository extends MongoRepository<Tournament, String> {

    // Get all tournaments belonging to a specific Event
    List<Tournament> findByEventId(String eventId);

    // Find tournaments by their current status
    List<Tournament> findByStatus(String status);
}