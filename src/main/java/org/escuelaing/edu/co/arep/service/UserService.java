package org.escuelaing.edu.co.arep.service;

import org.escuelaing.edu.co.arep.model.User;
import org.escuelaing.edu.co.arep.model.Role;
import java.util.Optional;
import java.util.List;

public interface UserService {
    User register(String username, String email, String rawPassword);
    List<User> findAll();
    Optional<User> findByUsername(String username);
    Optional<User> findById(String id);
    User update(User user);
    void delete(String id);
    User assignRole(String userId, Role role);
    String createPasswordResetToken(String email); // returns token
    boolean resetPassword(String token, String newPassword);
}
