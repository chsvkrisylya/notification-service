# 30.09.2024 - тестовый вариант (возможно нужна доработка)
# Используем официальный образ OpenJDK 17
FROM openjdk:21
# Создаем рабочую директорию в контейнере
WORKDIR /app
# Копируем jar-файл микросервиса в контейнер
COPY build/libs/notification-service-0.0.1-SNAPSHOT.jar /app/notification-service.jar
# Указываем команду для запуска микросервиса
ENTRYPOINT ["java", "-jar", "/app/notification-service.jar"]