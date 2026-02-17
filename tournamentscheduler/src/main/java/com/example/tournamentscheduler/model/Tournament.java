package com.example.tournamentscheduler.model;

import com.fasterxml.jackson.annotation.JsonFormat;
import org.springframework.data.annotation.CreatedDate;
import org.springframework.data.annotation.Id;
import org.springframework.data.annotation.LastModifiedDate;
import org.springframework.data.mongodb.core.mapping.Document;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Pattern;
import lombok.Data;
import lombok.NoArgsConstructor;
import lombok.AllArgsConstructor;

import java.time.LocalDate;       // <--- Changed from LocalDateTime
import java.time.LocalDateTime;   // Keep for createdAt/updatedAt
import java.util.ArrayList;
import java.util.List;

@Data
@NoArgsConstructor
@AllArgsConstructor
@Document(collection = "tournaments")
public class Tournament {

    @Id
    private String id;

    @NotBlank(message = "Tournament name is required")
    private String name;

    private String description;

    private String champion;

    @NotNull(message = "Event ID is required")
    private String eventId;

    private List<String> teams = new ArrayList<>();

    @Pattern(regexp = "upcoming|ongoing|completed", message = "Status must be upcoming, ongoing, or completed")
    private String status = "upcoming";

    private Integer currentRound = 1;

    // Remove @NotNull because these are calculated later, not required on creation
    private Integer totalRounds = 0;

    // Remove @NotNull, default to 0
    private Integer totalTeams = 0;

    private Integer totalByes = 0;

    private List<String> teamsWithBye = new ArrayList<>();

    // ==========================================
    // FIX: Use LocalDate (Matches "yyyy-MM-dd")
    // ==========================================
    @JsonFormat(shape = JsonFormat.Shape.STRING, pattern = "yyyy-MM-dd")
    private LocalDate startDate;

    @JsonFormat(shape = JsonFormat.Shape.STRING, pattern = "yyyy-MM-dd")
    private LocalDate endDate;

    // These should stay as LocalDateTime to capture exact timestamps
    @CreatedDate
    private LocalDateTime createdAt;

    @LastModifiedDate
    private LocalDateTime updatedAt;
}