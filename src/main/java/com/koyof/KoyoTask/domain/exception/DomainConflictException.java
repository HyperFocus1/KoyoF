package com.koyof.KoyoTask.domain.exception;
public class DomainConflictException extends RuntimeException {
    public DomainConflictException(String message) { super(message); }
}
