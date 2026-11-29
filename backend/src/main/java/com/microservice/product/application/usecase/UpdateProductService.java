package com.microservice.product.application.usecase;

import com.microservice.product.application.dto.ProductCommand;
import com.microservice.product.application.port.in.UpdateProductUseCase;
import com.microservice.product.domain.exception.DuplicateProductCodeException;
import com.microservice.product.domain.exception.ProductNotFoundException;
import com.microservice.product.domain.exception.ProductVersionConflictException;
import com.microservice.product.domain.model.Product;
import com.microservice.product.domain.port.ProductRepositoryPort;
import reactor.core.publisher.Mono;

import java.time.Clock;
import java.time.LocalDateTime;

/**
 * Actualiza un producto con control de concurrencia optimista:
 * <ol>
 *   <li>el producto debe existir (404);</li>
 *   <li>la versión enviada por el cliente debe ser la actual (412), así nadie pisa cambios ajenos;</li>
 *   <li>el nuevo código no puede pertenecer a otro producto (409);</li>
 *   <li>al guardar, la base vuelve a comprobar la versión ({@code @Version}) para cubrir carreras.</li>
 * </ol>
 */
public class UpdateProductService implements UpdateProductUseCase {

    private final ProductRepositoryPort repository;
    private final Clock clock;

    public UpdateProductService(ProductRepositoryPort repository, Clock clock) {
        this.repository = repository;
        this.clock = clock;
    }

    @Override
    public Mono<Product> execute(Long id, long expectedVersion, ProductCommand command) {
        return repository.findById(id)
                .switchIfEmpty(Mono.error(() -> new ProductNotFoundException(id)))
                .filter(existing -> existing.hasVersion(expectedVersion))
                .switchIfEmpty(Mono.error(() -> new ProductVersionConflictException(id, expectedVersion)))
                .map(existing -> existing.update(
                        command.code(), command.name(), command.insurer(), command.type(),
                        command.description(), command.monthlyPremium(), command.coverageAmount(),
                        LocalDateTime.now(clock)))
                .flatMap(updated -> ensureCodeAvailable(updated.code(), id).thenReturn(updated))
                .flatMap(repository::save);
    }

    /** Falla si el código ya pertenece a otro producto distinto del que se actualiza. */
    private Mono<Void> ensureCodeAvailable(String code, Long id) {
        return repository.findByCode(code)
                .filter(other -> !other.id().equals(id))
                .flatMap(other -> Mono.<Product>error(new DuplicateProductCodeException(code)))
                .then();
    }
}
