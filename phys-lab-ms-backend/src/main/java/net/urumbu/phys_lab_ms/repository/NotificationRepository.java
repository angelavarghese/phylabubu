package net.urumbu.phys_lab_ms.repository;

import net.urumbu.phys_lab_ms.entity.Notification;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.List;
import java.util.Collection;

public interface NotificationRepository extends JpaRepository<Notification, Long> {
    List<Notification> findByRecipientIdOrderByCreatedAtDesc(Long recipientId);
    List<Notification> findAllByOrderByCreatedAtDesc();
    void deleteByRecipientIdAndTypeIn(Long recipientId, Collection<String> types);
    // NotificationRepository.java
    @Modifying
    @Query("DELETE FROM Notification n WHERE n.recipientId = :recipientId")
    void deleteByRecipientId(@Param("recipientId") Long recipientId);

}