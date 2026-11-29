package com.koyof.KoyoTask.domain.model;

import com.koyof.KoyoTask.domain.exception.DomainException;
import lombok.Builder;
import lombok.Getter;

@Getter
public class Project {
    public static final int MAX_TITLE = 15;
    public static final int MIN_DESCRIPTION = 8;
    public static final int MAX_DESCRIPTION = 400;
    private final Long id;
    private final Long userId;
    private String title;
    private String description;

    @Builder
    private Project(Long id, Long userId, String title, String description) {
        if (id != null && id <= 0) throw new DomainException("El ID del proyecto debe ser positivo");
        if (userId == null || userId <= 0) throw new DomainException("El usuario debe ser un ID positivo");
        this.id = id;
        this.userId = userId;
        edit(title, description);
    }

    public void edit(String title, String description) {
        if (title == null || title.isBlank()) throw new DomainException("El título es obligatorio");
        if (description == null || description.isBlank()) throw new DomainException("La descripción es obligatoria");
        String cleanTitle = title.trim();
        String cleanDescription = description.trim();
        if (cleanTitle.length() > MAX_TITLE) {
            throw new DomainException("El título no puede superar " + MAX_TITLE + " caracteres");
        }
        if (cleanDescription.length() < MIN_DESCRIPTION || cleanDescription.length() > MAX_DESCRIPTION) {
            throw new DomainException("La descripción debe tener entre " + MIN_DESCRIPTION + " y " + MAX_DESCRIPTION + " caracteres");
        }
        this.title = cleanTitle;
        this.description = cleanDescription;
    }
}
