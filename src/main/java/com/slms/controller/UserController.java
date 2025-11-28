package com.slms.controller;

import com.slms.dto.UpdateProfileRequest;
import com.slms.entity.User;
import com.slms.service.UserService;
import jakarta.validation.Valid;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/users")
public class UserController {

    @Autowired
    private UserService userService;

    @Autowired
    private PasswordEncoder passwordEncoder;

    @GetMapping("/me")
    public ResponseEntity<?> getCurrentUser() {
        Authentication authentication = SecurityContextHolder.getContext().getAuthentication();
        if (authentication == null || !authentication.isAuthenticated()) {
            return ResponseEntity.status(401).body("Not authenticated");
        }

        String username = authentication.getName();
        return userService.findByUsername(username)
                .map(user -> {
                    // Return sanitized user data (no password)
                    return ResponseEntity.ok(new UserProfileResponse(user));
                })
                .orElse(ResponseEntity.notFound().build());
    }

    @PutMapping("/me")
    public ResponseEntity<?> updateCurrentUser(@Valid @RequestBody UpdateProfileRequest request) {
        Authentication authentication = SecurityContextHolder.getContext().getAuthentication();
        if (authentication == null || !authentication.isAuthenticated()) {
            return ResponseEntity.status(401).body("Not authenticated");
        }

        String username = authentication.getName();
        return userService.findByUsername(username)
                .map(user -> {
                    // Update allowed fields
                    if (request.getEmail() != null && !request.getEmail().equals(user.getEmail())) {
                        if (userService.existsByEmail(request.getEmail())) {
                            return ResponseEntity.badRequest().body("Email already in use");
                        }
                        user.setEmail(request.getEmail());
                    }

                    if (request.getProfilePicture() != null) {
                        user.setProfilePicture(request.getProfilePicture());
                    }

                    if (request.getNewPassword() != null && !request.getNewPassword().isEmpty()) {
                        user.setPassword(passwordEncoder.encode(request.getNewPassword()));
                    }

                    User updated = userService.update(user);
                    return ResponseEntity.ok(new UserProfileResponse(updated));
                })
                .orElse(ResponseEntity.notFound().build());
    }

    // Inner class for sanitized user response
    public static class UserProfileResponse {
        private Long id;
        private String username;
        private String email;
        private String role;
        private String profilePicture;
        private String dateJoined;
        private String lastLogin;
        private String status;

        public UserProfileResponse(User user) {
            this.id = user.getId();
            this.username = user.getUsername();
            this.email = user.getEmail();
            this.role = user.getRole().name();
            this.profilePicture = user.getProfilePicture();
            this.dateJoined = user.getDateJoined() != null ? user.getDateJoined().toString() : null;
            this.lastLogin = user.getLastLogin() != null ? user.getLastLogin().toString() : null;
            this.status = user.getStatus().name();
        }

        // Getters
        public Long getId() { return id; }
        public String getUsername() { return username; }
        public String getEmail() { return email; }
        public String getRole() { return role; }
        public String getProfilePicture() { return profilePicture; }
        public String getDateJoined() { return dateJoined; }
        public String getLastLogin() { return lastLogin; }
        public String getStatus() { return status; }
    }
}
