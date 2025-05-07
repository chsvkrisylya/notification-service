# 30.09.2024 - тестовый вариант (возможно нужна доработка)
# Используем официальный образ OpenJDK 17
FROM openjdk:21
# Создаем рабочую директорию в контейнере
WORKDIR /app
# Копируем jar-файл микросервиса в контейнер
COPY build/libs/notification-service.jar /app/notification-service.jar
COPY .env.local /app/.env.local
# Указываем команду для запуска микросервиса
ENTRYPOINT ["java", "-Djava.security.egd=file:/dev/./urandom", "-jar", "/app/notification-service.jar"]