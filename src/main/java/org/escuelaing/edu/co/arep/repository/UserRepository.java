package org.escuelaing.edu.co.arep.repository;

import org.escuelaing.edu.co.arep.model.User;
import java.util.Optional;
import java.util.List;

public interface UserRepository {
    Optional<User> findByUsername(String username);
    Optional<User> findByEmail(String email);
    Optional<User> findById(String id);
    User save(User user);
    void deleteById(String id);
    List<User> findAll();
}
