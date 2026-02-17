package com.example.tournamentscheduler.controller;

import com.example.tournamentscheduler.service.BracketService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/brackets")
public class BracketController {

    @Autowired
    private BracketService bracketService;

    // ============================================
    // VIEW / GENERATE BRACKET STRUCTURE
    // Route: GET /:tournamentId
    // Description: Public route - users can view bracket (triggers generation if missing)
    // ============================================
    @GetMapping("/{tournamentId}")
    public ResponseEntity<?> getBracketStructure(@PathVariable String tournamentId) {
        return bracketService.getBracketStructure(tournamentId);
    }
}