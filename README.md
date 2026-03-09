# 🏨 Advanced Resource Booking API

Welcome to the **Advanced Resource Booking API**, a robust and highly concurrent booking management system designed for resources such as rooms, desks, or equipment. This system is heavily focused on ensuring strict data integrity and efficiently handling conflict resolution in highly concurrent environments.

---

## 🚀 High-Level Features

### ⏱️ Double-Booking Prevention
The system employs an aggressive overlapping time interval validation algorithm at the repository level. Before any reservation is finalized, it verifies that the requested time frame does not intersect with any existing active bookings. The core logic ensures:
`(newStart < existingEnd) AND (newEnd > existingStart)`

### 🔒 Concurrency Control
To guarantee absolute consistency when multiple users attempt to book the exact same resource simultaneously, the transaction relies on **Pessimistic Write Locking**. The underlying database row for the target resource is locked at the beginning of the transaction, guaranteeing zero race conditions and preventing double-booking anomalies under heavy load.

### 🔄 State Machine
Bookings progress through a carefully controlled lifecycle. The system implements strict validation rules for state transitions to prevent invalid flows. The supported states are:
- `PENDING`
- `CONFIRMED`
- `CANCELLED`
- `COMPLETED`

*(Note: Transition to `CANCELLED` is strictly permitted only from `PENDING` or `CONFIRMED` states).*

---

## 🛠️ Tech Stack

- **Java 17**
- **Spring Boot 3**
- **Spring Security (JWT)**
- **Hibernate / Spring Data JPA**
- **MySQL Database**

---

## 🗄️ Database Schema

The system fundamentally operates on two core entities:

- **Resource**: Represents the bookable entity (e.g., Room, Desk). It holds properties like `id`, `name`, and `type`.
- **Booking**: Represents the reservation made against a specific resource. It holds properties like `id`, `startTime`, `endTime`, `status`, and `resourceId`.

**Relationship**: One-to-Many. A single `Resource` can have multiple `Booking` records associated with it over time.

---

## 🐳 Setup Guide

You can instantly deploy the entire service architecture, including the database, using Docker Compose.

### Running with Docker Compose

```yaml
version: '3.8'

services:
  db:
    image: mysql:8.0
    environment:
      MYSQL_DATABASE: bookingdb
      MYSQL_ROOT_PASSWORD: root
    ports:
      - "3306:3306"

  app:
    build: .
    ports:
      - "8080:8080"
    depends_on:
      - db
    environment:
      SPRING_DATASOURCE_URL: jdbc:mysql://db:3306/bookingdb
      SPRING_DATASOURCE_USERNAME: root
      SPRING_DATASOURCE_PASSWORD: root
```

```bash
docker-compose up -d --build
```
