# CRM System (Упрощенная CRM-система)
[Русский](README.ru.md) | [English](README.md)
## Описание проекта

CRM-система для управления продавцами и их транзакциями. Проект реализован на **Java 25** с использованием 
**Spring Boot 4**. Предоставляет REST API для выполнения CRUD-операций и аналитических запросов.

## Функциональность

### Управление продавцами (Sellers)
- `GET /api/sellers` – список всех продавцов (с пагинацией)
- `GET /api/sellers/{id}` – информация о конкретном продавце
- `POST /api/sellers` – создание нового продавца
- `PUT /api/sellers/{id}` – обновление данных продавца
- `DELETE /api/sellers/{id}` – удаление продавца

### Управление транзакциями (Transactions)
- `GET /api/transactions` – список всех транзакций
- `GET /api/transactions/{id}` – информация о конкретной транзакции
- `POST /api/transactions` – создание новой транзакции
- `GET api/transactions/seller/{sellerId}` – все транзакции продавца

### Аналитика (Analytics)
- `GET /api/analytics/most-productive-seller?period={period}&date={date}` – самый продуктивный продавец за период (DAY/MONTH/QUARTER/YEAR)
- `GET /api/analytics/sellers-with-low-sum?startDate={date}&endDate={date}&maxSum={sum}` – продавцы с суммой транзакций меньше указанной за период
- `GET /api/analytics/best-period/{sellerId}` – наилучший период продавца по количеству транзакций

## Требования

- **JDK 25**
- **Docker** и **Docker Compose** (для запуска PostgreSQL)
- **Gradle**

## Сборка и запуск

### 1. Клонирование репозитория
```bash
git clone https://github.com/yutsiro/crm-system.git
cd crm-system
```
### 2. Запуск БД
```bash
docker-compose up -d postgres
```
### 3. Запуск приложения
```bash
./gradlew bootRun
```
Приложение будет доступно по адресу: http://localhost:8080

## Примеры использования API
### Продавцы (Sellers)
**Создание продавца**

```bash
curl -X POST http://localhost:8080/api/sellers \
-H "Content-Type: application/json" \
-d '{
"name": "Иван Петров",
"contactInfo": "ivan@example.com"
}'
```
Обновление продавца
```bash
curl -X PUT http://localhost:8080/api/sellers/1 \
-H "Content-Type: application/json" \
-d '{
"name": "Иван Петров Обновленный",
"contactInfo": "ivan.new@example.com"
}'
```
Удаление продавца
```bash
curl -X DELETE http://localhost:8080/api/sellers/1
```
Ответ: 204 No Content

### Транзакции (Transactions)
Создание транзакции
```bash
curl -X POST http://localhost:8080/api/transactions \
-H "Content-Type: application/json" \
-d '{
"sellerId": 1,
"amount": 1500.00,
"paymentType": "CARD"
}'
```
Получение всех транзакций продавца
```bash
curl "http://localhost:8080/api/transactions/seller/1?page=0&size=10"
```

### Аналитика (Analytics)
Самый продуктивный продавец за месяц
```bash
curl "http://localhost:8080/api/analytics/most-productive-seller?period=MONTH&date=2025-06-01"
```
Продавцы с суммой транзакций меньше 5000 за период
```bash
curl "http://localhost:8080/api/analytics/sellers-with-low-sum?startDate=2025-01-01&endDate=2025-12-31&maxSum=5000&page=0&size=10"
```
Лучший период для продавца
```bash
curl "http://localhost:8080/api/analytics/best-period/1"
```

## Тестирование
### Запуск всех тестов
``` bash
./gradlew test
```
### Покрытие тестами
- Юнит-тесты сервисов (Service)
- Интеграционные тесты контроллеров (Controller)
