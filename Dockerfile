# ==========================================
# ЭТАП 1: СБОРКА (BUILD)
# ==========================================
FROM maven:3.9-eclipse-temurin-21 AS builder

WORKDIR /build

# Копируем pom.xml и скачиваем зависимости (это кэшируется)
COPY pom.xml .
RUN mvn dependency:go-offline

# Копируем исходный код (включая src/main/resources/logback-spring.xml)
COPY src ./src

# Собираем проект, пропуская тесты для скорости
RUN mvn clean package -DskipTests

# ==========================================
# ЭТАП 2: ЗАПУСК (RUN)
# ==========================================
FROM eclipse-temurin:21-jre-alpine

WORKDIR /app

# Копируем только готовый jar-файл из этапа builder
COPY --from=builder /build/target/*.jar app.jar

EXPOSE 8080

# Команда запуска
ENTRYPOINT ["java", "-jar", "app.jar"]