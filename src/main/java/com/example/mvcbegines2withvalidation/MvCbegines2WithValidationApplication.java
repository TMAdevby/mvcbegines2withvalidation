package com.example.mvcbegines2withvalidation; // Объявление пакета

import lombok.extern.slf4j.Slf4j; // Импорт аннотации @Slf4j из Lombok для автоматического создания логгера
import org.springframework.boot.SpringApplication; // Импорт класса для запуска Spring Boot
import org.springframework.boot.autoconfigure.SpringBootApplication; // Импорт аннотации для включения автоконфигурации

@Slf4j // Генерирует поле: private static final Logger log = LoggerFactory.getLogger(MvCbegines2WithValidationApplication.class);
@SpringBootApplication // Указывает Spring, что это главный класс конфигурации приложения
public class MvCbegines2WithValidationApplication {

    public static void main(String[] args) { // Точка входа в Java-приложение
        log.info("Запуск приложения MvCbegines2WithValidation..."); // INFO: Ключевое бизнес-событие начала работы приложения
        SpringApplication.run(MvCbegines2WithValidationApplication.class, args); // Запуск контекста Spring
        log.info("Приложение успешно запущено и готово обрабатывать запросы."); // INFO: Подтверждение успешного старта
    }
}
