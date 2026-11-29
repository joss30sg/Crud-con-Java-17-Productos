package com.microservice.product.domain.model;

import com.microservice.product.domain.exception.InvalidProductException;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.Locale;
import java.util.Objects;
import java.util.Optional;

/**
 * Producto de seguros ofrecido por una aseguradora.
 * Entidad de dominio inmutable, sin dependencias de frameworks:
 * toda modificación devuelve una nueva instancia.
 *
 * @param code           código único del producto (p. ej. VID-TERM-01)
 * @param insurer        aseguradora que emite el producto
 * @param type           ramo del seguro
 * @param monthlyPremium prima mensual que paga el asegurado
 * @param coverageAmount suma asegurada (monto máximo de cobertura)
 * @param version        versión para control de concurrencia optimista ({@code null} si aún no se guardó)
 */
public record Product(
        Long id,
        String code,
        String name,
        String insurer,
        InsuranceType type,
        String description,
        BigDecimal monthlyPremium,
        BigDecimal coverageAmount,
        LocalDateTime createdAt,
        LocalDateTime updatedAt,
        Long version) {

    public Product {
        code = requireText(code, "code").toUpperCase(Locale.ROOT);
        name = requireText(name, "name");
        insurer = requireText(insurer, "insurer");
        type = Optional.ofNullable(type)
                .orElseThrow(() -> new InvalidProductException("El campo 'type' es obligatorio"));
        description = Optional.ofNullable(description).map(String::trim).orElse(null);
        monthlyPremium = requirePositive(monthlyPremium, "monthlyPremium");
        coverageAmount = requireGreaterThan(requirePositive(coverageAmount, "coverageAmount"), monthlyPremium);
    }

    public static Product create(String code, String name, String insurer, InsuranceType type,
                                 String description, BigDecimal monthlyPremium,
                                 BigDecimal coverageAmount, LocalDateTime now) {
        return new Product(null, code, name, insurer, type, description,
                monthlyPremium, coverageAmount, now, now, null);
    }

    /** Nueva versión del producto: conserva id, fecha de creación y versión (la incrementa la persistencia). */
    public Product update(String code, String name, String insurer, InsuranceType type,
                          String description, BigDecimal monthlyPremium,
                          BigDecimal coverageAmount, LocalDateTime now) {
        return new Product(id, code, name, insurer, type, description,
                monthlyPremium, coverageAmount, createdAt, now, version);
    }

    /** {@code true} si el cliente trabajó sobre la misma versión que está guardada. */
    public boolean hasVersion(long expectedVersion) {
        return Objects.equals(version, expectedVersion);
    }

    private static String requireText(String value, String field) {
        return Optional.ofNullable(value)
                .map(String::trim)
                .filter(text -> !text.isEmpty())
                .orElseThrow(() -> new InvalidProductException("El campo '" + field + "' es obligatorio"));
    }

    private static BigDecimal requireGreaterThan(BigDecimal coverage, BigDecimal premium) {
        return Optional.of(coverage)
                .filter(amount -> amount.compareTo(premium) > 0)
                .orElseThrow(() -> new InvalidProductException("La suma asegurada debe ser mayor que la prima mensual"));
    }

    private static BigDecimal requirePositive(BigDecimal value, String field) {
        return Optional.ofNullable(value)
                .filter(amount -> amount.signum() > 0)
                .orElseThrow(() -> new InvalidProductException("El campo '" + field + "' debe ser mayor que cero"));
    }
}
