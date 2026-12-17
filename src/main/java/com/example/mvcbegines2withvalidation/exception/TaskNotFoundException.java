package com.example.mvcbegines2withvalidation.exception; // Объявление пакета

public class TaskNotFoundException extends RuntimeException { // Кастомное исключение для случая "Задача не найдена"

    public TaskNotFoundException() { // Конструктор по умолчанию
    }

    public TaskNotFoundException(String id) { // Конструктор с параметром ID
        super("Task number " + id + " is not found"); // Сообщение об ошибке
    }

    public TaskNotFoundException(String message, Throwable cause) { // Конструктор с сообщением и причиной
        super(message, cause); // Передача в родительский класс
    }

    public TaskNotFoundException(Throwable cause) { // Конструктор с причиной
        super(cause); // Передача в родительский класс
    }
}
