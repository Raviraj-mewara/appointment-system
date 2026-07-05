# Appointment Booking System

A production-grade REST API for appointment booking and scheduling built with Java 17 and Spring Boot.

## Tech Stack
- **Java 17** + **Spring Boot 3.x**
- **PostgreSQL** + **Spring Data JPA** + **Hibernate**
- **Maven** + **Lombok**

## Features
- Customer, Staff and Service management
- Appointment booking with automatic end-time calculation
- Slot conflict detection — prevents double booking
- Available slots calculation for staff on a given date
- Business rule enforcement (cannot cancel completed appointments)
- SMS notification simulation on booking and cancellation
- Global exception handling with consistent error responses
- Input validation on all endpoints
- Only future dates allowed for booking

## Architecture
Controller → Service → Repository → Database
## API Endpoints

### Customers
| Method | Endpoint | Description |
|--------|----------|-------------|
| POST | /customers | Create customer |
| GET | /customers/{id} | Get customer by ID |
| GET | /customers | Get all customers |

### Services
| Method | Endpoint | Description |
|--------|----------|-------------|
| POST | /services | Create service |
| GET | /services/{id} | Get service by ID |
| GET | /services | Get all services |

### Staff
| Method | Endpoint | Description |
|--------|----------|-------------|
| POST | /staff | Create staff |
| GET | /staff/{id} | Get staff by ID |
| GET | /staff | Get all staff |

### Appointments
| Method | Endpoint | Description |
|--------|----------|-------------|
| POST | /appointments | Create appointment |
| GET | /appointments/{id} | Get appointment by ID |
| GET | /appointments?date=YYYY-MM-DD | Get appointments by date |
| GET | /appointments/available-slots?staffId=&date= | Get available slots |
| DELETE | /appointments/{id} | Cancel appointment |

## How to Run

### Prerequisites
- Java 17
- PostgreSQL
- Maven

### Setup
1. Clone the repository
git clone https://github.com/Raviraj-mewara/appointment-system.git
2. Create PostgreSQL database
```sql
CREATE DATABASE appointment_db;
```
3. Update `application.properties` with your database credentials
4. Run the application
5. API runs on `http://localhost:8081`

## Business Rules
- Customer, Staff and Service must exist before booking
- No overlapping appointments for same staff
- End time auto calculated from service duration
- Only future dates allowed for booking
- CANCELLED appointments cannot be updated
- COMPLETED appointments cannot be cancelled
- SMS notification sent after booking and cancellation
