package com.microservice.product.infrastructure.web.dto;

import com.microservice.product.domain.model.InsuranceType;
import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.Digits;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Size;

import java.math.BigDecimal;

@Schema(name = "ProductRequest", description = "Datos para crear o actualizar un producto de seguros")
public record ProductRequest(
        @Schema(description = "Código único (se guarda en mayúsculas)", example = "VID-TERM-01")
        @NotBlank(message = "es obligatorio")
        @Pattern(regexp = "^[A-Za-z0-9-]{3,30}$",
                message = "debe tener entre 3 y 30 caracteres alfanuméricos o guiones")
        String code,

        @Schema(description = "Nombre comercial del producto", example = "Seguro de Vida Temporal")
        @NotBlank(message = "es obligatorio")
        @Size(max = 100, message = "no debe superar 100 caracteres")
        String name,

        @Schema(description = "Aseguradora que emite el producto", example = "Aseguradora Andina")
        @NotBlank(message = "es obligatorio")
        @Size(max = 100, message = "no debe superar 100 caracteres")
        String insurer,

        @Schema(description = "Ramo del seguro", example = "VIDA")
        @NotNull(message = "es obligatorio (VIDA, SALUD, VEHICULAR, HOGAR, VIAJES, ACCIDENTES)")
        InsuranceType type,

        @Schema(description = "Descripción de la cobertura (opcional)",
                example = "Cobertura por fallecimiento e invalidez total y permanente")
        @Size(max = 255, message = "no debe superar 255 caracteres")
        String description,

        @Schema(description = "Prima mensual que paga el asegurado", example = "45.90")
        @NotNull(message = "es obligatorio")
        @DecimalMin(value = "0.01", message = "debe ser mayor que cero")
        @Digits(integer = 10, fraction = 2, message = "máximo 10 enteros y 2 decimales")
        BigDecimal monthlyPremium,

        @Schema(description = "Suma asegurada; debe ser mayor que la prima mensual", example = "100000.00")
        @NotNull(message = "es obligatorio")
        @DecimalMin(value = "0.01", message = "debe ser mayor que cero")
        @Digits(integer = 12, fraction = 2, message = "máximo 12 enteros y 2 decimales")
        BigDecimal coverageAmount) {
}
