package com.example.tournamentscheduler.model;

import org.springframework.data.annotation.CreatedDate;
import org.springframework.data.annotation.Id;
import org.springframework.data.annotation.LastModifiedDate;
import org.springframework.data.mongodb.core.mapping.Document;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Pattern;
import lombok.Data;
import lombok.NoArgsConstructor;
import lombok.AllArgsConstructor;

import java.time.LocalDateTime;

@Data
@NoArgsConstructor
@AllArgsConstructor
@Document(collection = "matches")
public class Match {

    @Id
    private String id;

    // Matches 'ref: "Tournament", required: true'
    // This was missing in the simple version but is CRITICAL for fetching matches
    // I removed @NotNull temporarily because we create empty matches first in logic,
    // but the logic MUST set this before saving R1 matches.
    private String tournamentId;

    // Matches 'round: { type: Number, required: true }'
    @NotNull(message = "Round number is required")
    private Integer round;

    // Matches 'matchNumber: { type: Number, required: true }'
    @NotNull(message = "Match number is required")
    private Integer matchNumber;

    // ==========================================
    // TEAM REFERENCES
    // Matches 'ref: "Team", default: null'
    // ==========================================
    private String team1; // ID string
    private String team2; // ID string
    private String winner; // ID string
    private String loser;  // ID string

    // Matches 'enum: ["pending", "completed"]'
    @Pattern(regexp = "pending|completed", message = "Status must be pending or completed")
    private String status = "pending";

    // Matches 'matchTime: { type: Date, default: null }'
    private LocalDateTime matchTime;

    private String venue;

    // ==========================================
    // LINKED MATCH REFERENCES
    // ==========================================

    // Matches 'ref: "Match" (nextMatchId)'
    private String nextMatchId;

    // Matches 'enum: ["team1", "team2"]'
    @Pattern(regexp = "team1|team2", message = "Next match slot must be team1 or team2")
    private String nextMatchSlot;

    @CreatedDate
    private LocalDateTime createdAt;

    @LastModifiedDate
    private LocalDateTime updatedAt;
}