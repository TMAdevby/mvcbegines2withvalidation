package com.example.mvcbegines2withvalidation.repository; // Объявление пакета

import com.example.mvcbegines2withvalidation.model.Status; // Импорт Status
import com.example.mvcbegines2withvalidation.model.Task; // Импорт Task
import jakarta.annotation.PostConstruct; // Импорт PostConstruct
import lombok.extern.slf4j.Slf4j; // Импорт @Slf4j
import org.springframework.stereotype.Repository; // Импорт @Repository
import java.time.LocalDateTime; // Импорт LocalDateTime
import java.util.*; // Импорт коллекций
import java.util.concurrent.ConcurrentHashMap; // Импорт ConcurrentHashMap
import java.util.concurrent.atomic.AtomicLong; // Импорт AtomicLong
import java.util.stream.Collectors; // Импорт Collectors

@Slf4j // Генерирует логгер
@Repository // Указывает, что это компонент доступа к данным
public class TaskRepository {

    ConcurrentHashMap<Long, Task> taskMap = new ConcurrentHashMap<>(); // Потокобезопасная карта для хранения задач
    AtomicLong idCounter = new AtomicLong(0); // Счетчик для генерации уникальных ID

    @PostConstruct // Метод выполнится после создания бина и внедрения зависимостей
    public void init() { // Метод инициализации тестовых данных
        log.info("Инициализация репозитория тестовыми данными..."); // INFO: Ключевое событие старта
        Task task1 = new Task(idCounter.incrementAndGet(), "Изучить Spring MVC", "Разобраться с аннотациями @Controller, @GetMapping и @RequestParam", Status.NEW, 1, LocalDateTime.now().plusDays(2)); // Создание задачи 1
        taskMap.put(task1.getId(), task1); // Добавление в карту
        Task task2 = new Task(idCounter.incrementAndGet(), "Написать тесты для TaskService", "Покрыть юнит-тестами методы создания и обновления задач", Status.IN_PROGRESS, 2, LocalDateTime.now().plusDays(1)); // Создание задачи 2
        taskMap.put(task2.getId(), task2); // Добавление в карту
        Task task3 = new Task(idCounter.incrementAndGet(), "Обновить зависимости в pom.xml", "Проверить наличие уязвимостей и обновить версии библиотек", Status.DONE, 3, LocalDateTime.now().minusDays(1)); // Создание задачи 3
        taskMap.put(task3.getId(), task3); // Добавление в карту
        log.info("Инициализация завершена. Загружено задач: {}", taskMap.size()); // INFO: Подтверждение успеха с параметром
    }

    public ArrayList<Task> getAllTasks() { // Метод получения всех задач
        log.debug("Выполнено чтение всех задач из репозитория. Количество: {}", taskMap.size()); // DEBUG: Техническая деталь
        return new ArrayList<>(taskMap.values()); // Возврат копии значений
    }

    public Optional<Task> getTaskById(Long id) { // Метод поиска по ID
        log.debug("Поиск задачи в репозитории по ID: {}", id); // DEBUG: Техническая деталь
        return Optional.ofNullable(taskMap.get(id)); // Возврат Optional
    }

    public List<Task> findAllByStatus(Status status) { // Метод фильтрации
        log.debug("Фильтрация задач по статусу: {}", status); // DEBUG: Техническая деталь
        return getAllTasks().stream().filter(t -> t.getStatus() == status).collect(Collectors.toList()); // Stream API фильтрация
    }

    public Task save(Task task) { // Метод сохранения
        if (task.getId() == null || task.getId() == 0L) { // Проверка, новая ли задача
            task.setId(idCounter.incrementAndGet()); // Генерация нового ID
            log.debug("Присвоен новый ID: {} для задачи: '{}'", task.getId(), task.getTitle()); // DEBUG: Деталь генерации ID
        }
        taskMap.put(task.getId(), task); // Сохранение в карту
        log.debug("Задача с ID: {} успешно сохранена/обновлена в репозитории", task.getId()); // DEBUG: Подтверждение операции
        return task; // Возврат задачи
    }

    public void deleteById(Long id) { // Метод удаления
        log.debug("Удаление задачи из репозитория по ID: {}", id); // DEBUG: Техническая деталь
        taskMap.remove(id); // Удаление из карты
    }

    public Map<String, Long> countTasksByStatus() { // Метод статистики
        log.debug("Подсчет статистики задач по статусам"); // DEBUG: Техническая деталь
        return getAllTasks().stream().collect(Collectors.groupingBy(task -> task.getStatus().name(), Collectors.counting())); // Группировка и подсчет
    }
}