package com.example.mvcbegines2withvalidation.service; // Объявление пакета

import com.example.mvcbegines2withvalidation.exception.TaskNotFoundException; // Импорт исключения
import com.example.mvcbegines2withvalidation.model.Status; // Импорт Status
import com.example.mvcbegines2withvalidation.model.Task; // Импорт Task
import com.example.mvcbegines2withvalidation.repository.TaskRepository; // Импорт репозитория
import lombok.extern.slf4j.Slf4j; // Импорт @Slf4j для логгера
import org.slf4j.MDC; // Импорт MDC для работы с контекстом
import org.springframework.stereotype.Service; // Импорт @Service

import java.util.List; // Импорт List
import java.util.Map; // Импорт Map

@Slf4j // Генерирует логгер
@Service // Аннотация говорит Spring, что это сервис (бизнес-логика)
public class TaskService {

    private final TaskRepository taskRepository; // Зависимость от репозитория

    // Внедрение зависимости через конструктор (Best Practice)
    public TaskService(TaskRepository taskRepository) {
        this.taskRepository = taskRepository;
    }

    public List<Task> getAllTasks() {
        // DEBUG лог: техническая деталь, traceId уже есть благодаря фильтру
        log.debug("Запрошен список всех задач");
        return taskRepository.getAllTasks();
    }

    public Task getTaskById(Long id) {
        // Блок try-finally для безопасной работы с MDC
        try {
            // КЛАДЕМ taskId в MDC
            // Теперь все логи в этом методе будут содержать и traceId, и taskId
            MDC.put("taskId", String.valueOf(id));

            log.debug("Поиск задачи по ID: {}", id);

            Task task = taskRepository.getTaskById(id)
                    .orElseThrow(() -> {
                        // WARN лог: задача не найдена, но это ожидаемая ситуация
                        log.warn("Задача с ID {} не найдена в репозитории", id);
                        return new TaskNotFoundException(String.valueOf(id));
                    });

            log.debug("Задача с ID {} успешно найдена: '{}'", id, task.getTitle());
            return task;

        } finally {
            // ОЧИЩАЕМ только taskId из MDC
            // НЕ используем MDC.clear(), чтобы не удалить traceId (его очистит фильтр)
            MDC.remove("taskId");
        }
    }

    public List<Task> getTasksByStatus(String statusStr) {
        Status status = Status.fromString(statusStr);
        if (status == null) {
            log.warn("Попытка фильтрации по неизвестному статусу: '{}'", statusStr);
            throw new IllegalArgumentException("Неверный статус задачи: " + statusStr);
        }

        log.debug("Фильтрация задач по статусу: {}", status);
        return taskRepository.findAllByStatus(status);
    }

    public Task createTask(Task task) {
        log.info("Создание новой задачи: '{}'", task.getTitle());
        Task savedTask = taskRepository.save(task);
        log.info("Задача успешно создана с ID: {}", savedTask.getId());
        return savedTask;
    }

    public Task updateTask(Long id, Task taskDetails) {
        // Блок try-finally для безопасной работы с MDC
        try {
            // КЛАДЕМ taskId в MDC
            MDC.put("taskId", String.valueOf(id));

            log.info("Обновление задачи с ID: {}", id);

            Task existingTask = taskRepository.getTaskById(id)
                    .orElseThrow(() -> {
                        log.warn("Попытка обновить несуществующую задачу с ID: {}", id);
                        return new TaskNotFoundException(String.valueOf(id));
                    });

            // Обновляем поля задачи
            existingTask.setTitle(taskDetails.getTitle());
            existingTask.setDescription(taskDetails.getDescription());
            existingTask.setStatus(taskDetails.getStatus());
            existingTask.setPriority(taskDetails.getPriority());
            existingTask.setDueDate(taskDetails.getDueDate());

            Task updatedTask = taskRepository.save(existingTask);
            log.info("Задача с ID {} успешно обновлена", id);

            return updatedTask;

        } finally {
            // ОЧИЩАЕМ только taskId из MDC
            MDC.remove("taskId");
        }
    }

    public void deleteTask(Long id) {
        // Блок try-finally для безопасной работы с MDC
        try {
            // КЛАДЕМ taskId в MDC
            MDC.put("taskId", String.valueOf(id));

            log.info("Удаление задачи с ID: {}", id);

            if (!taskRepository.getTaskById(id).isPresent()) {
                log.warn("Попытка удалить несуществующую задачу с ID: {}", id);
                throw new TaskNotFoundException(String.valueOf(id));
            }

            taskRepository.deleteById(id);
            log.info("Задача с ID {} успешно удалена", id);

        } finally {
            // ОЧИЩАЕМ только taskId из MDC
            MDC.remove("taskId");
        }
    }

    public Map<String, Long> getTaskStatistics() {
        log.debug("Запрос статистики задач");
        return taskRepository.countTasksByStatus();
    }
}