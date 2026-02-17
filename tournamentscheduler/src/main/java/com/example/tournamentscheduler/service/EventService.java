package com.example.tournamentscheduler.service;

import com.example.tournamentscheduler.model.Event;
import org.springframework.http.ResponseEntity;

public interface EventService {
    // We pass the full Event object and the ID of the logged-in Admin
    ResponseEntity<?> createEvent(Event event, String userId);

    // Fetch one event (mimics populate)
    ResponseEntity<?> getEventDetails(String id);

    // Delete event
    ResponseEntity<?> deleteEvent(String id);

    // Get all events
    ResponseEntity<?> getAllEvents();
}