# Hotel Booking System

Система бронирования отелей.

## 📋 Содержание

- [Технологии](#технологии)
- [Запуск](#запуск)
- [API Endpoints](#api-endpoints)

## 🛠️ Технологии

- **Язык**: Java 17
- **Фреймворк**:
    - Spring Boot 3.x
    - Spring Security
    - Spring Data JPA
- **База данных**: PostgreSQL
- **Аутентификация**: JWT
- **Сборка**: Maven
- **Дополнительно**:
    - MapStruct для маппинга DTO
    - Lombok

## 🚀 Запуск

### Требования

- Java 17
- Maven 3.8+
- PostgreSQL 13+

### Настройка базы данных

1. Создайте базу данных:
   ```sql
   CREATE DATABASE booking_db;
   ```
Настройте доступ в application.yml:
  ```yaml
spring:
datasource:
url: jdbc:postgresql://localhost:5432/booking_db
username: ваш_пользователь
password: ваш_пароль
```
Запуск приложения
```bash
# Сборка проекта
mvn clean install

# Запуск приложения
mvn spring-boot:run
```
🔌 API Endpoints
Аутентификация
```http
POST /api/auth/register - Регистрация нового пользователя
json
{
"username": "user",
"password": "password123"
}
POST /api/auth/login - Вход в систему
json
{
"username": "user",
"password": "password123"
}
Бронирования
GET /api/bookings - Получить список бронирований
GET /api/bookings/{id} - Получить бронирование по ID
POST /api/bookings - Создать новое бронирование
json
{
"roomId": 1,
"startDate": "2025-10-20",
"endDate": "2025-10-25"
}
DELETE /api/bookings/{id}/cancel - Отменить бронирование
```
🛠️ Разработка
- Настройка окружения
- Импортируйте проект в IntelliJ IDEA как Maven проект
- Настройте JDK 17

Установите плагины:
- Lombok
- MapStruct

Сборка
```bash
mvn clean install
```
🔒 Безопасность
Аутентификация через JWT токен
Пароли хранятся в зашифрованном виде (BCrypt)
Ролевая модель доступа (USER, ADMIN)