package com.microservice.product.infrastructure.web.dto;

import com.microservice.product.domain.model.InsuranceType;
import io.swagger.v3.oas.annotations.media.Schema;

import java.math.BigDecimal;
import java.time.LocalDateTime;

@Schema(name = "ProductResponse", description = "Producto de seguros")
public record ProductResponse(
        @Schema(description = "Identificador", example = "1") Long id,
        @Schema(description = "Código único", example = "VID-TERM-01") String code,
        @Schema(description = "Nombre comercial", example = "Seguro de Vida Temporal") String name,
        @Schema(description = "Aseguradora", example = "Aseguradora Andina") String insurer,
        @Schema(description = "Ramo del seguro", example = "VIDA") InsuranceType type,
        @Schema(description = "Descripción", example = "Cobertura por fallecimiento e invalidez total y permanente")
        String description,
        @Schema(description = "Prima mensual", example = "45.90") BigDecimal monthlyPremium,
        @Schema(description = "Suma asegurada", example = "100000.00") BigDecimal coverageAmount,
        @Schema(description = "Fecha de creación (UTC)", example = "2026-11-28T16:16:14") LocalDateTime createdAt,
        @Schema(description = "Fecha de última actualización (UTC)", example = "2026-11-28T16:16:14")
        LocalDateTime updatedAt,
        @Schema(description = "Versión para concurrencia optimista: envíala en la cabecera If-Match del PUT",
                example = "0")
        Long version) {
}
