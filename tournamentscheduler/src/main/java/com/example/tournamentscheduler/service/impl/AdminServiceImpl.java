package com.example.tournamentscheduler.service.impl;

import com.example.tournamentscheduler.model.Admin;
import com.example.tournamentscheduler.repository.AdminRepository;
import com.example.tournamentscheduler.service.AdminService;
import io.jsonwebtoken.Jwts;
import io.jsonwebtoken.SignatureAlgorithm;
import io.jsonwebtoken.io.Decoders;
import io.jsonwebtoken.security.Keys;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.HttpHeaders;
import org.springframework.http.ResponseCookie;
import org.springframework.http.ResponseEntity;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.stereotype.Service;

import java.security.Key;
import java.util.Date;
import java.util.Map;
import java.util.Optional;

@Service
public class AdminServiceImpl implements AdminService {

    @Autowired
    private AdminRepository adminRepository;

    // Use Spring Security's BCrypt (Equivalent to import bcrypt)
    private final BCryptPasswordEncoder passwordEncoder = new BCryptPasswordEncoder();

    // Inject the secret from application.properties
    @Value("${app.jwt-secret}")
    private String jwtSecret;

    // ==========================================
    // 1. REGISTER
    // ==========================================
    @Override
    public ResponseEntity<?> register(Admin admin) {
        try {
            // Validate inputs
            if (admin.getName() == null || admin.getEmail() == null || admin.getPassword() == null) {
                return ResponseEntity.badRequest().body(Map.of("message", "All fields are required"));
            }

            // Check if user exists (Equivalent to Admin.findOne)
            if (adminRepository.existsByEmail(admin.getEmail())) {
                return ResponseEntity.badRequest().body(Map.of("message", "User already exists"));
            }

            // Hash password (Equivalent to bcrypt.hash(password, 10))
            String encodedPassword = passwordEncoder.encode(admin.getPassword());
            admin.setPassword(encodedPassword);

            // Save user (Equivalent to Admin.create)
            adminRepository.save(admin);

            return ResponseEntity.status(201).body(Map.of("message", "User registered successfully"));

        } catch (Exception e) {
            e.printStackTrace();
            return ResponseEntity.status(500).body(Map.of("message", "Server error"));
        }
    }

    // ==========================================
    // 2. LOGIN
    // ==========================================
    @Override
    public ResponseEntity<?> login(String email, String password) {
        try {
            // 1. Validate input
            if (email == null || password == null) {
                return ResponseEntity.badRequest().body(Map.of("message", "All fields are required"));
            }

            // 2. Check if user exists
            Optional<Admin> userOpt = adminRepository.findByEmail(email);
            if (userOpt.isEmpty()) {
                return ResponseEntity.badRequest().body(Map.of("message", "User does not exist"));
            }
            Admin user = userOpt.get();

            // 3. Compare password (Equivalent to bcrypt.compare)
            if (!passwordEncoder.matches(password, user.getPassword())) {
                return ResponseEntity.badRequest().body(Map.of("message", "Invalid credentials"));
            }

            // 4. Generate JWT (Equivalent to jwt.sign)
            String token = generateToken(user.getId());

            // 5. Set Cookie (Equivalent to res.cookie)
            ResponseCookie cookie = ResponseCookie.from("token", token)
                    .httpOnly(true)
                    .secure(false) // Set to true in production
                    .path("/")
                    .maxAge(3 * 24 * 60 * 60) // 3 days in seconds
                    .sameSite("Strict")
                    .build();

            // Hide password before sending back in response
            user.setPassword(null);

            return ResponseEntity.ok()
                    .header(HttpHeaders.SET_COOKIE, cookie.toString())
                    .body(Map.of("message", "User logged in successfully", "user", user));

        } catch (Exception e) {
            System.err.println("Login error: " + e.getMessage());
            return ResponseEntity.status(500).body(Map.of("message", "Server error"));
        }
    }

    // ==========================================
    // 3. LOGOUT
    // ==========================================
    @Override
    public ResponseEntity<?> logout() {
        // Clear cookie (maxAge: 0)
        ResponseCookie cookie = ResponseCookie.from("token", "")
                .httpOnly(true)
                .path("/")
                .maxAge(0)
                .build();

        return ResponseEntity.ok()
                .header(HttpHeaders.SET_COOKIE, cookie.toString())
                .body(Map.of("message", "User logged out successfully"));
    }

    // ==========================================
    // 4. GET PROFILE
    // ==========================================
    @Override
    public ResponseEntity<?> getProfile(String adminId) {
        try {
            // Find by ID (adminId comes from the Controller/Token)
            Optional<Admin> adminOpt = adminRepository.findById(adminId);

            if (adminOpt.isEmpty()) {
                return ResponseEntity.status(404).body(Map.of("message", "Admin not found"));
            }

            Admin admin = adminOpt.get();
            // Exclude password (Equivalent to .select("-password"))
            admin.setPassword(null);

            return ResponseEntity.ok(Map.of("success", true, "data", admin));

        } catch (Exception e) {

            System.err.println("Error fetching admin profile: " + e.getMessage());
            return ResponseEntity.status(500).body(Map.of("success", false, "message", "Server error while fetching profile"));
        }
    }

    // ==========================================
    // HELPER: JWT GENERATION
    // ==========================================
    private String generateToken(String userId) {
        return Jwts.builder()
                .setSubject(userId) // Payload: { sub: userId } (matches your { id: user._id })
                .setIssuedAt(new Date())
                .setExpiration(new Date(System.currentTimeMillis() + 1000 * 60 * 60 * 24 * 3)) // 3 days
                .signWith(getSignKey(), SignatureAlgorithm.HS256)
                .compact();
    }

    private Key getSignKey() {
        byte[] keyBytes = Decoders.BASE64.decode(jwtSecret); // Decodes your secret
        return Keys.hmacShaKeyFor(keyBytes);
    }
}