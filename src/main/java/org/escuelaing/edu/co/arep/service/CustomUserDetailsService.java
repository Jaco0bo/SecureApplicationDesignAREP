package org.escuelaing.edu.co.arep.service;

import org.escuelaing.edu.co.arep.model.User;
import org.escuelaing.edu.co.arep.repository.UserRepository;
import org.springframework.security.core.userdetails.*;
import org.springframework.stereotype.Service;

import java.util.stream.Collectors;

@Service
public class CustomUserDetailsService implements UserDetailsService {
    private final UserRepository userRepository;
    public CustomUserDetailsService(UserRepository userRepository) {
        this.userRepository = userRepository;
    }

    // usado por authManager
    @Override
    public UserDetails loadUserByUsername(String username) throws UsernameNotFoundException {
        User u = userRepository.findByUsername(username)
                .orElseThrow(() -> new UsernameNotFoundException("User not found"));
        String[] authorities = u.getRoles().stream()
                .map(r -> "ROLE_" + r.name()).collect(Collectors.toList()).toArray(new String[0]);
        return org.springframework.security.core.userdetails.User
                .withUsername(u.getUsername())
                .password(u.getPasswordHash()) // passwordHash en el modelo
                .authorities(authorities)
                .accountExpired(false)
                .accountLocked(false)
                .credentialsExpired(false)
                .disabled(!u.isEnabled())
                .build();
    }

    // helper que usaba tu filtro JWT para obtener User completo
    public User loadUserByUsernameFull(String username) {
        return userRepository.findByUsername(username).orElse(null);
    }
}
