package com.microservice.product.domain.model;

import com.microservice.product.domain.exception.InvalidProductException;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.NullAndEmptySource;
import org.junit.jupiter.params.provider.ValueSource;

import java.math.BigDecimal;
import java.time.LocalDateTime;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

class ProductTest {

    private static final LocalDateTime NOW = LocalDateTime.of(2026, 1, 1, 10, 0);
    private static final BigDecimal PREMIUM = new BigDecimal("45.90");
    private static final BigDecimal COVERAGE = new BigDecimal("100000.00");

    private static Product create(String name, String insurer, InsuranceType type,
                                  BigDecimal premium, BigDecimal coverage) {
        return Product.create("VID-01", name, insurer, type, null, premium, coverage, NOW);
    }

    @Test
    @DisplayName("create normaliza el código y asigna las fechas")
    void createNormalizesData() {
        Product product = Product.create(" vid-01 ", "  Vida Temporal ", " Aseguradora Andina ",
                InsuranceType.VIDA, " Fallecimiento ", PREMIUM, COVERAGE, NOW);

        assertThat(product.id()).isNull();
        assertThat(product.code()).isEqualTo("VID-01");
        assertThat(product.name()).isEqualTo("Vida Temporal");
        assertThat(product.insurer()).isEqualTo("Aseguradora Andina");
        assertThat(product.description()).isEqualTo("Fallecimiento");
        assertThat(product.createdAt()).isEqualTo(NOW);
        assertThat(product.updatedAt()).isEqualTo(NOW);
    }

    @Test
    @DisplayName("update conserva id, fecha de creación y versión, y no muta el original")
    void updateKeepsIdentity() {
        Product original = new Product(5L, "VID-01", "Vida", "Andina", InsuranceType.VIDA, null,
                PREMIUM, COVERAGE, NOW, NOW, 3L);
        LocalDateTime later = NOW.plusDays(1);

        Product updated = original.update("SAL-02", "Salud Plus", "Pacífico", InsuranceType.SALUD,
                "Ambulatorio", new BigDecimal("120.00"), new BigDecimal("500000.00"), later);

        assertThat(updated.id()).isEqualTo(5L);
        assertThat(updated.createdAt()).isEqualTo(NOW);
        assertThat(updated.updatedAt()).isEqualTo(later);
        assertThat(updated.type()).isEqualTo(InsuranceType.SALUD);
        assertThat(updated.version()).isEqualTo(3L);
        assertThat(original.name()).isEqualTo("Vida");
    }

    @Test
    @DisplayName("un producto nuevo no tiene versión hasta que se guarda")
    void newProductHasNoVersion() {
        assertThat(create("Vida", "Andina", InsuranceType.VIDA, PREMIUM, COVERAGE).version()).isNull();
    }

    @Test
    @DisplayName("hasVersion compara la versión guardada con la que envió el cliente")
    void hasVersionComparesExpectedVersion() {
        Product stored = new Product(1L, "VID-01", "Vida", "Andina", InsuranceType.VIDA, null,
                PREMIUM, COVERAGE, NOW, NOW, 2L);

        assertThat(stored.hasVersion(2L)).isTrue();
        assertThat(stored.hasVersion(1L)).isFalse();
        assertThat(create("Vida", "Andina", InsuranceType.VIDA, PREMIUM, COVERAGE).hasVersion(0L)).isFalse();
    }

    @ParameterizedTest
    @NullAndEmptySource
    @ValueSource(strings = "   ")
    void rejectsBlankName(String name) {
        assertThatThrownBy(() -> create(name, "Andina", InsuranceType.VIDA, PREMIUM, COVERAGE))
                .isInstanceOf(InvalidProductException.class)
                .hasMessageContaining("name");
    }

    @Test
    void rejectsBlankInsurer() {
        assertThatThrownBy(() -> create("Vida", " ", InsuranceType.VIDA, PREMIUM, COVERAGE))
                .isInstanceOf(InvalidProductException.class)
                .hasMessageContaining("insurer");
    }

    @Test
    void rejectsMissingType() {
        assertThatThrownBy(() -> create("Vida", "Andina", null, PREMIUM, COVERAGE))
                .isInstanceOf(InvalidProductException.class)
                .hasMessageContaining("type");
    }

    @ParameterizedTest
    @ValueSource(strings = {"0", "-1.00"})
    void rejectsNonPositivePremium(String premium) {
        assertThatThrownBy(() -> create("Vida", "Andina", InsuranceType.VIDA, new BigDecimal(premium), COVERAGE))
                .isInstanceOf(InvalidProductException.class)
                .hasMessageContaining("monthlyPremium");
    }

    @Test
    void rejectsNullCoverage() {
        assertThatThrownBy(() -> create("Vida", "Andina", InsuranceType.VIDA, PREMIUM, null))
                .isInstanceOf(InvalidProductException.class)
                .hasMessageContaining("coverageAmount");
    }

    @ParameterizedTest
    @ValueSource(strings = {"45.90", "10.00"})
    @DisplayName("la suma asegurada debe superar la prima mensual")
    void rejectsCoverageNotGreaterThanPremium(String coverage) {
        assertThatThrownBy(() -> create("Vida", "Andina", InsuranceType.VIDA, PREMIUM, new BigDecimal(coverage)))
                .isInstanceOf(InvalidProductException.class)
                .hasMessageContaining("suma asegurada");
    }
}
