package com.capg.RechargeHub.service;

import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import com.capg.RechargeHub.dto.OperatorDto;
import com.capg.RechargeHub.dto.PlanDto;
import com.capg.RechargeHub.entity.Operator;
import com.capg.RechargeHub.entity.Plan;
import com.capg.RechargeHub.repository.OperatorRepository;
import com.capg.RechargeHub.repository.PlanRepository;

import java.util.List;
import java.util.stream.Collectors;

/*
 * This class handles operator and plan business logic.
 * It acts as the service layer and coordinates repository operations.
 * Logging is added for entry/exit and exceptions.
 */
@Service
public class OperatorService {

    private static final Logger logger = LogManager.getLogger(OperatorService.class);

    @Autowired
    private OperatorRepository operatorRepository;

    @Autowired
    private PlanRepository planRepository;

    // Get all operators
    public List<OperatorDto> getAllOperators() {
        logger.info("Entering getAllOperators");
        try {
            List<OperatorDto> result = operatorRepository.findAll()
                    .stream()
                    .map(this::mapToOperatorDto)
                    .collect(Collectors.toList());
            logger.info("getAllOperators returned {} operators", result.size());
            return result;
        } catch (Exception e) {
            logger.error("Error in getAllOperators", e);
            throw e;
        }
    }

    // Get operator by ID
    public OperatorDto getOperatorById(Long id) {
        logger.info("Entering getOperatorById id={}", id);
        try {
            Operator operator = operatorRepository.findById(id)
                    .orElseThrow(() -> new RuntimeException("Operator not found"));

            OperatorDto dto = mapToOperatorDto(operator);
            logger.info("getOperatorById returned operator id={}", id);
            return dto;
        } catch (Exception e) {
            logger.error("Error in getOperatorById id={}", id, e);
            throw e;
        }
    }

    // Get plan by ID
    public PlanDto getPlanById(Long id) {
        logger.info("Entering getPlanById id={}", id);
        try {
            Plan plan = planRepository.findById(id)
                    .orElseThrow(() -> new RuntimeException("Plan not found"));

            PlanDto dto = mapToPlanDto(plan);
            logger.info("getPlanById returned plan id={}", id);
            return dto;
        } catch (Exception e) {
            logger.error("Error in getPlanById id={}", id, e);
            throw e;
        }
    }

    // Convert Operator → DTO
    private OperatorDto mapToOperatorDto(Operator operator) {

        OperatorDto dto = new OperatorDto();

        dto.setId(operator.getId());
        dto.setName(operator.getName());
        dto.setType(operator.getType());
        dto.setCircle(operator.getCircle());

        if (operator.getPlans() != null) {
            List<PlanDto> planDtos = operator.getPlans()
                    .stream()
                    .map(this::mapToPlanDto)
                    .collect(Collectors.toList());

            dto.setPlans(planDtos);
        }

        return dto;
    }

    // Convert Plan → DTO
    private PlanDto mapToPlanDto(Plan plan) {

        PlanDto dto = new PlanDto();

        dto.setId(plan.getId());
        dto.setOperatorId(
                plan.getOperator() != null ? plan.getOperator().getId() : null
        );
        dto.setAmount(plan.getAmount());
        dto.setValidity(plan.getValidity());
        dto.setDescription(plan.getDescription());

        return dto;
    }

    // --- ADMINISTRATIVE OPERATIONS FOR OPERATOR ---

    public OperatorDto createOperator(OperatorDto operatorDto) {
        logger.info("Entering createOperator operator={}", operatorDto);
        try {
            Operator operator = new Operator();
            operator.setName(operatorDto.getName());
            operator.setType(operatorDto.getType());
            operator.setCircle(operatorDto.getCircle());
            
            Operator savedOperator = operatorRepository.save(operator);
            OperatorDto dto = mapToOperatorDto(savedOperator);
            logger.info("Operator created successfully id={}", dto.getId());
            return dto;
        } catch (Exception e) {
            logger.error("Error in createOperator", e);
            throw e;
        }
    }

    public OperatorDto updateOperator(Long id, OperatorDto operatorDto) {
        logger.info("Entering updateOperator id={} dto={}", id, operatorDto);
        try {
            Operator operator = operatorRepository.findById(id)
                    .orElseThrow(() -> new RuntimeException("Operator not found"));

            operator.setName(operatorDto.getName());
            operator.setType(operatorDto.getType());
            operator.setCircle(operatorDto.getCircle());

            Operator updatedOperator = operatorRepository.save(operator);
            OperatorDto dto = mapToOperatorDto(updatedOperator);
            logger.info("Operator updated successfully id={}", id);
            return dto;
        } catch (Exception e) {
            logger.error("Error in updateOperator id={}", id, e);
            throw e;
        }
    }

    public void deleteOperator(Long id) {
        logger.info("Entering deleteOperator id={}", id);
        try {
            Operator operator = operatorRepository.findById(id)
                    .orElseThrow(() -> new RuntimeException("Operator not found"));
            operatorRepository.delete(operator);
            logger.info("Operator deleted successfully id={}", id);
        } catch (Exception e) {
            logger.error("Error in deleteOperator id={}", id, e);
            throw e;
        }
    }

    // --- ADMINISTRATIVE OPERATIONS FOR PLAN ---

    public PlanDto createPlan(Long operatorId, PlanDto planDto) {
        logger.info("Entering createPlan operatorId={} plan={}", operatorId, planDto);
        try {
            Operator operator = operatorRepository.findById(operatorId)
                    .orElseThrow(() -> new RuntimeException("Operator not found"));

            Plan plan = new Plan();
            plan.setAmount(planDto.getAmount());
            plan.setValidity(planDto.getValidity());
            plan.setDescription(planDto.getDescription());
            plan.setOperator(operator);

            Plan savedPlan = planRepository.save(plan);
            PlanDto response = mapToPlanDto(savedPlan);
            logger.info("Plan created successfully id={}", response.getId());
            return response;
        } catch (Exception e) {
            logger.error("Error in createPlan operatorId={}", operatorId, e);
            throw e;
        }
    }

    public PlanDto updatePlan(Long planId, PlanDto planDto) {
        logger.info("Entering updatePlan planId={} plan={}", planId, planDto);
        try {
            Plan plan = planRepository.findById(planId)
                    .orElseThrow(() -> new RuntimeException("Plan not found"));

            plan.setAmount(planDto.getAmount());
            plan.setValidity(planDto.getValidity());
            plan.setDescription(planDto.getDescription());

            Plan updatedPlan = planRepository.save(plan);
            PlanDto response = mapToPlanDto(updatedPlan);
            logger.info("Plan updated successfully id={}", planId);
            return response;
        } catch (Exception e) {
            logger.error("Error in updatePlan planId={}", planId, e);
            throw e;
        }
    }

    public void deletePlan(Long planId) {
        logger.info("Entering deletePlan planId={}", planId);
        try {
            Plan plan = planRepository.findById(planId)
                    .orElseThrow(() -> new RuntimeException("Plan not found"));
            planRepository.delete(plan);
            logger.info("Plan deleted successfully id={}", planId);
        } catch (Exception e) {
            logger.error("Error in deletePlan planId={}", planId, e);
            throw e;
        }
    }
}