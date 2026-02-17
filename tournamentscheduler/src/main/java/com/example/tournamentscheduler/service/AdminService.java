package com.example.tournamentscheduler.service;

import com.example.tournamentscheduler.model.Admin;
import org.springframework.http.ResponseEntity;

public interface AdminService {
    ResponseEntity<?> register(Admin admin);
    ResponseEntity<?> login(String email, String password);
    ResponseEntity<?> logout();
    ResponseEntity<?> getProfile(String adminId);
}