package com.carrental.exception;

/**
 * Wyjątek rzucany gdy zasób nie zostanie znaleziony.
 * Autor: Adam
 */
public class ResourceNotFoundException extends RuntimeException {
    public ResourceNotFoundException(String message) {
        super(message);
    }
}