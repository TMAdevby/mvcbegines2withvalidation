package com.example.mvcbegines2withvalidation.controller; // Объявление пакета

import com.example.mvcbegines2withvalidation.model.Status; // Импорт enum статуса
import com.example.mvcbegines2withvalidation.model.Task; // Импорт модели задачи
import com.example.mvcbegines2withvalidation.service.TaskService; // Импорт сервиса
import jakarta.validation.Valid; // Импорт аннотации валидации
import lombok.extern.slf4j.Slf4j; // Импорт @Slf4j
import org.springframework.http.ResponseEntity; // Импорт ResponseEntity
import org.springframework.web.bind.annotation.*; // Импорт веб-аннотаций
import java.util.List; // Импорт List
import java.util.Map; // Импорт Map

@Slf4j // Генерирует логгер
@RestController // Указывает, что это контроллер, возвращающий данные (обычно JSON)
@RequestMapping("/api/tasks") // Базовый URL для всех методов этого контроллера
public class TaskController {

    private final TaskService taskService; // Зависимость от сервиса

    public TaskController(TaskService taskService) { // Конструктор для внедрения зависимостей
        this.taskService = taskService; // Инициализация поля
    }

    @GetMapping // Обработка GET запросов
    public ResponseEntity<List<Task>> getAllTasks() { // Метод получения всех задач
        log.debug("Получен GET запрос на /api/tasks"); // DEBUG: Техническая деталь входящего запроса
        return ResponseEntity.ok(taskService.getAllTasks()); // Возврат 200 OK с данными
    }

    @GetMapping("/{id}") // Обработка GET запросов с переменной в пути
    public ResponseEntity<Task> getTaskById(@PathVariable Long id) { // Метод получения задачи по ID
        log.debug("Получен GET запрос на /api/tasks/{}", id); // DEBUG: Лог с параметром пути
        return ResponseEntity.ok(taskService.getTaskById(id)); // Возврат 200 OK (или 404 через GlobalExceptionHandler)
    }

    @GetMapping("/status/{status}") // Обработка GET запросов по статусу
    public ResponseEntity<List<Task>> getTasksByStatus(@PathVariable String status) { // Метод фильтрации
        log.debug("Получен GET запрос на /api/tasks/status/{}", status); // DEBUG: Лог с параметром пути
        return ResponseEntity.ok(taskService.getTasksByStatus(status)); // Возврат 200 OK (или 400 через GlobalExceptionHandler)
    }

    @PostMapping // Обработка POST запросов
    public ResponseEntity<Task> createTask(@Valid @RequestBody Task task) { // Метод создания (@Valid запускает валидацию полей)
        log.info("Получен POST запрос на создание задачи: '{}'", task.getTitle()); // INFO: Ключевое бизнес-событие
        return ResponseEntity.status(201).body(taskService.createTask(task)); // Возврат 201 Created
    }

    @PutMapping("/{id}") // Обработка PUT запросов
    public ResponseEntity<Task> updateTask(@PathVariable Long id, @Valid @RequestBody Task taskDetails) { // Метод обновления
        log.info("Получен PUT запрос на обновление задачи с ID: {}", id); // INFO: Ключевое бизнес-событие
        return ResponseEntity.ok(taskService.updateTask(id, taskDetails)); // Возврат 200 OK
    }

    @DeleteMapping("/{id}") // Обработка DELETE запросов
    public ResponseEntity<Void> deleteTask(@PathVariable Long id) { // Метод удаления
        log.info("Получен DELETE запрос на удаление задачи с ID: {}", id); // INFO: Ключевое бизнес-событие
        taskService.deleteTask(id); // Вызов сервиса
        return ResponseEntity.noContent().build(); // Возврат 204 No Content
    }

    @GetMapping("/statistics") // Обработка GET запросов статистики
    public ResponseEntity<Map<String, Long>> getTaskStatistics() { // Метод статистики
        log.debug("Получен GET запрос на /api/tasks/statistics"); // DEBUG: Техническая деталь
        return ResponseEntity.ok(taskService.getTaskStatistics()); // Возврат 200 OK
    }
}