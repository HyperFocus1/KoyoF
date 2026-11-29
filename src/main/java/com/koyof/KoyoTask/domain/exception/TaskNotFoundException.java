package com.koyof.KoyoTask.domain.exception;
public class TaskNotFoundException extends ResourceNotFoundException {
    public TaskNotFoundException(Long id) { super("la tarea", id); }
}
