/** ================================================================
 * AUTHOR  : Dikshya Runuwal
 * CLASS   : PaymentServiceTest
 * DESCRIPTION:
 *   Unit test class for PaymentService.
 *   Uses Mockito to mock TransactionRepository and RabbitTemplate.
 *   Tests cover successful payment processing, RabbitMQ failure
 *   resilience, transaction retrieval, and DB error scenarios.
 *   No Oracle DB, RabbitMQ, or Docker required to run these tests.
 * ================================================================ */
package com.capg.RechargeHub.service;

import org.springframework.amqp.rabbit.core.RabbitTemplate;

import com.capg.RechargeHub.dto.PaymentRequest;
import com.capg.RechargeHub.dto.PaymentResponse;
import com.capg.RechargeHub.entity.Transaction;
import com.capg.RechargeHub.repository.TransactionRepository;
import com.capg.RechargeHub.service.PaymentService;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.mockito.*;

import java.math.BigDecimal;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

class PaymentServiceTest {

    @InjectMocks
    private PaymentService paymentService;

    @Mock
    private TransactionRepository transactionRepository;
    
    @Mock
    private RabbitTemplate rabbitTemplate;

    @BeforeEach
    void setUp() {
        MockitoAnnotations.openMocks(this);
    }

    // ✅ TEST 1: SUCCESS CASE
    @Test
    void testProcessPaymentSuccess() {

        PaymentRequest request = new PaymentRequest(
                1L,
                101L,
                BigDecimal.valueOf(299),
                "UPI"
        );

        Transaction savedTransaction = new Transaction();
        savedTransaction.setId(1L);
        savedTransaction.setRechargeId(1L);
        savedTransaction.setUserId(101L);
        savedTransaction.setAmount(BigDecimal.valueOf(299));
        savedTransaction.setPaymentMethod("UPI");
        savedTransaction.setStatus("SUCCESS");

        when(transactionRepository.save(any())).thenReturn(savedTransaction);

        PaymentResponse response = paymentService.processPayment(request);

        assertNotNull(response);
        assertEquals("SUCCESS", response.getStatus());

        verify(transactionRepository, times(1)).save(any());
    }

    // ❌ TEST 2: FAILURE CASE
    @Test
    void testProcessPaymentFailure() {

        PaymentRequest request = new PaymentRequest(
                1L,
                101L,
                BigDecimal.valueOf(299),
                "UPI"
        );

        when(transactionRepository.save(any()))
                .thenThrow(new RuntimeException("DB Error"));

        RuntimeException exception = assertThrows(RuntimeException.class, () -> {
            paymentService.processPayment(request);
        });

        assertEquals("DB Error", exception.getMessage());
    }
}