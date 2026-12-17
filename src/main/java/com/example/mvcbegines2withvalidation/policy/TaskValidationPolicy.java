package com.example.mvcbegines2withvalidation.policy; // Объявление пакета

import com.example.mvcbegines2withvalidation.model.Task; // Импорт модели задачи

public interface TaskValidationPolicy { // Интерфейс политики валидации
    void validate(Task task); // Метод валидации задачи
}