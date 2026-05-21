# CRM System (Simplified CRM System)
[Русский](README.ru.md) | [English](README.md)
## Project Description

A CRM system for managing sellers and their transactions. The project is implemented using **Java 25** with **Spring Boot 4**. It provides a REST API for performing CRUD operations and analytical queries.

## Features

### Seller Management
- `GET /api/sellers` – list of all sellers (with pagination)
- `GET /api/sellers/{id}` – information about a specific seller
- `POST /api/sellers` – create a new seller
- `PUT /api/sellers/{id}` – update seller data
- `DELETE /api/sellers/{id}` – delete a seller

### Transaction Management
- `GET /api/transactions` – list of all transactions
- `GET /api/transactions/{id}` – information about a specific transaction
- `POST /api/transactions` – create a new transaction
- `GET /api/transactions/seller/{sellerId}` – all transactions of a seller

### Analytics
- `GET /api/analytics/most-productive-seller?period={period}&date={date}` – most productive seller for a period (DAY/MONTH/QUARTER/YEAR)
- `GET /api/analytics/sellers-with-low-sum?startDate={date}&endDate={date}&maxSum={sum}` – sellers with total transaction amount less than the specified value for a period
- `GET /api/analytics/best-period/{sellerId}` – best period for a seller by transaction count

## Requirements

- **JDK 25**
- **Docker** and **Docker Compose** (for running PostgreSQL)
- **Gradle**

## Build and Run

### 1. Clone the repository
```bash
git clone https://github.com/yutsiro/crm-system.git
cd crm-system
```
### 2. Start the database
```bash
docker-compose up -d postgres
```
### 3. Run the application
```bash
./gradlew bootRun
```
The application will be available at: http://localhost:8080

## API Usage Examples
### Sellers
**Create a seller**
```bash
curl -X POST http://localhost:8080/api/sellers \
-H "Content-Type: application/json" \
-d '{
"name": "Ivan Petrov",
"contactInfo": "ivan@example.com"
}'
```
**Update a seller**
```bash
curl -X PUT http://localhost:8080/api/sellers/1 \
-H "Content-Type: application/json" \
-d '{
"name": "Ivan Petrov Updated",
"contactInfo": "ivan.new@example.com"
}'
```
**Delete a seller**
```bash
curl -X DELETE http://localhost:8080/api/sellers/1
```
Response: 204 No Content
### Transactions
**Create a transaction**
```bash
curl -X POST http://localhost:8080/api/transactions \
-H "Content-Type: application/json" \
-d '{
"sellerId": 1,
"amount": 1500.00,
"paymentType": "CARD"
}'
```
**Get all transactions of a seller**
```bash
curl "http://localhost:8080/api/transactions/seller/1?page=0&size=10"
```
### Analytics
**Most productive seller for a month**
```bash
curl "http://localhost:8080/api/analytics/most-productive-seller?period=MONTH&date=2025-06-01"
```
**Sellers with total transaction amount less than 5000 for a period**
```bash
curl "http://localhost:8080/api/analytics/sellers-with-low-sum?startDate=2025-01-01&endDate=2025-12-31&maxSum=5000&page=0&size=10"
```
**Best period for a seller**
```bash
curl "http://localhost:8080/api/analytics/best-period/1"
```
## Testing
**Run all tests**
```bash
./gradlew test
```
**Test Coverage**
- Unit tests for services
- Integration tests for controllers
