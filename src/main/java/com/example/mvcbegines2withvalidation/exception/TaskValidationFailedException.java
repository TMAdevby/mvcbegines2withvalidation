package com.example.mvcbegines2withvalidation.exception; // Объявление пакета

public class TaskValidationFailedException extends RuntimeException { // Кастомное исключение для бизнес-валидации

    public TaskValidationFailedException(String message) { // Конструктор с сообщением
        super(message); // Передача в родительский класс
    }
}
