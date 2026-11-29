package com.microservice.product;

import com.microservice.product.application.dto.ProductCommand;
import com.microservice.product.domain.model.InsuranceType;
import com.microservice.product.domain.model.Product;

import java.math.BigDecimal;
import java.time.Clock;
import java.time.Instant;
import java.time.LocalDateTime;
import java.time.ZoneOffset;

public final class ProductFixtures {

    public static final Instant FIXED_INSTANT = Instant.parse("2026-01-01T10:00:00Z");
    public static final Clock FIXED_CLOCK = Clock.fixed(FIXED_INSTANT, ZoneOffset.UTC);
    public static final LocalDateTime NOW = LocalDateTime.ofInstant(FIXED_INSTANT, ZoneOffset.UTC);
    public static final LocalDateTime CREATED = NOW.minusDays(10);

    public static final String INSURER = "Aseguradora Andina";
    public static final BigDecimal PREMIUM = new BigDecimal("45.90");
    public static final BigDecimal COVERAGE = new BigDecimal("100000.00");

    private ProductFixtures() {
    }

    public static ProductCommand command(String code) {
        return new ProductCommand(code, "Seguro de Vida Temporal", INSURER, InsuranceType.VIDA,
                "Cobertura por fallecimiento e invalidez", PREMIUM, COVERAGE);
    }

    /** Producto guardado en su versión inicial (0). */
    public static Product product(Long id, String code, String name) {
        return product(id, code, name, 0L);
    }

    public static Product product(Long id, String code, String name, Long version) {
        return new Product(id, code, name, INSURER, InsuranceType.VIDA, "Descripción",
                PREMIUM, COVERAGE, CREATED, CREATED, version);
    }
}
