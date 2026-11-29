package com.microservice.product.domain.exception;

public class DuplicateProductCodeException extends DomainException {

    public DuplicateProductCodeException(String code) {
        super("Ya existe un producto de seguros con el código " + code);
    }
}
