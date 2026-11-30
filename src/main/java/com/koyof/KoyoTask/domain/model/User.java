package com.koyof.KoyoTask.domain.model;

import lombok.Builder;
import lombok.Getter;
import java.util.Locale;

@Getter
public class User {
    public static final int MAX_EMAIL = 255;
    public static final int MAX_NAME = 100;
    private final Long id;
    private final String email;
    private String name;
    private String lastName;
    private String password;

    // Perfil del usuario; las credenciales se incorporarán con autenticación.
    @Builder
    private User(Long id, String email, String name, String lastName, String password) {
        if (id != null && id <= 0) throw new IllegalArgumentException("El ID del usuario debe ser positivo");
        if (email == null || email.isBlank()) throw new IllegalArgumentException("El correo es obligatorio");
        String cleanEmail = email.trim().toLowerCase(Locale.ROOT);
        if (cleanEmail.length() > MAX_EMAIL || !cleanEmail.matches("[^@\\s]+@[^@\\s]+\\.[^@\\s]+")) {
            throw new IllegalArgumentException("El correo no es válido");
        }
        this.id = id;
        this.email = cleanEmail;
        this.password = password;
        rename(name, lastName);
    }

    public void rename(String name, String lastName) {
        if (name == null || name.isBlank()) throw new IllegalArgumentException("El nombre es obligatorio");
        if (lastName == null || lastName.isBlank()) throw new IllegalArgumentException("El apellido es obligatorio");
        String cleanName = name.trim();
        String cleanLastName = lastName.trim();
        if (cleanName.length() > MAX_NAME || cleanLastName.length() > MAX_NAME) {
            throw new IllegalArgumentException("El nombre y el apellido no pueden superar " + MAX_NAME + " caracteres");
        }
        this.name = cleanName;
        this.lastName = cleanLastName;
    }
}
