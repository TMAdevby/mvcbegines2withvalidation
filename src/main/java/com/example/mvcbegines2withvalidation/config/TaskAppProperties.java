package com.example.mvcbegines2withvalidation.config; // Объявление пакета

import jakarta.validation.constraints.Max; // Импорт аннотации валидации максимального значения
import jakarta.validation.constraints.Min; // Импорт аннотации валидации минимального значения
import lombok.Data; // Импорт аннотации для генерации геттеров/сеттеров
import org.springframework.boot.context.properties.ConfigurationProperties; // Импорт аннотации для связывания с properties
import org.springframework.stereotype.Component; // Импорт аннотации компонента
import org.springframework.validation.annotation.Validated; // Импорт аннотации валидации

@Data // Генерирует геттеры и сеттеры (или сделай их вручную)
@Component // Делаем этот класс бином, чтобы Spring его видел
@Validated // Включаем валидацию ПОЛЕЙ этого класса при старте приложения!
@ConfigurationProperties(prefix = "app.task") // Spring возьмет все свойства, начинающиеся с "app.task"
public class TaskAppProperties {

    // В YAML это будет: app.task.strict-mode: true
    private boolean strictMode; // Поле для режима валидации

    // В YAML: app.task.min-title-length: 5
    @Min(value = 3, message = "Длина не может быть меньше 3") // Валидация минимального значения
    @Max(value = 20, message = "Длина не может быть больше 20") // Валидация максимального значения
    private int minTitleLength = 5; // Поле минимальной длины заголовка
}