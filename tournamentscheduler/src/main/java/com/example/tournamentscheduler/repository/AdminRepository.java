package com.example.tournamentscheduler.repository;

import com.example.tournamentscheduler.model.Admin;
import org.springframework.data.mongodb.repository.MongoRepository;
import java.util.Optional;

public interface AdminRepository extends MongoRepository<Admin, String> {

    // Find an Admin by their email (Used during Login)
    Optional<Admin> findByEmail(String email);

    // Check if an email already exists (Used during Registration)
    boolean existsByEmail(String email);
}