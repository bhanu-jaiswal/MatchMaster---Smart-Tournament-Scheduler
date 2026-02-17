package com.example.tournamentscheduler.model;



import org.springframework.data.annotation.CreatedDate;
import org.springframework.data.annotation.Id;
import org.springframework.data.annotation.LastModifiedDate;
import org.springframework.data.mongodb.core.index.Indexed;
import org.springframework.data.mongodb.core.mapping.Document;
import jakarta.validation.constraints.NotBlank;
import lombok.Data;
import lombok.NoArgsConstructor;
import lombok.AllArgsConstructor;
import java.time.LocalDateTime;

@Data
@NoArgsConstructor
@AllArgsConstructor
@Document(collection = "admins") // Mongoose default for "Admin" is "admins"
public class Admin {

    @Id
    private String id; // Mongoose automatically creates _id

    @NotBlank(message = "Name is required") // Equivalent to required: true
    private String name; // 'trim: true' is usually handled in the Service layer in Java

    @NotBlank(message = "Email is required")
    @Indexed(unique = true) // Equivalent to unique: true
    private String email;

    @NotBlank(message = "Password is required")
    private String password;

    // Equivalent to timestamps: true
    @CreatedDate
    private LocalDateTime createdAt;

    @LastModifiedDate
    private LocalDateTime updatedAt;
}