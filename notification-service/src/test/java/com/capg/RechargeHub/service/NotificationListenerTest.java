/** ================================================================
 * AUTHOR  : Dikshya Runuwal
 * CLASS   : NotificationListenerTest
 * DESCRIPTION:
 *   Unit test class for NotificationListener.
 *   Directly invokes the consumePaymentEvent method without
 *   requiring a running RabbitMQ broker.
 *   Verifies that a Notification entity is saved to the repository
 *   when a PaymentEvent is received.
 * ================================================================ */
package com.capg.RechargeHub.service;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import com.capg.RechargeHub.dto.PaymentEvent;
import com.capg.RechargeHub.repository.NotificationRepository;
import com.capg.RechargeHub.service.NotificationListener;

import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class) // ✅ Required for JUnit 5 + Mockito
public class NotificationListenerTest {

    @Mock
    private NotificationRepository notificationRepository;

    @InjectMocks
    private NotificationListener notificationListener;

    @Test
    void testConsumePaymentEvent() {
        PaymentEvent event = new PaymentEvent(1L, 200L, 101L, "SUCCESS");
        notificationListener.consumePaymentEvent(event);

        verify(notificationRepository, times(1)).save(any());
    }
}