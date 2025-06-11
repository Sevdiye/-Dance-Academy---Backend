package org.example.danceacademy.persistence.jpa.impl;

import jakarta.persistence.EntityManager;
import lombok.AllArgsConstructor;
import org.example.danceacademy.domain.Notification;
import org.example.danceacademy.domain.User;
import org.example.danceacademy.persistence.NotificationRepository;
import org.example.danceacademy.persistence.jpa.JpaNotification;
import org.example.danceacademy.persistence.jpa.converters.NotificationEntityConverter;
import org.example.danceacademy.persistence.jpa.entity.NotificationEntity;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
@AllArgsConstructor
public class NotificationRepositoryImpl implements NotificationRepository {
    private final JpaNotification jpaNotification;
    private final EntityManager entityManager;
    private static final Logger log = LoggerFactory.getLogger(NotificationRepositoryImpl.class);

    @Override
    public void saveNotification(Notification result, User user) {
        NotificationEntity entity = NotificationEntityConverter.analysisResultToNotificationEntity(result, user);
        log.info("NOTIFICATION_ENTITY: {}", entity);
        jpaNotification.save(entity);
    }

    @Override
    public void saveNotification(Notification notification) {
        NotificationEntity entity = NotificationEntityConverter.domainToEntity(notification);
        log.info("NOTIFICATION_ENTITY: {}", entity);
        jpaNotification.save(entity);
    }

    @Override
    public Page<Notification> findByIsReadAndUserId(boolean isRead, Long userId, Pageable pageable) {
        var notificationEntities = jpaNotification.findByIsReadAndUserId(isRead, userId, pageable);
        return notificationEntities.map(NotificationEntityConverter::convertToDomain);
    }

    @Override
    public void updateNotification(Long notificationId, Notification notification) {
        NotificationEntity entity = NotificationEntityConverter.domainToEntity(notification);
        entity.setNotificationId(notificationId);
        jpaNotification.save(entity);
    }

    @Override
    public Optional<Notification> findById(Long id) {
        return jpaNotification.findById(id)
                .map(NotificationEntityConverter::convertToDomain);
    }

    @Override
    public int getUnreadCountByUserId(Long userId) {
        return jpaNotification.getUnreadCountByUserId(userId);
    }

    @Override
    public List<Long> findUserIdsByDanceClassId(Long danceClassId) {
        return entityManager.createQuery("""
            SELECT DISTINCT b.user.id
            FROM BookingEntity b
            WHERE b.danceClass.id = :danceClassId
        """, Long.class)
                .setParameter("danceClassId", danceClassId)
                .getResultList();
    }
}
