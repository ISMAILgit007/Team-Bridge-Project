package com.teambridge.teambridge_backend.repository;

import com.teambridge.teambridge_backend.entity.Notification;
import com.teambridge.teambridge_backend.entity.User;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;
import org.springframework.transaction.annotation.Transactional;
import java.util.List;

@Repository
public interface NotificationRepository extends JpaRepository<Notification, Long> {

    List<Notification> findByUserAndLuFalseOrderByDateCreationDesc(User user);

    List<Notification> findByUserOrderByDateCreationDesc(User user);

    @Modifying
    @Transactional
    @Query("UPDATE Notification n SET n.lu = true WHERE n.user.id = :userId")
    void marquerToutesCommeLues(@Param("userId") Long userId);
}