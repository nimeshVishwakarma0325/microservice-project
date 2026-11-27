# E-Commerce Microservices

A learning project that demonstrates how an e-commerce application can be designed and developed using a microservices architecture. The application is divided into independent Spring Boot services, where each service handles a specific business responsibility, such as user management, product management, order processing, payments, and notifications. These services communicate with each other using REST APIs, OpenFeign, and Apache Kafka.

## What You Can Learn

- How to design and organize an application using microservices architecture.
- How to develop REST APIs using Spring Boot.
- How to implement service discovery using Netflix Eureka.
- How to configure an API Gateway to route client requests to different microservices.
- How to enable synchronous communication between services using OpenFeign.
- How to implement asynchronous, event-driven communication using Apache Kafka.
- How to manage application data using MySQL, Spring Data JPA, and Hibernate.
- How to implement order creation with user validation, product validation, and stock availability checks.
- How to use Resilience4j Circuit Breaker to improve service communication reliability.
- How to separate business responsibilities into independent services.

## Microservices

| Service | Port | Purpose |
|---|---:|---|
| API Gateway | `8080` | Acts as the entry point for client requests and routes them to the User, Product, and Order services. |
| Service Discovery | `8761` | Provides a central Eureka server where microservices register and discover other services. |
| User Service | `8081` | Handles user creation and user management operations. |
| Product Service | `8082` | Manages product information and inventory, including stock availability and stock updates. |
| Order Service | `8083` | Handles order creation and management, including user validation, product validation, and stock checks. |
| Payment Service | `8084` | Handles payment records and payment status updates through event-driven communication. |
| Notification Service | `8085` | Listens for relevant Kafka events and sends email notifications based on received events. |

## Technologies Used

- **Java 17** – Programming language used to develop the microservices.
- **Spring Boot** – Framework for building independent, production-ready backend services.
- **Spring Cloud** – Provides tools and integrations for building distributed microservices.
- **Spring Web MVC** – Used to develop RESTful APIs.
- **Spring Data JPA** – Simplifies database operations and persistence.
- **Hibernate** – ORM framework used for mapping Java objects to database tables.
- **MySQL** – Relational database used to store service-specific application data.
- **Netflix Eureka** – Service discovery and registration.
- **Spring Cloud Gateway** – Routes incoming client requests to the appropriate microservices.
- **OpenFeign** – Simplifies synchronous REST communication between services.
- **Resilience4j Circuit Breaker** – Helps handle failures during communication between distributed services.
- **Apache Kafka** – Enables asynchronous, event-driven communication between microservices.
- **Maven** – Manages project dependencies and builds the microservices.

## How the Order Flow Works

1. A client sends an order creation request to the Order Service through the API Gateway.
2. The Order Service communicates with the User Service to verify that the requested user exists.
3. It communicates with the Product Service to retrieve product information and validate the requested products.
4. The Product Service checks whether sufficient stock is available for the requested products.
5. After successful validation, the Order Service calculates the total order amount and saves the order with a `PENDING` status.
6. The Order Service publishes an order-related event to Apache Kafka.
7. The Product Service and Payment Service consume relevant events as part of the inventory management and payment processing workflows.
8. The Payment Service processes payment-related operations and publishes payment status events.
9. The Notification Service listens for relevant user and payment events and can send email notifications based on the received events.

This architecture demonstrates how multiple independent services coordinate to handle an order-processing workflow using synchronous REST communication and asynchronous Kafka events.

## Prerequisites

Before running the application, make sure the following software and services are installed and configured:

- **JDK 17** – Required to compile and run the Spring Boot applications.
- **Maven** – Required for dependency management and building the projects.
- **MySQL** – Required for storing application data.
- **Apache Kafka** – Required for asynchronous event communication between services.

The current application configuration expects the following local service addresses:

- MySQL: `localhost:3306`
- Kafka: `localhost:9092`

### Database Configuration

Create the following MySQL databases before starting the microservices:

```sql
CREATE DATABASE user_db;
CREATE DATABASE product_db;
CREATE DATABASE order_db;
CREATE DATABASE payment_db;
CREATE DATABASE notification_db;
```

Each microservice uses its respective database to maintain its application data independently.

Make sure the MySQL username and password are correctly configured in the `application.properties` file of each service before running the application.
