package org.escuelaing.edu.co.arep.controller;

import org.escuelaing.edu.co.arep.service.UserService;
import org.escuelaing.edu.co.arep.dto.*;
import org.escuelaing.edu.co.arep.security.JwtTokenProvider;
import org.escuelaing.edu.co.arep.model.User;
import org.springframework.http.ResponseEntity;
import org.springframework.security.authentication.*;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/auth")
public class AuthController {

    private final AuthenticationManager authManager;
    private final UserService userService;
    private final JwtTokenProvider jwtTokenProvider;

    public AuthController(AuthenticationManager authManager, UserService userService, JwtTokenProvider jwtTokenProvider) {
        this.authManager = authManager;
        this.userService = userService;
        this.jwtTokenProvider = jwtTokenProvider;
    }

    @PostMapping("/login")
    public ResponseEntity<?> login(@RequestBody AuthRequest request) {
        try {
            var authToken = new UsernamePasswordAuthenticationToken(request.getUsername(), request.getPassword());
            authManager.authenticate(authToken); // we only check creds exist; authentication manager requires a UserDetailsService in real app
            // Load user and create JWT
            var opt = userService.findByUsername(request.getUsername());
            if (opt.isEmpty()) return ResponseEntity.badRequest().body("Invalid credentials");
            User user = opt.get();
            String token = jwtTokenProvider.createToken(user.getUsername(), user.getRoles());
            return ResponseEntity.ok(new AuthResponse(token));
        } catch (BadCredentialsException ex) {
            return ResponseEntity.status(401).body("Invalid username/password");
        }
    }

    @PostMapping("/register")
    public ResponseEntity<?> register(@RequestBody RegisterRequest req) {
        try {
            User u = userService.register(req.getUsername(), req.getEmail(), req.getPassword());
            return ResponseEntity.ok(u);
        } catch (IllegalArgumentException e) {
            return ResponseEntity.badRequest().body(e.getMessage());
        }
    }

    @PostMapping("/password-reset-request")
    public ResponseEntity<?> passwordResetRequest(@RequestParam String email) {
        try {
            String token = userService.createPasswordResetToken(email);
            return ResponseEntity.ok(token);
        } catch (IllegalArgumentException e) {
            return ResponseEntity.badRequest().body(e.getMessage());
        }
    }

    @PostMapping("/password-reset")
    public ResponseEntity<?> passwordReset(@RequestBody PasswordResetRequest req) {
        boolean ok = userService.resetPassword(req.getToken(), req.getNewPassword());
        if (ok) return ResponseEntity.ok("Password reset successful");
        return ResponseEntity.badRequest().body("Invalid or expired token");
    }
}
