package net.urumbu.phys_lab_ms.repository;

import net.urumbu.phys_lab_ms.entity.UserCalendarToken;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.Optional;

public interface UserCalendarTokenRepository extends JpaRepository<UserCalendarToken, Long> {
    Optional<UserCalendarToken> findByUserIdAndRole(Long userId, String role);
    Optional<UserCalendarToken> findByEmail(String email);
}
