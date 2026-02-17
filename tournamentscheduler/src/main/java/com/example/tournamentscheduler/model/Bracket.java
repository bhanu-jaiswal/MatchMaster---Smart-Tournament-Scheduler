package com.example.tournamentscheduler.model;


import org.springframework.data.annotation.CreatedDate;
import org.springframework.data.annotation.Id;
import org.springframework.data.annotation.LastModifiedDate;
import org.springframework.data.mongodb.core.index.Indexed;
import org.springframework.data.mongodb.core.mapping.Document;
import lombok.Data;
import lombok.NoArgsConstructor;
import lombok.AllArgsConstructor;

import java.time.LocalDateTime;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

@Data
@NoArgsConstructor
@AllArgsConstructor
@Document(collection = "brackets")
public class Bracket {

    @Id
    private String id;

    // Equivalent to tournamentId, ref: "Tournament", unique: true
    // We store the ObjectId as a String in Spring Boot
    @Indexed(unique = true)
    private String tournamentId;

    // Equivalent to structure: { type: Map, of: [ObjectId] }
    // Maps round names (e.g., "round1") to a list of Match IDs
    private Map<String, List<String>> structure = new HashMap<>();

    // Equivalent to activeRound: { type: Number, default: 1 }
    private int activeRound = 1;

    // Equivalent to champion: { ref: "Team", default: null }
    private String champion;

    @CreatedDate
    private LocalDateTime createdAt;

    @LastModifiedDate
    private LocalDateTime updatedAt;
}