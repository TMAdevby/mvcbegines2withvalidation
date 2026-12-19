package com.example.mvcbegines2withvalidation.model; // Объявление пакета

public enum Status { // Enum для статусов задачи
    NEW, // Новый статус
    IN_PROGRESS, // В процессе
    DONE; // Завершен

    public static Status fromString(String value) { // Метод преобразования строки в enum
        if (value == null || value.trim().isEmpty()) { // Проверка на null или пустую строку
            return null; // Возврат null
        }
        for (Status s : values()) { // Перебор всех значений enum
            if (s.name().equalsIgnoreCase(value.trim())) { // Сравнение без учета регистра
                return s; // Возврат найденного значения
            }
        }
        return null; // Возврат null, если не найдено
    }
}