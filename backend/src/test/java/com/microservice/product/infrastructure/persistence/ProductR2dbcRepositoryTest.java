package com.microservice.product.infrastructure.persistence;

import com.microservice.product.domain.model.InsuranceType;
import com.microservice.product.infrastructure.config.R2dbcConfiguration;
import io.r2dbc.spi.ConnectionFactory;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.data.r2dbc.DataR2dbcTest;
import org.springframework.boot.test.context.TestConfiguration;
import org.springframework.context.annotation.Bean;
import org.springframework.core.io.ClassPathResource;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.dao.OptimisticLockingFailureException;
import org.springframework.r2dbc.connection.init.ConnectionFactoryInitializer;
import reactor.core.publisher.Flux;
import reactor.test.StepVerifier;

import java.math.BigDecimal;
import java.time.LocalDateTime;

import static org.assertj.core.api.Assertions.assertThat;

/**
 * Repositorio R2DBC contra H2 real: valida las consultas derivadas y que las restricciones
 * del schema.sql (UNIQUE y CHECK) protegen los datos aunque se salte la capa de dominio.
 */
@DataR2dbcTest
class ProductR2dbcRepositoryTest {

    /** Reutiliza el inicializador de producción para crear la tabla desde schema.sql. */
    @TestConfiguration
    static class SchemaConfig {
        @Bean
        ConnectionFactoryInitializer databaseInitializer(ConnectionFactory connectionFactory) {
            return new R2dbcConfiguration().databaseInitializer(connectionFactory, new ClassPathResource("schema.sql"));
        }
    }

    @Autowired
    private ProductR2dbcRepository repository;

    private static final LocalDateTime NOW = LocalDateTime.of(2026, 1, 1, 10, 0);

    private static ProductEntity entity(String code, String premium, String coverage) {
        return named(code, "Vida Temporal", premium, coverage);
    }

    private static ProductEntity named(String code, String name, String premium, String coverage) {
        return new ProductEntity(null, code, name, "Aseguradora Andina", InsuranceType.VIDA,
                "Descripción", new BigDecimal(premium), new BigDecimal(coverage), NOW, NOW, null);
    }

    private static ProductEntity withName(ProductEntity entity, String name) {
        return new ProductEntity(entity.id(), entity.code(), name, entity.insurer(), entity.type(),
                entity.description(), entity.monthlyPremium(), entity.coverageAmount(),
                entity.createdAt(), entity.updatedAt(), entity.version());
    }

    @Test
    void findPageOrdersByNameIgnoringCaseAndPaginatesInTheDatabase() {
        Flux<ProductEntity> inserts = Flux.just(
                        named("C-1", "vida", "10", "1000"), named("C-2", "Accidentes", "10", "1000"),
                        named("C-3", "Hogar", "10", "1000"), named("C-4", "salud", "10", "1000"))
                .concatMap(repository::save);

        StepVerifier.create(inserts.thenMany(repository.findPage(0, 2)).map(ProductEntity::name))
                .expectNext("Accidentes", "Hogar")
                .verifyComplete();
        StepVerifier.create(repository.findPage(2, 2).map(ProductEntity::name))
                .expectNext("salud", "vida")
                .verifyComplete();
        StepVerifier.create(repository.count()).expectNext(4L).verifyComplete();
    }

    @Test
    void findAllOrderedStreamsEveryRowByNameIgnoringCase() {
        Flux<ProductEntity> inserts = Flux.just(
                        named("D-1", "vida", "10", "1000"), named("D-2", "Accidentes", "10", "1000"),
                        named("D-3", "salud", "10", "1000"))
                .concatMap(repository::save);

        StepVerifier.create(inserts.thenMany(repository.findAllOrdered()).map(ProductEntity::name))
                .expectNext("Accidentes", "salud", "vida")
                .verifyComplete();
    }

    @Test
    void insertStartsAtVersionZeroAndEachUpdateIncrementsIt() {
        StepVerifier.create(repository.save(entity("VER-01", "10.00", "1000.00"))
                        .flatMap(saved -> {
                            assertThat(saved.version()).isZero();
                            return repository.save(withName(saved, "Vida v2"));
                        }))
                .assertNext(updated -> assertThat(updated.version()).isEqualTo(1L))
                .verifyComplete();
    }

    @Test
    void optimisticLockRejectsUpdateWithStaleVersion() {
        StepVerifier.create(repository.save(entity("VER-02", "10.00", "1000.00"))
                        .flatMap(original -> repository.save(withName(original, "Cambio de A"))
                                .then(repository.save(withName(original, "Cambio de B con versión vieja")))))
                .expectError(OptimisticLockingFailureException.class)
                .verify();
    }

    @BeforeEach
    void cleanTable() {
        StepVerifier.create(repository.deleteAll()).verifyComplete();
    }

    @Test
    void savesAndFindsByCode() {
        StepVerifier.create(repository.save(entity("VID-01", "45.90", "100000.00"))
                        .then(repository.findByCode("VID-01")))
                .assertNext(found -> {
                    assertThat(found.id()).isNotNull();
                    assertThat(found.type()).isEqualTo(InsuranceType.VIDA);
                    assertThat(found.monthlyPremium()).isEqualByComparingTo("45.90");
                    assertThat(found.coverageAmount()).isEqualByComparingTo("100000.00");
                })
                .verifyComplete();
    }

    @Test
    void existsByCodeReflectsStoredData() {
        StepVerifier.create(repository.existsByCode("VID-01")).expectNext(false).verifyComplete();

        StepVerifier.create(repository.save(entity("VID-01", "45.90", "100000.00"))
                        .then(repository.existsByCode("VID-01")))
                .expectNext(true)
                .verifyComplete();
    }

    @Test
    void uniqueConstraintRejectsDuplicateCode() {
        StepVerifier.create(repository.save(entity("VID-01", "45.90", "100000.00"))
                        .then(repository.save(entity("VID-01", "10.00", "5000.00"))))
                .expectError(DataIntegrityViolationException.class)
                .verify();
    }

    @Test
    void checkConstraintRejectsCoverageNotGreaterThanPremium() {
        StepVerifier.create(repository.save(entity("VID-02", "500.00", "100.00")))
                .expectError(DataIntegrityViolationException.class)
                .verify();
    }
}
