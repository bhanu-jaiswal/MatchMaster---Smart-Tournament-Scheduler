package com.example.tournamentscheduler.model;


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

import java.time.LocalDateTime;

@Data
@NoArgsConstructor
@AllArgsConstructor
@Document(collection = "teams")
public class Team {

    @Id
    private String id;

    // Matches 'required: [true, "Team name is required"]'
    @NotBlank(message = "Team name is required")
    private String name;


    // Matches 'ref: "Tournament", required: true'
    @NotNull(message = "Tournament ID is required")
    private String tournamentId;

    // Matches 'enum: [...]', 'default: "none"'
    @Pattern(
            regexp = "winner|runnerUp|semiFinalist1|semiFinalist2|none",
            message = "Previous standing must be one of: winner, runnerUp, semiFinalist1, semiFinalist2, none"
    )
    private String previousStanding = "none";

    @CreatedDate
    private LocalDateTime createdAt;

    @LastModifiedDate
    private LocalDateTime updatedAt;
}