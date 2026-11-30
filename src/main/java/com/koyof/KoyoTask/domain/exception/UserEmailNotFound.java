package com.koyof.KoyoTask.domain.exception;

public class UserEmailNotFound extends RuntimeException {
    public UserEmailNotFound(String email) {
        super("Correo " + email + " no encontrado");
    }
}
