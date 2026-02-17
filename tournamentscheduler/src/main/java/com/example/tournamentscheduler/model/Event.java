package com.example.tournamentscheduler.model;


import org.springframework.data.annotation.CreatedDate;
import org.springframework.data.annotation.Id;
import org.springframework.data.annotation.LastModifiedDate;
import org.springframework.data.mongodb.core.index.Indexed;
import org.springframework.data.mongodb.core.mapping.Document;
import jakarta.validation.constraints.*;
import lombok.Data;
import lombok.NoArgsConstructor;
import lombok.AllArgsConstructor;

import java.util.Date;

@Data
@NoArgsConstructor
@AllArgsConstructor
@Document(collection = "events")
public class Event {

    @Id
    private String id;

    // Matches required: true, unique: true
    @NotBlank(message = "Event name is required")
    @Indexed(unique = true)
    private String name;

    private String description;

    // Matches min: 2000, max: 2100
    @NotNull(message = "Year is required")
    @Min(value = 2000, message = "Year must be at least 2000")
    @Max(value = 2100, message = "Year must be at most 2100")
    private Integer year;

    // Matches enum: ['upcoming', 'ongoing', 'completed']
    // We use a Regex Pattern to enforce the enum values on the String
    @Pattern(regexp = "upcoming|ongoing|completed", message = "Status must be upcoming, ongoing, or completed")
    private String status = "upcoming";

    @NotNull(message = "Start date is required")
    private Date startDate;

    @NotNull(message = "End date is required")
    private Date endDate;
    // Note: The validation (endDate > startDate) is best handled
    // in the EventService.java before saving.

    private String location;

    // Matches ref: "Admin"
    @NotBlank(message = "User ID (Admin) is required")
    private String userId;

    private String image; // Default is null automatically in Java

    @CreatedDate
    private Date createdAt; // Using java.util.Date matches Mongoose timestamps well

    @LastModifiedDate
    private Date updatedAt;
}