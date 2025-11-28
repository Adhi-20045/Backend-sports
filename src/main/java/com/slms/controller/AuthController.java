package com.slms.controller;

import com.slms.dto.LoginRequest;
import com.slms.dto.SignupRequest;
import com.slms.dto.JwtResponse;
import com.slms.dto.MessageResponse;
import com.slms.entity.User;
import com.slms.security.JwtUtils;
import com.slms.service.UserService;
import com.slms.service.PasswordResetTokenService;
import com.slms.service.MailService;
import com.slms.dto.ForgotPasswordRequest;
import com.slms.dto.ResetPasswordRequest;
import com.slms.entity.PasswordResetToken;
import jakarta.validation.Valid;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.web.bind.annotation.*;

@CrossOrigin(origins = "*", maxAge = 3600)
@RestController
@RequestMapping("/auth")
public class AuthController {

    @Autowired
    AuthenticationManager authenticationManager;

    @Autowired
    UserService userService;

    @Autowired
    JwtUtils jwtUtils;

    @Autowired
    PasswordResetTokenService passwordResetTokenService;

    @Autowired
    MailService mailService;

    @PostMapping("/login")
    public ResponseEntity<?> authenticateUser(@Valid @RequestBody LoginRequest loginRequest) {
        try {
            Authentication authentication = authenticationManager.authenticate(
                    new UsernamePasswordAuthenticationToken(
                            loginRequest.getUsername(),
                            loginRequest.getPassword())
            );

            SecurityContextHolder.getContext().setAuthentication(authentication);
            String jwt = jwtUtils.generateJwtToken(authentication);

            User userDetails = (User) authentication.getPrincipal();
            String refreshToken = jwtUtils.generateRefreshToken(userDetails.getUsername());

            // Update last login
            userService.updateLastLogin(userDetails.getUsername());

            return ResponseEntity.ok(new JwtResponse(
                    jwt,
                    refreshToken,
                    userDetails.getId(),
                    userDetails.getUsername(),
                    userDetails.getEmail(),
                    userDetails.getRole().name()
            ));
        } catch (Exception e) {
            // Log detailed cause (temporarily for debugging)
            System.err.println("[AUTH-DEBUG] Login failed for username='" + loginRequest.getUsername() + "' : " + e.getClass().getName() + " - " + e.getMessage());
            // Return 401 Unauthorized for invalid credentials
            return ResponseEntity.status(401)
                    .body(new MessageResponse("Error: Invalid credentials"));
        }
    }

    @PostMapping("/register")
    public ResponseEntity<?> registerUser(@Valid @RequestBody SignupRequest signUpRequest) {
        try {
            User user = userService.create(
                    signUpRequest.getUsername(),
                    signUpRequest.getEmail(),
                    signUpRequest.getPassword(),
                    User.Role.valueOf(signUpRequest.getRole().toUpperCase())
            );

            return ResponseEntity.ok(new MessageResponse("User registered successfully!"));
        } catch (RuntimeException e) {
            return ResponseEntity.badRequest()
                    .body(new MessageResponse(e.getMessage()));
        } catch (Exception e) {
            return ResponseEntity.badRequest()
                    .body(new MessageResponse("Error: Registration failed!"));
        }
    }

    @PostMapping("/refresh")
    public ResponseEntity<?> refreshToken(@RequestParam String refreshToken) {
        try {
            if (jwtUtils.validateJwtToken(refreshToken)) {
                String username = jwtUtils.getUserNameFromJwtToken(refreshToken);
                String newToken = jwtUtils.generateJwtToken(username);
                String newRefreshToken = jwtUtils.generateRefreshToken(username);

                User user = userService.findByUsername(username)
                        .orElseThrow(() -> new RuntimeException("User not found"));

                return ResponseEntity.ok(new JwtResponse(
                        newToken,
                        newRefreshToken,
                        user.getId(),
                        user.getUsername(),
                        user.getEmail(),
                        user.getRole().name()
                ));
            } else {
                return ResponseEntity.badRequest()
                        .body(new MessageResponse("Error: Invalid refresh token!"));
            }
        } catch (Exception e) {
            return ResponseEntity.badRequest()
                    .body(new MessageResponse("Error: Token refresh failed!"));
        }
    }

    @PostMapping("/logout")
    public ResponseEntity<?> logoutUser() {
        SecurityContextHolder.clearContext();
        return ResponseEntity.ok(new MessageResponse("User logged out successfully!"));
    }

    @PostMapping("/forgot-password")
    public ResponseEntity<?> forgotPassword(@Valid @RequestBody ForgotPasswordRequest forgotPasswordRequest) {
        try {
            userService.findByEmail(forgotPasswordRequest.getEmail())
                    .ifPresent(user -> {
                        passwordResetTokenService.invalidateTokensForUser(user);
                        PasswordResetToken token = passwordResetTokenService.createToken(user);
                        mailService.sendPasswordResetEmail(user.getEmail(), user.getUsername(), token.getToken());
                    });

            return ResponseEntity.ok(new MessageResponse("If an account exists for that email, a reset link has been sent."));
        } catch (Exception e) {
            return ResponseEntity.badRequest().body(new MessageResponse("Error: " + e.getMessage()));
        }
    }

    @PostMapping("/reset-password")
    public ResponseEntity<?> resetPassword(@Valid @RequestBody ResetPasswordRequest resetPasswordRequest) {
        try {
            PasswordResetToken token = passwordResetTokenService.findValidToken(resetPasswordRequest.getToken())
                    .orElseThrow(() -> new RuntimeException("Invalid or expired reset token"));

            userService.changePassword(token.getUser().getId(), resetPasswordRequest.getPassword());
            passwordResetTokenService.markTokenUsed(token);

            return ResponseEntity.ok(new MessageResponse("Password has been reset successfully."));
        } catch (Exception e) {
            return ResponseEntity.badRequest().body(new MessageResponse("Error: " + e.getMessage()));
        }
    }

    // Debug endpoint to check if users exist
    @GetMapping("/debug/users")
    public ResponseEntity<?> debugUsers() {
        try {
            java.util.Map<String, Object> response = new java.util.HashMap<>();
            response.put("totalUsers", userService.findAll().size());
            response.put("adminExists", userService.findByUsername("admin").isPresent());
            response.put("managerExists", userService.findByUsername("manager").isPresent());
            response.put("playerExists", userService.findByUsername("player").isPresent());
            response.put("fanExists", userService.findByUsername("fan").isPresent());
            
            java.util.List<User> allUsers = userService.findAll();
            response.put("usernames", allUsers.stream().map(User::getUsername).toList());
            
            return ResponseEntity.ok(response);
        } catch (Exception e) {
            return ResponseEntity.badRequest()
                    .body(new MessageResponse("Debug error: " + e.getMessage()));
        }
    }
}