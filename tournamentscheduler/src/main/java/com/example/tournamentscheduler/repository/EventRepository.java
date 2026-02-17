package com.example.tournamentscheduler.repository;

import com.example.tournamentscheduler.model.Event;
import org.springframework.data.mongodb.repository.MongoRepository;
import java.util.List;

public interface EventRepository extends MongoRepository<Event, String> {

    // Find events by status (e.g., "upcoming")
    List<Event> findByStatus(String status);

    // Find all events created by a specific Admin
    List<Event> findByUserId(String userId);
}