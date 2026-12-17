package com.example.mvcbegines2withvalidation.config; // Объявление пакета

import com.example.mvcbegines2withvalidation.exception.TaskValidationFailedException; // Импорт кастомного исключения
import com.example.mvcbegines2withvalidation.model.Task; // Импорт модели задачи
import com.example.mvcbegines2withvalidation.policy.TaskValidationPolicy; // Импорт интерфейса политики
import lombok.extern.slf4j.Slf4j; // Импорт аннотации @Slf4j
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty; // Импорт аннотации условного создания бина
import org.springframework.context.annotation.Bean; // Импорт аннотации бина
import org.springframework.context.annotation.Configuration; // Импорт аннотации конфигурации

@Slf4j // Генерирует логгер для этого класса конфигурации
@Configuration // Указывает Spring, что этот класс содержит определения бинов
public class TaskPolicyConfig {

    // БИН 1: Мягкая политика.
    // Создастся, ТОЛЬКО если в YAML app.task.strict-mode = false
    // ИЛИ если этой настройки в YAML вообще нет (matchIfMissing = true)
    @Bean // Объявляет метод как источник бина для контекста Spring
    @ConditionalOnProperty(name = "app.task.strict-mode", havingValue = "false", matchIfMissing = true) // Условие: создать, если false или настройка отсутствует
    public TaskValidationPolicy lenientPolicy() { // Метод создания мягкой политики
        log.debug("Создание бина мягкой политики валидации (lenientPolicy)"); // DEBUG: Техническая деталь создания бина
        return new TaskValidationPolicy() { // Возврат анонимной реализации интерфейса
            @Override // Указание, что метод переопределяет интерфейс
            public void validate(Task task) { // Метод валидации
                // DEBUG: Техническая деталь. Используем {}, чтобы избежать конкатенации строк и нагрузки на GC, если DEBUG выключен
                log.debug("[DEV] Мягкая проверка: задача '{}' пропущена без строгих ограничений.", task.getTitle());
            }
        };
    }

    // БИН 2: Строгая политика.
    // Создастся, ТОЛЬКО если в YAML app.task.strict-mode = true
    @Bean // Объявляет метод как источник бина
    @ConditionalOnProperty(name = "app.task.strict-mode", havingValue = "true") // Условие: создать только если строго true
    public TaskValidationPolicy strictPolicy(TaskAppProperties properties) { // Метод создания строгой политики, внедряем свойства
        log.debug("Создание бина строгой политики валидации (strictPolicy) с minTitleLength={}", properties.getMinTitleLength()); // DEBUG: Техническая деталь
        return new TaskValidationPolicy() { // Возврат анонимной реализации
            @Override // Переопределение метода
            public void validate(Task task) { // Метод валидации
                if (task.getTitle() != null && task.getTitle().length() < properties.getMinTitleLength()) { // Проверка условия длины
                    // WARN: Нештатная ситуация, но мы ее перехватываем и бросаем управляемое исключение. {} для параметризации.
                    log.warn("Попытка создать задачу с названием короче минимального ({}): '{}'", properties.getMinTitleLength(), task.getTitle());
                    throw new TaskValidationFailedException( // Бросаем исключение
                            "В строгом режиме название должно быть минимум " + properties.getMinTitleLength() + " символов!" // Текст исключения
                    );
                }
                // DEBUG: Успешное прохождение строгой проверки (техническая деталь)
                log.debug("[PROD] Строгая проверка пройдена для задачи: '{}'", task.getTitle());
            }
        };
    }
}