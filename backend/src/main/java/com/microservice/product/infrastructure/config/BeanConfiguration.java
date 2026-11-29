package com.microservice.product.infrastructure.config;

import com.microservice.product.application.port.in.CreateProductUseCase;
import com.microservice.product.application.port.in.DeleteProductUseCase;
import com.microservice.product.application.port.in.GetProductUseCase;
import com.microservice.product.application.port.in.ListAllProductsUseCase;
import com.microservice.product.application.port.in.ListProductsUseCase;
import com.microservice.product.application.port.in.UpdateProductUseCase;
import com.microservice.product.application.usecase.CreateProductService;
import com.microservice.product.application.usecase.DeleteProductService;
import com.microservice.product.application.usecase.GetProductService;
import com.microservice.product.application.usecase.ListAllProductsService;
import com.microservice.product.application.usecase.ListProductsService;
import com.microservice.product.application.usecase.UpdateProductService;
import com.microservice.product.domain.port.ProductRepositoryPort;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

import java.time.Clock;

/**
 * Registra los casos de uso como beans. Así la capa de aplicación queda libre
 * de anotaciones de Spring y depende solo de abstracciones (puertos).
 */
@Configuration
public class BeanConfiguration {

    @Bean
    public Clock clock() {
        return Clock.systemUTC();
    }

    @Bean
    public CreateProductUseCase createProductUseCase(ProductRepositoryPort repository, Clock clock) {
        return new CreateProductService(repository, clock);
    }

    @Bean
    public ListProductsUseCase listProductsUseCase(ProductRepositoryPort repository) {
        return new ListProductsService(repository);
    }

    @Bean
    public ListAllProductsUseCase listAllProductsUseCase(ProductRepositoryPort repository) {
        return new ListAllProductsService(repository);
    }

    @Bean
    public GetProductUseCase getProductUseCase(ProductRepositoryPort repository) {
        return new GetProductService(repository);
    }

    @Bean
    public UpdateProductUseCase updateProductUseCase(ProductRepositoryPort repository, Clock clock) {
        return new UpdateProductService(repository, clock);
    }

    @Bean
    public DeleteProductUseCase deleteProductUseCase(ProductRepositoryPort repository) {
        return new DeleteProductService(repository);
    }
}
