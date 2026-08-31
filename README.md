# Resource Booking System

Secure REST API built with Java 17, Spring Boot, Spring Security, JWT, JPA/Hibernate, and MySQL/PostgreSQL.

## Features
- JWT login at `POST /auth/login`
- BCrypt password hashing
- Stateless Spring Security authentication
- `ADMIN` and `USER` RBAC
- Public-to-authenticated resource reads; only ADMIN can mutate resources
- USER reservations are always owned by the authenticated JWT identity
- ADMIN can view/manage every reservation
- Reservation statuses: `PENDING`, `CONFIRMED`, `CANCELLED`
- Decimal reservation prices
- Filtering by status, minPrice, maxPrice
- Pagination and optional sorting
- Overlap protection for active reservations
- Bean Validation and consistent JSON errors
- Swagger/OpenAPI
- Seed users and resources
- MySQL or PostgreSQL drivers

## Requirements
- Java 17+
- Maven 3.9+
- MySQL 8+ or PostgreSQL 14+

## Database
MySQL example:
```sql
CREATE DATABASE booking_db;
```
For PostgreSQL, create `booking_db` and use the PostgreSQL JDBC URL below.

## Environment variables
MySQL defaults:
- `DB_URL=jdbc:mysql://localhost:3306/booking_db?useSSL=false&serverTimezone=UTC`
- `DB_USERNAME=root`
- `DB_PASSWORD=root`
- `DB_DRIVER=com.mysql.cj.jdbc.Driver`
- `JWT_SECRET` = a random secret of at least 32 characters
- `JWT_EXPIRATION_MS=3600000`
- `PORT=8080`

PostgreSQL:
- `DB_URL=jdbc:postgresql://localhost:5432/booking_db`
- `DB_USERNAME=postgres`
- `DB_PASSWORD=your-password`
- `DB_DRIVER=org.postgresql.Driver`

## Run
```bash
mvn clean test
mvn spring-boot:run
```
Or build a jar:
```bash
mvn clean package
java -jar target/booking-system-1.0.0.jar
```

## Seed credentials
- ADMIN: `admin` / `Admin@123`
- USER: `user` / `User@123`

The seed initializer creates the ADMIN and USER accounts only if those usernames do not already exist.

## API
### Authentication
`POST /auth/login`
```json
{"username":"user","password":"User@123"}
```
Response contains a JWT. Send it as:
`Authorization: Bearer <token>`

### Resources
- `GET /api/resources` — USER/ADMIN
- `GET /api/resources/{id}` — USER/ADMIN
- `POST /api/resources` — ADMIN
- `PUT /api/resources/{id}` — ADMIN
- `DELETE /api/resources/{id}` — ADMIN

### Reservations

- `GET /api/reservations` — authenticated; ADMIN sees all, USER sees own
- `POST /api/reservations` — authenticated USER booking; user identity comes from JWT
- `POST /api/reservations/admin` — ADMIN full create
- `PUT /api/reservations/{id}/admin` — ADMIN full update
- `DELETE /api/reservations/{id}/admin` — ADMIN full delete

Filtering/pagination example:
`GET /api/reservations?status=CONFIRMED&minPrice=1000&maxPrice=5000&page=0&size=10&sort=price,desc`

Allowed sort fields: `id`, `startTime`, `endTime`, `price`, `status`.

Reservation create request:
```json
{"resourceId":1,"startTime":"2026-09-01T10:00:00","endTime":"2026-09-01T12:00:00"}
```
The server sets the reservation user from the JWT and takes the price from the resource. Clients cannot submit another user's ID.

ADMIN create/update additionally accepts `userId` and an explicit decimal `price`.

## Swagger
Open `http://localhost:8080/swagger-ui.html` after starting the application.
OpenAPI JSON: `http://localhost:8080/v3/api-docs`.

## Project structure
```text
src/main/java/com/example/booking
├── config
├── controller
├── dto
├── entity
├── exception
├── repository
├── security
└── service
```

## Security notes
- No server-side HTTP session is used.
- BCrypt stores passwords; plaintext passwords are never persisted.
- JWT is signed and validated before a request is authenticated.
- USER ownership is checked server-side using the authenticated principal.
- Do not commit production JWT secrets or database passwords.
