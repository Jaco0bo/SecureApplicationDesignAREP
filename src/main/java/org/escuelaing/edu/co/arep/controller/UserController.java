package org.escuelaing.edu.co.arep.controller;

import org.escuelaing.edu.co.arep.service.UserService;
import org.escuelaing.edu.co.arep.model.User;
import org.escuelaing.edu.co.arep.model.Role;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import java.util.Optional;
import java.util.List;

@RestController
@RequestMapping("/api/users")
public class UserController {

    private final UserService userService;
    public UserController(UserService userService) { this.userService = userService; }

    @GetMapping
    public ResponseEntity<List<User>> all() {
        return ResponseEntity.ok(userService.findAll());
    }

    @GetMapping("/{id}")
    public ResponseEntity<?> getById(@PathVariable String id) {
        Optional<User> u = userService.findById(id);
        return u.map(ResponseEntity::ok).orElseGet(() -> ResponseEntity.notFound().build());
    }

    @PutMapping("/{id}")
    public ResponseEntity<?> update(@PathVariable String id, @RequestBody User user) {
        // Only certain fields should be allowed to update (avoid password changes here)
        Optional<User> existing = userService.findById(id);
        if (existing.isEmpty()) return ResponseEntity.notFound().build();
        User e = existing.get();
        e.setEmail(user.getEmail());
        e.setUsername(user.getUsername());
        userService.update(e);
        return ResponseEntity.ok(e);
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<?> delete(@PathVariable String id) {
        userService.delete(id);
        return ResponseEntity.ok().build();
    }

    @PostMapping("/{id}/roles")
    public ResponseEntity<?> addRole(@PathVariable String id, @RequestParam Role role) {
        try {
            User u = userService.assignRole(id, role);
            return ResponseEntity.ok(u);
        } catch (IllegalArgumentException e) {
            return ResponseEntity.badRequest().body(e.getMessage());
        }
    }
}
