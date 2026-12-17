package com.example.mvcbegines2withvalidation.model; // Объявление пакета

import jakarta.validation.constraints.*; // Импорт аннотаций валидации
import java.time.LocalDateTime; // Импорт LocalDateTime

public class Task { // Модель задачи
    Long id; // ID задачи

    @NotBlank(message = "Название задачи не может быть пустым") // Валидация: не может быть пустым
    @Size(max = 100, message = "Название задачи не может превышать 100 символов") // Валидация: максимальная длина
    String title; // Заголовок задачи

    @Size(max = 500, message = "Описание не может превышать 500 символов") // Валидация: максимальная длина
    String description; // Описание задачи

    Status status; // Статус задачи

    @Min(value = 1, message = "Приоритет должен быть не менее 1") // Валидация: минимальное значение
    @Max(value = 5, message = "Приоритет должен быть не более 5") // Валидация: максимальное значение
    int priority; // Приоритет задачи

    @FutureOrPresent(message = "Срок выполнения не может быть в прошлом") // Валидация: дата должна быть в будущем или настоящем
    LocalDateTime dueDate; // Срок выполнения

    public Task() { // Конструктор по умолчанию
    }

    public Task(String title, String description, Status status, int priority, LocalDateTime dueDate) { // Конструктор без ID
        this.title = title; // Инициализация поля
        this.description = description; // Инициализация поля
        this.status = status; // Инициализация поля
        this.priority = priority; // Инициализация поля
        this.dueDate = dueDate; // Инициализация поля
    }

    public Task(Long id, String title, String description, Status status, int priority, LocalDateTime dueDate) { // Конструктор с ID
        this.id = id; // Инициализация поля
        this.title = title; // Инициализация поля
        this.description = description; // Инициализация поля
        this.status = status; // Инициализация поля
        this.priority = priority; // Инициализация поля
        this.dueDate = dueDate; // Инициализация поля
    }

    public Long getId() { return id; } // Геттер
    public void setId(Long id) { this.id = id; } // Сеттер
    public String getTitle() { return title; } // Геттер
    public void setTitle(String title) { this.title = title; } // Сеттер
    public String getDescription() { return description; } // Геттер
    public void setDescription(String description) { this.description = description; } // Сеттер
    public Status getStatus() { return status; } // Геттер
    public void setStatus(Status status) { this.status = status; } // Сеттер
    public int getPriority() { return priority; } // Геттер
    public void setPriority(int priority) { this.priority = priority; } // Сеттер
    public LocalDateTime getDueDate() { return dueDate; } // Геттер
    public void setDueDate(LocalDateTime dueDate) { this.dueDate = dueDate; } // Сеттер
}