/** ================================================================
 * AUTHOR  : Dikshya Runuwal
 * CLASS   : NotificationListener
 * DESCRIPTION:
 *   RabbitMQ message listener for the Notification Service.
 *   Consumes PaymentEvent messages from the payment_queue.
 *   Creates and persists a Notification record for each event
 *   with the payment status and recharge ID in the message body.
 * ================================================================ */
package com.capg.RechargeHub.service;

import org.springframework.amqp.rabbit.annotation.RabbitListener;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import com.capg.RechargeHub.config.RabbitMQConfig;
import com.capg.RechargeHub.dto.PaymentEvent;
import com.capg.RechargeHub.entity.Notification;
import com.capg.RechargeHub.repository.NotificationRepository;

import java.time.LocalDateTime;

@Service
public class NotificationListener {

    @Autowired
    private NotificationRepository notificationRepository;

    @RabbitListener(queues = RabbitMQConfig.QUEUE)
    public void consumePaymentEvent(PaymentEvent event) {
        System.out.println("Received payment event for rechargeId: " + event.getRechargeId() + " Status: " + event.getStatus());
        
        String message = "Your payment for recharge ID " + event.getRechargeId() + " has " + event.getStatus() + ".";
        
        Notification notification = new Notification();
        notification.setUserId(event.getUserId());
        notification.setMessage(message);
        notification.setType("SMS");
        notification.setStatus("SENT");
        notification.setCreatedAt(LocalDateTime.now());
                
        notificationRepository.save(notification);
    }
}
