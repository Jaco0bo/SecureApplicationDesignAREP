package org.escuelaing.edu.co.arep.service;

import org.escuelaing.edu.co.arep.model.*;
import org.escuelaing.edu.co.arep.repository.*;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import java.time.Instant;
import java.time.temporal.ChronoUnit;
import java.util.List;
import java.util.Optional;
import java.util.UUID;

@Service
public class UserServiceImpl implements UserService {
    private final UserRepository userRepository;
    private final PasswordResetTokenRepository tokenRepository;
    private final PasswordEncoder passwordEncoder;

    public UserServiceImpl(UserRepository userRepository,
                           PasswordResetTokenRepository tokenRepository,
                           PasswordEncoder passwordEncoder) {
        this.userRepository = userRepository;
        this.tokenRepository = tokenRepository;
        this.passwordEncoder = passwordEncoder;
    }

    @Override
    public User register(String username, String email, String rawPassword) {
        if (userRepository.findByUsername(username).isPresent()) {
            throw new IllegalArgumentException("username already exists");
        }
        if (userRepository.findByEmail(email).isPresent()) {
            throw new IllegalArgumentException("email already exists");
        }
        String hash = passwordEncoder.encode(rawPassword);
        User user = new User(username, email, hash);
        return userRepository.save(user);
    }

    @Override
    public Optional<User> findByUsername(String username) {
        return userRepository.findByUsername(username);
    }

    @Override
    public Optional<User> findById(String id) { return userRepository.findById(id); }

    @Override
    public User update(User user) {
        return userRepository.save(user);
    }

    @Override
    public void delete(String id) {
        userRepository.deleteById(id);
    }

    @Override
    public User assignRole(String userId, Role role) {
        User u = userRepository.findById(userId).orElseThrow(() -> new IllegalArgumentException("user not found"));
        u.getRoles().add(role);
        return userRepository.save(u);
    }

    @Override
    public String createPasswordResetToken(String email) {
        User user = userRepository.findByEmail(email).orElseThrow(() -> new IllegalArgumentException("email not found"));
        tokenRepository.deleteByUserId(user.getId());
        String token = UUID.randomUUID().toString();
        PasswordResetToken prt = new PasswordResetToken(user.getId(), token, Instant.now().plus(30, ChronoUnit.MINUTES));
        tokenRepository.save(prt);
        return token;
    }

    @Override
    public boolean resetPassword(String token, String newPassword) {
        Optional<PasswordResetToken> opt = tokenRepository.findByToken(token);
        if (opt.isEmpty()) return false;
        PasswordResetToken prt = opt.get();
        if (prt.getExpiresAt().isBefore(Instant.now())) {
            tokenRepository.delete(prt);
            return false;
        }
        User user = userRepository.findById(prt.getUserId()).orElse(null);
        if (user == null) return false;
        user.setPasswordHash(passwordEncoder.encode(newPassword));
        userRepository.save(user);
        tokenRepository.delete(prt);
        return true;
    }

    @Override
    public List<User> findAll() { return userRepository.findAll(); }
}
