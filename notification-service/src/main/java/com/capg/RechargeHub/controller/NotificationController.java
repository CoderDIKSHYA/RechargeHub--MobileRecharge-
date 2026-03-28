/** ================================================================
 * AUTHOR  : Dikshya Runuwal
 * CLASS   : NotificationController
 * DESCRIPTION:
 *   REST controller for the Notification Service.
 *   Exposes APIs for querying notifications by ID, user ID,
 *   or fetching all notifications.
 *   Delegates all business logic to NotificationService.
 *   Swagger annotations are applied for API documentation.
 * ================================================================ */
package com.capg.RechargeHub.controller;

import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;

import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import com.capg.RechargeHub.dto.NotificationResponse;
import com.capg.RechargeHub.service.NotificationService;

import java.util.List;

/*
 * This class handles notification REST APIs.
 * It acts as the controller layer in the microservice architecture.
 * Logging is added to track incoming REST requests and outcomes.
 */
@Tag(name = "Notification APIs", description = "Manage notifications")
@RestController
@RequestMapping("/api/notifications")
public class NotificationController {

    private static final Logger logger = LogManager.getLogger(NotificationController.class);

    @Autowired
    private NotificationService notificationService;

    @Operation(summary = "Get all notifications")
    @GetMapping
    public ResponseEntity<List<NotificationResponse>> getAllNotifications() {
        logger.info("Request received: getAllNotifications");
        List<NotificationResponse> notifications = notificationService.getAllNotifications();
        logger.info("Successfully fetched {} notifications", notifications.size());
        return ResponseEntity.ok(notifications);
    }

    @Operation(summary = "Get notification by ID")
    @GetMapping("/{id}")
    public ResponseEntity<NotificationResponse> getNotificationById(@PathVariable Long id) {
        logger.info("Request received: getNotificationById id={}", id);
        try {
            NotificationResponse response = notificationService.getNotificationById(id);
            logger.info("Notification {} fetched successfully", id);
            return ResponseEntity.ok(response);
        } catch (Exception e) {
            logger.error("Error fetching notification {}", id, e);
            throw e;
        }
    }

    @Operation(summary = "Get notifications by User ID")
    @GetMapping("/user/{userId}")
    public ResponseEntity<List<NotificationResponse>> getNotificationsByUserId(@PathVariable Long userId) {
        logger.info("Request received: getNotificationsByUserId userId={}", userId);
        try {
            List<NotificationResponse> response = notificationService.getNotificationsByUserId(userId);
            logger.info("Notifications for user {} fetched successfully, count={}", userId, response.size());
            return ResponseEntity.ok(response);
        } catch (Exception e) {
            logger.error("Error fetching notifications for user {}", userId, e);
            throw e;
        }
    }
}