package com.example.tournamentscheduler.service;

import org.springframework.http.ResponseEntity;

public interface BracketService {
    // Matches 'getBracketStructure' which actually generates/fetches the bracket
    ResponseEntity<?> getBracketStructure(String tournamentId);
}