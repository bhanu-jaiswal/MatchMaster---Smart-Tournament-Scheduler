package com.example.tournamentscheduler.service.impl;

import com.example.tournamentscheduler.model.Admin;
import com.example.tournamentscheduler.model.Event;
import com.example.tournamentscheduler.repository.AdminRepository;
import com.example.tournamentscheduler.repository.EventRepository;
import com.example.tournamentscheduler.service.EventService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Service;

import java.util.*;

@Service
public class EventServiceImpl implements EventService {

    @Autowired
    private EventRepository eventRepository;

    @Autowired
    private AdminRepository adminRepository;

    // ============================================
    // CREATE EVENT
    // ============================================
    @Override
    public ResponseEntity<?> createEvent(Event event, String userId) {
        try {
            // Set the logged-in user's ID (Assuming req.user contains admin ID)
            event.setUserId(userId);

            // Validation (Optional: Check if endDate > startDate)
            if (event.getEndDate() != null && event.getStartDate() != null &&
                    event.getEndDate().before(event.getStartDate())) {
                return ResponseEntity.badRequest().body(Map.of("success", false, "message", "End date must be after start date"));
            }

            Event savedEvent = eventRepository.save(event);

            return ResponseEntity.status(201).body(Map.of(
                    "success", true,
                    "message", "Event created successfully",
                    "data", savedEvent
            ));

        } catch (Exception e) {
            System.err.println("Error creating event: " + e.getMessage());
            return ResponseEntity.badRequest().body(Map.of("success", false, "message", "Failed to create event"));
        }
    }

    // ============================================
    // GET EVENT DETAILS BY ID (With Manual Populate)
    // ============================================
    @Override
    public ResponseEntity<?> getEventDetails(String id) {
        try {
            Optional<Event> eventOpt = eventRepository.findById(id);

            if (eventOpt.isEmpty()) {
                return ResponseEntity.status(404).body(Map.of("success", false, "message", "Event not found"));
            }

            Event event = eventOpt.get();

            // MANUAL POPULATE LOGIC:
            // Since we aren't using DTOs, we build a response Map to replace
            // the 'userId' string with the actual Admin object.
            Map<String, Object> eventMap = new HashMap<>();
            eventMap.put("id", event.getId());
            eventMap.put("name", event.getName());
            eventMap.put("description", event.getDescription());
            eventMap.put("year", event.getYear());
            eventMap.put("status", event.getStatus());
            eventMap.put("startDate", event.getStartDate());
            eventMap.put("endDate", event.getEndDate());
            eventMap.put("location", event.getLocation());
            eventMap.put("image", event.getImage());

            // Fetch Admin details (populate)
            Optional<Admin> adminOpt = adminRepository.findById(event.getUserId());
            if (adminOpt.isPresent()) {
                Admin admin = adminOpt.get();
                admin.setPassword(null); // Security: Hide password
                eventMap.put("userId", admin); // Put the Object, not just the String
            } else {
                eventMap.put("userId", null);
            }

            return ResponseEntity.ok(Map.of("success", true, "data", eventMap));

        } catch (Exception e) {
            System.err.println("Error fetching event details: " + e.getMessage());
            return ResponseEntity.status(500).body(Map.of("success", false, "message", "Internal server error"));
        }
    }

    // ============================================
    // DELETE EVENT
    // ============================================
    @Override
    public ResponseEntity<?> deleteEvent(String id) {
        try {
            if (!eventRepository.existsById(id)) {
                return ResponseEntity.status(404).body(Map.of("success", false, "message", "Event not found"));
            }

            eventRepository.deleteById(id);

            return ResponseEntity.ok(Map.of("success", true, "message", "Event deleted successfully"));

        } catch (Exception e) {
            System.err.println("Error deleting event: " + e.getMessage());
            return ResponseEntity.status(500).body(Map.of("success", false, "message", "Failed to delete event"));
        }
    }

    // ============================================
    // GET ALL EVENTS
    // ============================================
    @Override
    public ResponseEntity<?> getAllEvents() {
        try {
            List<Event> events = eventRepository.findAll();

            if (events.isEmpty()) {
                return ResponseEntity.status(404).body(Map.of("success", false, "message", "No events started yet"));
            }

            return ResponseEntity.ok(Map.of("success", true, "data", events));

        } catch (Exception e) {
            System.err.println("Error fetching events: " + e.getMessage());
            return ResponseEntity.status(500).body(Map.of("success", false, "message", "Server error while fetching events"));
        }
    }
}