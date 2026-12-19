package com.example.mvcbegines2withvalidation.exception; // Объявление пакета

import lombok.extern.slf4j.Slf4j; // Импорт @Slf4j
import org.springframework.http.HttpStatus; // Импорт HttpStatus
import org.springframework.http.ResponseEntity; // Импорт ResponseEntity
import org.springframework.validation.FieldError; // Импорт FieldError
import org.springframework.web.bind.MethodArgumentNotValidException; // Импорт исключения валидации
import org.springframework.web.bind.annotation.ExceptionHandler; // Импорт аннотации обработчика
import org.springframework.web.bind.annotation.RestControllerAdvice; // Импорт аннотации советника для REST
import org.springframework.web.servlet.resource.NoResourceFoundException;

import java.util.HashMap; // Импорт HashMap
import java.util.Map; // Импорт Map

@Slf4j // Генерирует логгер
@RestControllerAdvice // Указывает Spring, что этот класс перехватывает исключения для всех @RestController
public class GlobalExceptionHandler {

    @ExceptionHandler(TaskNotFoundException.class) // Перехватывает TaskNotFoundException
    public ResponseEntity<String> handleTaskNotFoundException(TaskNotFoundException ex) { // Метод обработки
        log.warn("Задача не найдена: {}", ex.getMessage()); // WARN: Клиентская ошибка (404), не является крашем системы, но достойна внимания
        return ResponseEntity.status(HttpStatus.NOT_FOUND).body(ex.getMessage()); // Возврат 404
    }

    @ExceptionHandler(IllegalArgumentException.class) // Перехватывает IllegalArgumentException
    public ResponseEntity<String> handleIllegalArgumentException(IllegalArgumentException ex) { // Метод обработки
        log.warn("Некорректные аргументы от клиента: {}", ex.getMessage()); // WARN: Клиент передал плохие данные (например, неверный статус)
        return ResponseEntity.status(HttpStatus.BAD_REQUEST).body(ex.getMessage()); // Возврат 400
    }

    @ExceptionHandler(MethodArgumentNotValidException.class) // Перехватывает ошибки валидации @Valid
    public ResponseEntity<Map<String, String>> handleValidationExceptions(MethodArgumentNotValidException ex) { // Метод обработки
        log.warn("Ошибка валидации данных запроса. Поля с ошибками будут возвращены клиенту."); // WARN: Клиентская ошибка валидации
        Map<String, String> errors = new HashMap<>(); // Создание карты для ошибок
        ex.getBindingResult().getAllErrors().forEach((error) -> { // Перебор всех ошибок валидации
            String fieldName = ((FieldError) error).getField(); // Получение имени поля
            String errorMessage = error.getDefaultMessage(); // Получение сообщения об ошибке
            errors.put(fieldName, errorMessage); // Добавление в карту
        });
        return ResponseEntity.status(HttpStatus.BAD_REQUEST).body(errors); // Возврат 400 с картой ошибок
    }

    @ExceptionHandler(TaskValidationFailedException.class) // Перехватывает наше кастомное исключение бизнес-логики
    public ResponseEntity<String> handleTaskValidationFailedException(TaskValidationFailedException ex) { // Метод обработки
        log.warn("Нарушение бизнес-правил валидации: {}", ex.getMessage()); // WARN: Бизнес-ограничение сработало (например, строгий режим)
        return ResponseEntity.status(HttpStatus.BAD_REQUEST).body(ex.getMessage()); // Возврат 400
    }

    @ExceptionHandler(Exception.class) // Перехватывает ВСЕ остальные, непредвиденные исключения (Catch-all)
    public ResponseEntity<String> handleGeneralException(Exception ex) { // Метод обработки
        // ERROR: Критический сбой. ОБЯЗАТЕЛЬНО передаем 'ex' последним аргументом, чтобы Logback записал полный Stack Trace!
        // Не используем конкатенацию, используем параметризацию {}
        log.error("Непредвиденная внутренняя ошибка сервера: {}", ex.getMessage(), ex);
        return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).body("Произошла внутренняя ошибка сервера"); // Возврат 500, не раскрывая деталей клиенту
    }
    @ExceptionHandler(NoResourceFoundException.class)
    public ResponseEntity<String> handleNoResourceFoundException(NoResourceFoundException ex) {
        // Логируем как DEBUG, потому что это не критичная ошибка, а просто запрос несуществующего файла
        // И мы НЕ передаем 'ex' последним аргументом, чтобы не засорять лог стек-трейсом на 30 строк
        log.debug("Запрошен несуществующий статический ресурс: {}", ex.getResourcePath());

        return ResponseEntity.status(HttpStatus.NOT_FOUND).body("Ресурс не найден");
    }
}