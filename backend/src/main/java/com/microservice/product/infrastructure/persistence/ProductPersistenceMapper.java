package com.microservice.product.infrastructure.persistence;

import com.microservice.product.domain.model.Product;

final class ProductPersistenceMapper {

    private ProductPersistenceMapper() {
    }

    static ProductEntity toEntity(Product product) {
        return new ProductEntity(
                product.id(), product.code(), product.name(), product.insurer(), product.type(),
                product.description(), product.monthlyPremium(), product.coverageAmount(),
                product.createdAt(), product.updatedAt(), product.version());
    }

    static Product toDomain(ProductEntity entity) {
        return new Product(
                entity.id(), entity.code(), entity.name(), entity.insurer(), entity.type(),
                entity.description(), entity.monthlyPremium(), entity.coverageAmount(),
                entity.createdAt(), entity.updatedAt(), entity.version());
    }
}
