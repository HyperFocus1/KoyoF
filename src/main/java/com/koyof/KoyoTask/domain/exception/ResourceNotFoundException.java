package com.koyof.KoyoTask.domain.exception;
public class ResourceNotFoundException extends RuntimeException {
    public ResourceNotFoundException(String resource, Long id) {
        super("No se encontró " + resource + " con ID: " + id);
    }
}
