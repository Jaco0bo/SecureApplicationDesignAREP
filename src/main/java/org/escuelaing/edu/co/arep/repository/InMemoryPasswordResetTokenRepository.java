package org.escuelaing.edu.co.arep.repository;

import org.escuelaing.edu.co.arep.model.PasswordResetToken;
import org.springframework.stereotype.Repository;

import java.util.*;
import java.util.concurrent.ConcurrentHashMap;

@Repository
public class InMemoryPasswordResetTokenRepository implements PasswordResetTokenRepository {
    private final Map<String, PasswordResetToken> store = new ConcurrentHashMap<>();

    @Override
    public Optional<PasswordResetToken> findByToken(String token) {
        return store.values().stream().filter(t -> t.getToken().equals(token)).findFirst();
    }

    @Override
    public PasswordResetToken save(PasswordResetToken token) {
        if (token.getId() == null || token.getId().isBlank()) {
            token.setId(UUID.randomUUID().toString());
        }
        store.put(token.getId(), token);
        return token;
    }

    @Override
    public void delete(PasswordResetToken token) {
        store.remove(token.getId());
    }

    @Override
    public void deleteByUserId(String userId) {
        store.values().removeIf(t -> userId.equals(t.getUserId()));
    }
}
