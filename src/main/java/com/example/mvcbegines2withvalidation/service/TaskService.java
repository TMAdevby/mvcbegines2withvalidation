package com.example.mvcbegines2withvalidation.service; // Объявление пакета

import com.example.mvcbegines2withvalidation.exception.TaskNotFoundException; // Импорт исключения
import com.example.mvcbegines2withvalidation.model.Status; // Импорт enum
import com.example.mvcbegines2withvalidation.model.Task; // Импорт модели
import com.example.mvcbegines2withvalidation.policy.TaskValidationPolicy; // Импорт интерфейса политики
import com.example.mvcbegines2withvalidation.repository.TaskRepository; // Импорт репозитория
import lombok.extern.slf4j.Slf4j; // Импорт @Slf4j
import org.springframework.stereotype.Service; // Импорт @Service
import java.util.List; // Импорт List
import java.util.Map; // Импорт Map

@Slf4j // Генерирует логгер
@Service // Указывает, что это компонент бизнес-логики
public class TaskService {

    private final TaskRepository taskRepository; // Зависимость от репозитория
    private final TaskValidationPolicy validationPolicy; // Зависимость от политики валидации

    // Spring автоматически подставит нужный бин (strictPolicy или lenientPolicy)
    // в зависимости от того, что написано в application.yml
    public TaskService(TaskRepository taskRepository, TaskValidationPolicy validationPolicy) { // Конструктор для внедрения зависимостей
        this.taskRepository = taskRepository; // Инициализация поля
        this.validationPolicy = validationPolicy; // Инициализация поля
    }

    public List<Task> getAllTasks() { // Метод получения всех задач
        log.debug("Запрошен список всех задач"); // DEBUG: Техническая деталь запроса
        return taskRepository.getAllTasks(); // Делегирование в репозиторий
    }

    public Task getTaskById(Long id) { // Метод получения задачи по ID
        log.debug("Попытка получения задачи с ID: {}", id); // DEBUG: Параметризованный лог с ID
        return taskRepository.getTaskById(id).orElseThrow(() -> { // Поиск или выброс исключения
            log.warn("Задача с ID: {} не найдена", id); // WARN: Фиксируем попытку доступа к несуществующему ресурсу
            return new TaskNotFoundException("Task number " + id + " is not found"); // Возврат исключения
        });
    }

    public List<Task> getTasksByStatus(String status) { // Метод фильтрации по статусу
        log.debug("Запрос задач со статусом: '{}'", status); // DEBUG: Лог входного параметра
        Status enumStatus = Status.fromString(status); // Преобразование строки в enum
        if (enumStatus == null) { // Проверка на некорректный статус
            log.warn("Получен некорректный статус для фильтрации: '{}'", status); // WARN: Некорректные данные от клиента
            throw new IllegalArgumentException("Некорректный статус: '" + status + "'. Допустимые значения: NEW, IN_PROGRESS, DONE"); // Бросаем исключение
        }
        return taskRepository.findAllByStatus(enumStatus); // Делегирование в репозиторий
    }

    public Task createTask(Task task) { // Метод создания задачи
        log.info("Попытка создания новой задачи с названием: '{}'", task.getTitle()); // INFO: Ключевое бизнес-событие
        validationPolicy.validate(task); // Валидация через политику (может выбросить исключение)
        if (task.getStatus() == null) { // Проверка статуса на null
            task.setStatus(Status.NEW); // Установка статуса по умолчанию
        }
        Task savedTask = taskRepository.save(task); // Сохранение в репозиторий
        log.info("Задача успешно создана и сохранена с ID: {}", savedTask.getId()); // INFO: Подтверждение успешного бизнес-события
        return savedTask; // Возврат результата
    }

    public Task updateTask(Long id, Task taskDetails) { // Метод обновления задачи
        log.info("Попытка обновления задачи с ID: {}", id); // INFO: Ключевое бизнес-событие
        Task currentTask = getTaskById(id); // Получение текущей задачи (выбросит 404, если нет)
        validationPolicy.validate(taskDetails); // Валидация новых данных

        currentTask.setTitle(taskDetails.getTitle()); // Обновление поля
        currentTask.setDescription(taskDetails.getDescription()); // Обновление поля
        currentTask.setStatus(taskDetails.getStatus()); // Обновление поля
        currentTask.setPriority(taskDetails.getPriority()); // Обновление поля
        currentTask.setDueDate(taskDetails.getDueDate()); // Обновление поля

        Task updatedTask = taskRepository.save(currentTask); // Сохранение изменений
        log.info("Задача с ID: {} успешно обновлена", id); // INFO: Подтверждение успешного обновления
        return updatedTask; // Возврат результата
    }

    public void deleteTask(Long id) { // Метод удаления задачи
        log.info("Попытка удаления задачи с ID: {}", id); // INFO: Ключевое бизнес-событие
        getTaskById(id); // Проверка существования (выбросит 404, если нет)
        taskRepository.deleteById(id); // Удаление из репозитория
        log.info("Задача с ID: {} успешно удалена", id); // INFO: Подтверждение успешного удаления
    }

    public Map<String, Long> getTaskStatistics() { // Метод получения статистики
        log.debug("Запрошена статистика задач по статусам"); // DEBUG: Техническая деталь
        return taskRepository.countTasksByStatus(); // Делегирование в репозиторий
    }
}