package com.microservice.product.application.dto;

import com.microservice.product.domain.model.InsuranceType;

import java.math.BigDecimal;

/**
 * Datos de entrada de los casos de uso de creación y actualización.
 */
public record ProductCommand(
        String code,
        String name,
        String insurer,
        InsuranceType type,
        String description,
        BigDecimal monthlyPremium,
        BigDecimal coverageAmount) {
}
