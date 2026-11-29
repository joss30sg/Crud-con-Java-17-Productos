package com.microservice.product.infrastructure.persistence;

import com.microservice.product.domain.model.InsuranceType;
import org.springframework.data.annotation.Id;
import org.springframework.data.annotation.Version;
import org.springframework.data.relational.core.mapping.Column;
import org.springframework.data.relational.core.mapping.Table;

import java.math.BigDecimal;
import java.time.LocalDateTime;

/**
 * Modelo de persistencia (tabla INSURANCE_PRODUCTS). Se mantiene separado del modelo de dominio
 * para que el dominio no dependa de anotaciones de Spring Data.
 * <p>
 * {@code @Version}: Spring Data R2DBC hace {@code UPDATE ... WHERE id = ? AND version = ?} e incrementa la versión;
 * si otra operación la cambió antes, lanza {@code OptimisticLockingFailureException} (bloqueo optimista).
 */
@Table("insurance_products")
public record ProductEntity(
        @Id Long id,
        @Column("code") String code,
        @Column("name") String name,
        @Column("insurer") String insurer,
        @Column("insurance_type") InsuranceType type,
        @Column("description") String description,
        @Column("monthly_premium") BigDecimal monthlyPremium,
        @Column("coverage_amount") BigDecimal coverageAmount,
        @Column("created_at") LocalDateTime createdAt,
        @Column("updated_at") LocalDateTime updatedAt,
        @Version @Column("version") Long version) {
}
