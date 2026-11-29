package com.microservice.product.infrastructure.web.mapper;

import com.microservice.product.application.dto.Page;
import com.microservice.product.application.dto.ProductCommand;
import com.microservice.product.domain.model.Product;
import com.microservice.product.infrastructure.web.dto.PageResponse;
import com.microservice.product.infrastructure.web.dto.ProductRequest;
import com.microservice.product.infrastructure.web.dto.ProductResponse;

public final class ProductWebMapper {

    private ProductWebMapper() {
    }

    public static ProductCommand toCommand(ProductRequest request) {
        return new ProductCommand(
                request.code(), request.name(), request.insurer(), request.type(),
                request.description(), request.monthlyPremium(), request.coverageAmount());
    }

    public static ProductResponse toResponse(Product product) {
        return new ProductResponse(
                product.id(), product.code(), product.name(), product.insurer(), product.type(),
                product.description(), product.monthlyPremium(), product.coverageAmount(),
                product.createdAt(), product.updatedAt(), product.version());
    }

    public static PageResponse<ProductResponse> toResponse(Page<Product> page) {
        Page<ProductResponse> mapped = page.map(ProductWebMapper::toResponse);
        return new PageResponse<>(mapped.content(), mapped.page(), mapped.size(),
                mapped.totalElements(), mapped.totalPages());
    }
}
