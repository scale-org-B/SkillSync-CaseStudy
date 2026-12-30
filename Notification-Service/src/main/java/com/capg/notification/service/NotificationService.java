package com.capg.notification.service;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Service;
import org.springframework.beans.factory.annotation.Autowired;
import java.time.LocalDateTime;

import com.capg.notification.entity.Notification;
import com.capg.notification.repository.NotificationRepository;

import com.capg.notification.event.SessionEvent;
import com.capg.notification.event.MentorEvent;
import com.capg.notification.exception.EventProcessingException;

/**
 * Notification Service
 * Handles processing of session events and sending notifications
 */
@Service
public class NotificationService {
    
    private static final Logger logger = LoggerFactory.getLogger(NotificationService.class);

    @Autowired
    private NotificationRepository notificationRepository;

    private void saveNotification(Long userId, String message) {
        if (userId == null) return;
        Notification notification = Notification.builder()
                .userId(userId)
                .message(message)
                .createdAt(LocalDateTime.now())
                .isRead(false)
                .build();
        notificationRepository.save(notification);
    }

    /**
     * Handle session events and send appropriate notifications
     * 
     * @param event the SessionEvent to process
     * @throws EventProcessingException if event processing fails
     */
    public void handle(SessionEvent event) {
        
        if (event == null) {
            throw new EventProcessingException("Event cannot be null");
        }
        
        if (event.getSessionId() == null || event.getSessionId() <= 0) {
            throw new EventProcessingException("Invalid session ID in event", event.getSessionId());
        }
        
        try {
            String type = event.getEventType();
            
            if (type == null || type.isEmpty()) {
                throw new EventProcessingException("Event type cannot be null or empty", event.getSessionId());
            }
            
            switch (type) {
                case "REQUESTED":
                    handleSessionRequestedNotification(event);
                    break;
                case "ACCEPTED":
                    handleSessionAcceptedNotification(event);
                    break;
                case "REMINDER":
                    handleSessionReminderNotification(event);
                    break;
                case "CANCELLED":
                    handleSessionCancelledNotification(event);
                    break;
                case "REJECTED":
                    handleSessionRejectedNotification(event);
                    break;
                default:
                    logger.warn("Unknown event type: {} for session ID: {}", type, event.getSessionId());
            }
        } catch (EventProcessingException e) {
            logger.error("Error processing event for session ID: {}", event.getSessionId(), e);
            throw e;
        } catch (Exception e) {
            logger.error("Unexpected error processing event for session ID: {}", event.getSessionId(), e);
            throw new EventProcessingException("Failed to process event: " + e.getMessage(), 
                    event.getSessionId(), e);
        }
    }
    
    private void handleSessionRequestedNotification(SessionEvent event) {
        String msg = "Session Booked " + event.getSessionId();
        System.out.println("Notification: " + msg);
        saveNotification(event.getMentorId(), msg);
        logger.info("Session requested notification sent for session ID: {}", event.getSessionId());
    }
    
    private void handleSessionAcceptedNotification(SessionEvent event) {
        String msg = "Session Accepted " + event.getSessionId();
        System.out.println("Notification: " + msg);
        saveNotification(event.getLearnerId(), msg);
        logger.info("Session accepted notification sent for session ID: {}", event.getSessionId());
    }
    
    private void handleSessionReminderNotification(SessionEvent event) {
        String msg = "Session Reminder " + event.getSessionId();
        System.out.println("Notification: " + msg);
        saveNotification(event.getMentorId(), msg);
        saveNotification(event.getLearnerId(), msg);
        logger.info("Session reminder notification sent for session ID: {}", event.getSessionId());
    }
    
    private void handleSessionCancelledNotification(SessionEvent event) {
        String msg = "Session Cancelled " + event.getSessionId();
        System.out.println("Notification: " + msg);
        saveNotification(event.getMentorId(), msg);
        saveNotification(event.getLearnerId(), msg);
        logger.info("Session cancelled notification sent for session ID: {}", event.getSessionId());
    }
    
    private void handleSessionRejectedNotification(SessionEvent event) {
        String msg = "Session Rejected " + event.getSessionId();
        System.out.println("Notification: " + msg);
        saveNotification(event.getLearnerId(), msg);
        logger.info("Session rejected notification sent for session ID: {}", event.getSessionId());
    }

    public void handleMentorEvent(MentorEvent event) {
        if (event == null) {
            throw new EventProcessingException("Event cannot be null");
        }

        if (event.getMentorId() == null || event.getMentorId() <= 0) {
            throw new EventProcessingException("Invalid mentor ID in event", event.getMentorId());
        }

        String type = event.getEventType();
        if ("APPLIED".equals(type)) {
            String msg = "Mentor Applied - ID " + event.getMentorId();
            System.out.println("Notification: " + msg);
            saveNotification(event.getMentorId(), msg);
            logger.info("Mentor applied notification received for mentor ID: {}", event.getMentorId());
        } else if ("APPROVED".equals(type)) {
            String msg = "Mentor Approved - ID " + event.getMentorId();
            System.out.println("Notification: " + msg);
            saveNotification(event.getMentorId(), msg);
            logger.info("Mentor approved notification received for mentor ID: {}", event.getMentorId());
        } else {
            logger.warn("Unknown mentor event type: {} for mentor ID: {}", type, event.getMentorId());
        }
    }
}