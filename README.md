# InnowiseFourthProjectOnSpring

Spring Boot web application for managing users, products and orders.

This project is a migration of the previous Java Servlet/JSP/JDBC application to a modern Spring Boot application.

## Description

The application is a simple online shop system with authentication, authorization, product management and order management.

The system supports two roles:

* `USER`
* `ADMIN`

Users can view products and create orders.
Admins can manage products and process orders.

## Technologies

* Java 17
* Spring Boot 3.4.5
* Spring Web MVC
* Spring Data JPA
* Spring Security
* Thymeleaf
* PostgreSQL
* Maven
* Lombok
* Bean Validation
* SLF4J / Logback
* JUnit 5
* Mockito
* MockMvc

## Features

### User

* Registration
* Login
* Logout
* View products
* Create order
* View own orders
* Cancel own orders

### Admin

* Login
* Logout
* View products
* Add product
* Edit product
* Delete product
* View all orders
* Cancel orders
* Complete orders

### REST API

The project has a REST endpoint for getting all products:

```http
GET /api/items
```

Example response:

```json
[
  {
    "id": 1,
    "name": "Laptop",
    "description": "Good laptop",
    "price": 1500.00
  }
]
```

## Roles

The application uses role-based access control.

Available roles:

```text
USER
ADMIN
```

New registered users get the `USER` role by default.

To make a user an admin, update the role manually in the database:

```sql
UPDATE users
SET role = 'ADMIN'
WHERE login = 'admin';
```

## Security

The project uses Spring Security.

Implemented:

* Form-based login
* Logout
* Session-based authentication
* Role-based access control
* Password hashing
* Protected user pages
* Protected admin pages
* Access denied page
* Thymeleaf role-based UI rendering

CSRF protection is disabled for simplified form processing in this educational project.

### Password Compatibility

The previous Servlet/JDBC version stored passwords as SHA-256 hashes in the `password_hash` column.

The Spring Boot version uses a custom password encoder that supports:

* old SHA-256 passwords
* new BCrypt passwords

New registered users are saved with BCrypt passwords.

## Web Pages

### Public pages

| URL          | Description              |
| ------------ | ------------------------ |
| `/login`     | Login page               |
| `/register`  | Registration page        |
| `/api/items` | Public REST API endpoint |

### User pages

| URL                   | Description      |
| --------------------- | ---------------- |
| `/items`              | Product list     |
| `/orders`             | User orders      |
| `/orders/create`      | Create order     |
| `/orders/{id}/cancel` | Cancel own order |

### Admin pages

| URL                           | Description     |
| ----------------------------- | --------------- |
| `/items/new`                  | Add product     |
| `/items/{id}/edit`            | Edit product    |
| `/items/{id}/delete`          | Delete product  |
| `/admin/orders`               | View all orders |
| `/admin/orders/{id}/cancel`   | Cancel order    |
| `/admin/orders/{id}/complete` | Complete order  |

## Database

The project uses PostgreSQL.

Main tables:

* `users`
* `items`
* `orders`

### Users table

Important fields:

```text
id
login
name
password_hash
role
```

### Items table

Important fields:

```text
id
name
description
price
```

### Orders table

Important fields:

```text
id
user_id
item_id
status
created_at
```

Order statuses:

```text
CREATED
CANCELLED
COMPLETED
```

## Application Configuration

Example `application.yml`:

```yaml
spring:
  application:
    name: InnowiseFourthProjectOnSpring

  datasource:
    url: jdbc:postgresql://localhost:5432/postgres
    username: postgres
    password: qwerty
    driver-class-name: org.postgresql.Driver

  jpa:
    hibernate:
      ddl-auto: update
    show-sql: true
    open-in-view: false
    properties:
      hibernate:
        format_sql: true

  thymeleaf:
    cache: false

server:
  port: 8989

logging:
  level:
    root: INFO
    com.example.innowisefourthprojectonspring: DEBUG
  file:
    name: logs/application.log
```

## How to Run

### 1. Start PostgreSQL

For macOS with Homebrew:

```bash
brew services start postgresql
```

or:

```bash
brew services start postgresql@17
```

### 2. Check database connection

```bash
psql -h localhost -p 5432 -U postgres -d postgres
```

### 3. Run the application

Using Maven Wrapper:

```bash
./mvnw spring-boot:run
```

Or run the main class from IntelliJ IDEA:

```text
InnowiseFourthProjectOnSpringApplication
```

### 4. Open in browser

```text
http://localhost:8989/login
```

## How to Create Admin

Register a new user through:

```text
http://localhost:8989/register
```

Then update the role in PostgreSQL:

```sql
UPDATE users
SET role = 'ADMIN'
WHERE login = 'admin';
```

After that, log in with the admin account.

## Testing

The project contains service tests and controller tests.

Covered parts:

* `ItemService`
* `UserService`
* `OrderService`
* `CustomPasswordEncoder`
* `AuthController`
* `HomeController`
* `ItemController`
* `OrderController`
* `AdminOrderController`
* `ItemRestController`

Run all tests:

```bash
./mvnw test
```

## Architecture

The project follows layered architecture:

```text
Controller -> Service -> Repository -> Database
```

### Layers

| Layer      | Responsibility                                         |
| ---------- | ------------------------------------------------------ |
| Controller | Handles HTTP requests and returns views or JSON        |
| Service    | Contains business logic                                |
| Repository | Works with the database through Spring Data JPA        |
| Entity     | Represents database tables                             |
| DTO        | Transfers data between forms/API and application logic |

## Design Patterns and Concepts

The project uses:

* MVC
* Layered Architecture
* Repository pattern
* DTO pattern
* Dependency Injection
* Front Controller
* Singleton Spring Beans
* Builder pattern
* PRG pattern after POST requests

## Project Structure

```text
src
 └── main
     ├── java
     │   └── com.example.innowisefourthprojectonspring
     │       ├── api
     │       ├── config
     │       ├── controller
     │       ├── dto
     │       ├── entity
     │       ├── exception
     │       ├── repository
     │       ├── security
     │       └── service
     │
     └── resources
         ├── templates
         │   ├── error
         │   ├── admin-orders.html
         │   ├── item-edit-form.html
         │   ├── item-form.html
         │   ├── items.html
         │   ├── login.html
         │   ├── orders.html
         │   └── register.html
         │
         └── application.yml
```

## Main Implemented Requirements

* Product CRUD
* User registration
* Login and logout
* Password hashing
* User roles
* Role-based access control
* User orders
* Admin order management
* REST API for products
* PostgreSQL integration
* Validation
* Error pages
* Logging
* Unit tests
* Controller tests

## Author

Project created as part of Java Web / Spring Boot practice.
