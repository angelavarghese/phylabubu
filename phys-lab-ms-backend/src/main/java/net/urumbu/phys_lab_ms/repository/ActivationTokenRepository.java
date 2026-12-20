package net.urumbu.phys_lab_ms.repository;

import net.urumbu.phys_lab_ms.entity.ActivationToken;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.time.Instant;
import java.util.Optional;

public interface ActivationTokenRepository extends JpaRepository<ActivationToken, String> {

    Optional<ActivationToken> findTopByAccountRoleAndAccountIdAndExpiresAtAfterOrderByCreatedAtDesc(
            String accountRole, Long accountId, Instant now);

    void deleteByAccountRoleAndAccountId(String accountRole, Long accountId);

    @Modifying
    @Query("""
            delete from ActivationToken token
            where token.tokenHash = :tokenHash
              and token.accountRole = :accountRole
              and token.accountId = :accountId
              and token.expiresAt > :now
            """)
    int consumeIfValid(
            @Param("tokenHash") String tokenHash,
            @Param("accountRole") String accountRole,
            @Param("accountId") Long accountId,
            @Param("now") Instant now);
}
