package org.escuelaing.edu.co.arep.repository;

import org.escuelaing.edu.co.arep.model.User;
import org.springframework.stereotype.Repository;

import java.util.*;
import java.util.concurrent.ConcurrentHashMap;

@Repository
public class InMemoryUserRepository implements UserRepository {
    private final Map<String, User> store = new ConcurrentHashMap<>();

    @Override
    public Optional<User> findByUsername(String username) {
        return store.values().stream().filter(u -> username.equals(u.getUsername())).findFirst();
    }

    @Override
    public Optional<User> findByEmail(String email) {
        return store.values().stream().filter(u -> email.equals(u.getEmail())).findFirst();
    }

    @Override
    public Optional<User> findById(String id) {
        return Optional.ofNullable(store.get(id));
    }

    @Override
    public User save(User user) {
        if (user.getId() == null || user.getId().isBlank()) {
            user.setId(UUID.randomUUID().toString());
        }
        store.put(user.getId(), user);
        return user;
    }

    @Override
    public void deleteById(String id) {
        store.remove(id);
    }

    @Override
    public List<User> findAll() {
        return new ArrayList<>(store.values());
    }
}
