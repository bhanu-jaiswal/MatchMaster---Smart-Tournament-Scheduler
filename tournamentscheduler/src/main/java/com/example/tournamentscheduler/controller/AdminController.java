package com.example.tournamentscheduler.controller;

import com.example.tournamentscheduler.model.Admin;
import com.example.tournamentscheduler.service.AdminService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.security.Principal;
import java.util.Map;

@RestController
@RequestMapping("/api/users")
public class AdminController {

    @Autowired
    private AdminService adminService;

    // Matches: adminAuthRouter.route("/register").post(register);
    @PostMapping("/register")
    public ResponseEntity<?> register(@RequestBody Admin admin) {

        return adminService.register(admin);
    }

    // Matches: adminAuthRouter.route("/login").post(login);
    // We use a Map to capture the email/password JSON body without a generic DTO
    @PostMapping("/login")
    public ResponseEntity<?> login(@RequestBody Map<String, String> loginData) {
        return adminService.login(loginData.get("email"), loginData.get("password"));
    }

    // Matches: adminAuthRouter.route("/logout").post(logout);
    @PostMapping("/logout")
    public ResponseEntity<?> logout() {

        return adminService.logout();
    }

    // Matches: adminAuthRouter.route("/getProfile").get(isAuthenticated, getProfile);
    @GetMapping("/getProfile")
    public ResponseEntity<?> getProfile(Principal principal) {
        // 'Principal' is automatically populated by our JwtAuthenticationFilter
        // It contains the userId (from the token subject)
        String userId = principal.getName();
        return adminService.getProfile(userId);
    }
}