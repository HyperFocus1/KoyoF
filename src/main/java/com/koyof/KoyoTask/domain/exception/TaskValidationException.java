package com.koyof.KoyoTask.domain.exception;

import java.util.Map;

public final class TaskValidationException extends IllegalArgumentException {
    private final Map<String, String> errors;

    public TaskValidationException(Map<String, String> errors) {
        super("Revisa los campos enviados");
        this.errors = Map.copyOf(errors);
    }

    public Map<String, String> getErrors() {
        return errors;
    }
}
