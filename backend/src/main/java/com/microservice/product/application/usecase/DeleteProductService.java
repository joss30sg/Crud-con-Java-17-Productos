package com.microservice.product.application.usecase;

import com.microservice.product.application.port.in.DeleteProductUseCase;
import com.microservice.product.domain.exception.ProductNotFoundException;
import com.microservice.product.domain.port.ProductRepositoryPort;
import reactor.core.publisher.Mono;

public class DeleteProductService implements DeleteProductUseCase {

    private final ProductRepositoryPort repository;

    public DeleteProductService(ProductRepositoryPort repository) {
        this.repository = repository;
    }

    @Override
    public Mono<Void> execute(Long id) {
        return repository.findById(id)
                .switchIfEmpty(Mono.error(() -> new ProductNotFoundException(id)))
                .flatMap(product -> repository.deleteById(product.id()));
    }
}
