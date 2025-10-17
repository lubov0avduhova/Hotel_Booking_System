# Hotel Booking System

Полноценная система бронирования отелей, построенная на микросервисной архитектуре.

## 📋 Содержание

- [Архитектура](#архитектура)
- [Сервисы](#сервисы)
- [Технологии](#технологии)
- [Запуск](#запуск)
- [Документация API](#документация-api)
- [Разработка](#разработка)
- [Тестирование](#тестирование)
- [Мониторинг](#мониторинг)

## 🏗️ Архитектура

Система состоит из следующих микросервисов:

1. **API Gateway** - Единая точка входа для всех запросов
2. **Service Discovery** (Eureka) - Обнаружение и регистрация сервисов
3. **Config Server** - Централизованное хранение конфигураций
4. **Booking Service** - Управление бронированиями
5. **Hotel Service** - Управление отелями и номерами
6. **User Service** - Аутентификация и управление пользователями
7. **Notification Service** - Отправка уведомлений

## 🛠️ Технологии

- **Язык**: Java 17
- **Фреймворк**: Spring Boot 3.x, Spring Cloud
- **База данных**: PostgreSQL, Redis (кеширование)
- **Аутентификация**: JWT, OAuth2
- **Обмен сообщениями**: Apache Kafka
- **Мониторинг**: Prometheus, Grafana
- **Логирование**: ELK Stack
- **Контейнеризация**: Docker, Kubernetes
- **CI/CD**: GitHub Actions, ArgoCD

## 🚀 Запуск

### Требования

- Docker и Docker Compose
- JDK 17
- Maven 3.8+

### Локальный запуск

1. Клонируйте репозиторий:
   ```bash
   git clone [https://github.com/yourusername/hotel-booking-system.git](https://github.com/yourusername/hotel-booking-system.git)
   cd hotel-booking-system
   ```
Запустите инфраструктуру:
```bash
docker-compose -f docker-compose.infrastructure.yml up -d
```
Соберите и запустите сервисы:
```bash
mvn clean install
java -jar booking-service/target/booking-service.jar
````
# Аналогично для других сервисов
📚 Документация API
Доступна по адресу после запуска:

Swagger UI: http://localhost:8080/swagger-ui.html
OpenAPI спецификация: http://localhost:8080/v3/api-docs
🛠️ Разработка
Настройка окружения
Установите JDK 17 и настройте JAVA_HOME
Установите Docker и Docker Compose
Настройте IDE (рекомендуется IntelliJ IDEA)
Сборка
```bash
mvn clean install
```
Форматирование кода
```bash
mvn spotless:apply
```

📊 Мониторинг
Доступ к инструментам мониторинга:

Prometheus: http://localhost:9090
Grafana: http://localhost:3000 (admin/admin)
Kibana: http://localhost:5601
☁️ Развертывание
Продакшн
```bash
# Сборка образов
mvn spring-boot:build-image
```

