package org.escuelaing.edu.co.arep.repository;

import org.escuelaing.edu.co.arep.model.PasswordResetToken;
import java.util.Optional;

public interface PasswordResetTokenRepository {
    Optional<PasswordResetToken> findByToken(String token);
    PasswordResetToken save(PasswordResetToken token);
    void delete(PasswordResetToken token);
    void deleteByUserId(String userId);
}
