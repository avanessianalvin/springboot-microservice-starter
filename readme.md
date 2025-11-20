# SpringBoot Microservice Starter
#
![Description of image](diagram.png)

A minimal, production-ready **Spring Boot microservices starter** project with centralized configuration, service discovery, API gateway, JWT-based security, and PostgreSQL persistence. This template demonstrates a clean, modular architecture for building and scaling microservices.

---

## 🔹 Project Structure

```
springboot-microservice-starter/
├── config-server/         ← Centralized configuration server
├── discovery-server/      ← Eureka service registry
├── api-gateway/           ← Gateway with JWT validation, routing, unified response
├── auth-service/          ← Authentication (JWT) and user signup/login
├── user-service/          ← Domain service for managing user profiles
└── pom.xml                ← Parent POM for dependency management
```

---

## 🔹 Features

* **Centralized Configuration:** Config server serves all service properties.
* **Service Discovery:** Eureka enables dynamic service registration and discovery.
* **API Gateway:**

    * JWT token validation
    * Header propagation
    * Global request/response wrapping
    * Role-based access control using `@PreAuthorize`
* **Auth Service:** Handles login, signup, and token issuance.
* **User Service:** CRUD operations on user profiles with email, role-based access control.
* **PostgreSQL Integration:** Each service uses its own schema (`auth`, `users`).
---

## 🔹 Services & Endpoints

### Auth Service (`auth-service`)

| Endpoint  | Method | Description                | Access |
| --------- | ------ | -------------------------- | ------ |
| `/login`  | POST   | Authenticate and issue JWT | Public |
| `/signup` | POST   | Register new user          | Public |
| `/hello`  | GET    | Test endpoint              | Public |

### User Service (`user-service`)

#### User Endpoints (`USER` role)

| Endpoint        | Method | Description           |
| --------------- | ------ | --------------------- |
| `/user-profile` | GET    | Get own profile       |
| `/user-profile` | POST   | Add or update profile |

#### Admin Endpoints (`ADMIN` role)

| Endpoint                     | Method | Description               |
| ---------------------------- | ------ | ------------------------- |
| `/user-profiles`             | GET    | Get all profiles          |
| `/user-profiles`             | POST   | Add or update any profile |
| `/user-profiles/{id}`        | DELETE | Remove profile by ID      |
| `/user-profiles/uuid/{uuid}` | GET    | Get profile by UUID       |

---

## 🔹 Database Configuration

**PostgreSQL**

* Database: `springboot-microservice-starter`
* Username: `springboot_microservice_starter_user`
* Password: `password`
* Schemas: `auth`, `users`

All connection properties should be stored in the Config Server.

---

## 🔹 Getting Started

1. Clone the repository:

```bash
git clone https://github.com/yourusername/springboot-microservice-starter.git
cd springboot-microservice-starter
```

2. Start PostgreSQL

3. Build the project:

```bash
mvn clean install
```

4. Run services in the following order:

5. Config Server

6. Discovery Server (Eureka)

7. API Gateway

8. Auth Service

9. User Service

10. Optional: Log Service, Admin Server

11. Access endpoints via the API Gateway (default `http://localhost:8080`).

---

## 🔹 Security

* JWT tokens are validated at the API Gateway.
* Headers such as `X-User-Id`, `X-User-Roles` and `X-Username` are forwarded to services.
* Services use `@PreAuthorize` to enforce role-based access control.

---

## 🔹 Monitoring & Load Balancing

* Each service exposes `/actuator/health` and `/actuator/info`.
* API Gateway routes use **service IDs** for load-balanced calls (`lb://user-service`).
* Optional Spring Boot Admin server can monitor all registered services.
---

## 🔹 Future Enhancements

* Validation
* Versioning
* Admin service
* Log service (@EnableAsync, @Async)
* Monitoring and load balancing
* Docker support
* Kafka/RabbitMQ for scalable logging and events
* Distributed tracing (Sleuth/OpenTelemetry)
* Centralized metrics with Prometheus + Grafana
* Circuit breakers (Resilience4J)
* Multiple database profiles (dev/test/prod)
* ELK for centralized logging and traceability
* Apache Kafka for event-driven data synchronization
* HTTPS/TLS and mTLS for secure communications
* Session hijacking & XSS protections for user security
* Keycloak for identity management and role-based access control (RBAC)
  (This combination enhances observability, security, and scalability across the system)
---

## 🔹 Contributing

1. Fork the repository
2. Create a feature branch (`git checkout -b feature/YourFeature`)
3. Commit your changes (`git commit -am 'Add some feature'`)
4. Push to the branch (`git push origin feature/YourFeature`)
5. Open a pull request

---

## 🔹 License

MIT License © 2025 

Alvin Avanessian Nov. 2025 Yerevan