package com.example.tournamentscheduler.controller;

import com.example.tournamentscheduler.model.Event;
import com.example.tournamentscheduler.service.EventService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.security.Principal;

@RestController
@RequestMapping("/api/events") // Matches app.use("/api/events", eventrouter)
public class EventController {

    @Autowired
    private EventService eventService;

    // Matches: eventrouter.get('/getall', getallEvents);
    // Note: This route does NOT have isAuthenticated in your Express code,
    // so we don't strictly need 'Principal' here.
    @GetMapping("/getall")
    public ResponseEntity<?> getAllEvents() {

        return eventService.getAllEvents();
    }

    // Matches: eventrouter.post('/', isAuthenticated, createEvent);
    @PostMapping
    public ResponseEntity<?> createEvent(@RequestBody Event event, Principal principal) {
        // We get the User ID from the token (isAuthenticated)
        String userId = principal.getName();
        return eventService.createEvent(event, userId);
    }

    // Matches: eventrouter.get('/:id', isAuthenticated, getEventDetails);
    @GetMapping("/{id}")
    public ResponseEntity<?> getEventDetails(@PathVariable String id) {

        return eventService.getEventDetails(id);
    }

    // Matches: eventrouter.delete('/:id', isAuthenticated, deleteEvent);
    @DeleteMapping("/{id}")
    public ResponseEntity<?> deleteEvent(@PathVariable String id) {

        return eventService.deleteEvent(id);
    }
}