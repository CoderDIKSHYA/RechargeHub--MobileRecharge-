package com.capg.RechargeHub.service;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import org.springframework.stereotype.Service;

import com.capg.RechargeHub.client.*;
import com.capg.RechargeHub.dto.*;
import com.capg.RechargeHub.entity.Recharge;
import com.capg.RechargeHub.repository.RechargeRepository;

import java.util.List;
import java.util.stream.Collectors;

/** ================================================================
 * AUTHOR  : Dikshya Runuwal
 * CLASS   : RechargeService
 * DESCRIPTION:
 *   Service layer for the Recharge Service microservice.
 *   Orchestrates the full recharge workflow including user validation,
 *   operator and plan validation, recharge persistence, payment
 *   processing via Feign client, and status update.
 *   Handles payment failures gracefully by marking recharge as FAILED.
 * ================================================================ */
@Service
public class RechargeService {

    /** Logger instance for tracking service operations and errors */
    private static final Logger logger = LoggerFactory.getLogger(RechargeService.class);

    private final RechargeRepository rechargeRepository;
    private final UserClient userClient;
    private final OperatorClient operatorClient;
    private final PaymentClient paymentClient;

    /* ================================================================
     * CONSTRUCTOR: RechargeService
     * DESCRIPTION:
     *   Constructor injection of all dependencies.
     *   Preferred over field injection for testability with Mockito.
     * ================================================================ */
    public RechargeService(RechargeRepository rechargeRepository,
                           UserClient userClient,
                           OperatorClient operatorClient,
                           PaymentClient paymentClient) {
        this.rechargeRepository = rechargeRepository;
        this.userClient = userClient;
        this.operatorClient = operatorClient;
        this.paymentClient = paymentClient;
    }

    /* ================================================================
     * METHOD: initiateRecharge
     * DESCRIPTION:
     *   Executes the full recharge workflow:
     *   1. Validates user via user-service Feign call.
     *   2. Validates operator and plan via operator-service Feign call.
     *   3. Saves recharge with PENDING status.
     *   4. Calls payment-service to process payment.
     *   5. Updates recharge status to SUCCESS or FAILED.
     * ================================================================ */
    public RechargeResponse initiateRecharge(Long userId, RechargeRequest request) {

        logger.info("Starting recharge for userId: {}", userId);

        UserDto user = userClient.getUserById(userId);
        if (user == null) {
            throw new RuntimeException("User not found");
        }

        OperatorDto operator = operatorClient.getOperatorById(request.getOperatorId());
        PlanDto plan = operatorClient.getPlanById(request.getPlanId());

        if (operator == null || plan == null ||
            !plan.getOperatorId().equals(operator.getId())) {
            throw new RuntimeException("Invalid Operator or Plan");
        }

        Recharge recharge = new Recharge(
                userId,
                operator.getId(),
                plan.getId(),
                request.getMobileNumber(),
                plan.getAmount(),
                "PENDING"
        );
        recharge = rechargeRepository.save(recharge);

        PaymentRequest paymentRequest = new PaymentRequest(
                recharge.getId(),
                userId,
                plan.getAmount(),
                request.getPaymentMethod()
        );

        try {
            logger.info("Calling payment service...");
            PaymentResponse paymentResponse = paymentClient.processPayment(paymentRequest);

            if (paymentResponse == null) {
                throw new RuntimeException("Payment response is null");
            }

            recharge.setStatus(paymentResponse.getStatus());
            recharge = rechargeRepository.save(recharge);
            logger.info("Recharge successful for id: {}", recharge.getId());
            return mapToResponse(recharge, "Recharge successful");

        } catch (Exception e) {
            logger.error("Payment failed: {}", e.getMessage());
            recharge.setStatus("FAILED");
            rechargeRepository.save(recharge);
            return mapToResponse(recharge, "Recharge failed during payment");
        }
    }

    /* ================================================================
     * METHOD: getRechargeById
     * DESCRIPTION:
     *   Retrieves a recharge record by its ID.
     *   Throws RuntimeException if the record is not found.
     * ================================================================ */
    public RechargeResponse getRechargeById(Long id) {
        Recharge recharge = rechargeRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Recharge not found"));
        return mapToResponse(recharge, "Success");
    }

    /* ================================================================
     * METHOD: getRechargesByUserId
     * DESCRIPTION:
     *   Returns all recharge records for a given user ID.
     *   Maps each entity to a response DTO before returning.
     * ================================================================ */
    public List<RechargeResponse> getRechargesByUserId(Long userId) {
        return rechargeRepository.findByUserId(userId).stream()
                .map(r -> mapToResponse(r, "Success"))
                .collect(Collectors.toList());
    }

    /* ================================================================
     * METHOD: mapToResponse
     * DESCRIPTION:
     *   Private helper that maps a Recharge entity to a
     *   RechargeResponse DTO for API output.
     * ================================================================ */
    private RechargeResponse mapToResponse(Recharge recharge, String message) {
        return new RechargeResponse(
                recharge.getId(),
                recharge.getUserId(),
                recharge.getOperatorId(),
                recharge.getPlanId(),
                recharge.getMobileNumber(),
                recharge.getAmount(),
                recharge.getStatus(),
                recharge.getCreatedAt(),
                message
        );
    }
}
