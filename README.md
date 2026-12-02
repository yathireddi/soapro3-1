# SOAPRO --- Student Course Enrollment and Payment System

A Java Spring Boot microservices application for student authentication, course discovery, enrollment, simulated payments and automatic alternative course recommendations.

## Features

-   Student registration and login with JWT authentication.
-   Course discovery and seat availability checking.
-   Student course enrollment and simulated payment processing.
-   Automatic alternative course recommendations when a selected course is full.
-   Centralized API routing and service discovery.
-   Docker containerization and Terraform infrastructure provisioning.
-   Public HTTPS access through Cloudflare Quick Tunnel.

## Architecture

``` mermaid
flowchart TD
    Client[REST Client / Postman] --> Tunnel[Cloudflare Tunnel]
    Tunnel --> Gateway[API Gateway]
    Gateway --> Auth[Auth Service]
    Gateway --> Course[Course Service]
    Gateway --> Enrollment[Enrollment Service]
    Gateway --> Payment[Payment Service]
    Enrollment --> Course
    Auth --> DB[(PostgreSQL)]
    Course --> DB
    Enrollment --> DB
    Payment --> DB
    Gateway -. Discovery .-> Eureka[Eureka Server]
    Auth -. Registration .-> Eureka
    Course -. Registration .-> Eureka
    Enrollment -. Registration .-> Eureka
    Payment -. Registration .-> Eureka
```

  Component              Internal port Responsibility
  -------------------- --------------- ---------------------------------------
  Eureka Server                   8761 Service discovery
  API Gateway                     8080 Routing and JWT validation
  Auth Service                    8081 Registration and authentication
  Course Service                  8082 Course management and recommendations
  Enrollment Service              8083 Enrollment workflow
  Payment Service                 8084 Simulated payment processing
  PostgreSQL                      5432 Persistent storage

PostgreSQL uses separate schemas: `auth_schema`, `course_schema`, `enrollment_schema` and `payment_schema`.

## Technology stack

Java 17, Spring Boot, Spring Cloud Gateway, Netflix Eureka, Spring Security, JWT, PostgreSQL, Maven, JUnit, Postman, Docker, Terraform, Cloudflare and GitHub.

## Automatic course recommendations

When a student attempts to enroll in a full course, the enrollment workflow requests alternative courses and returns recommendations with the enrollment conflict response. Students can choose an available alternative rather than receiving only an error. This is a recommendation mechanism, not a trained machine learning model.

``` mermaid
flowchart TD
    A[Select course] --> B{Seats available?}
    B -->|Yes| C[Create enrollment]
    C --> D[Proceed to payment]
    B -->|No| E[Find alternative courses]
    E --> F[Return recommendations with conflict response]
```

## Project structure

``` text
SOAPRO/
├── eureka-server/
├── api-gateway/
├── auth-service/
├── course-service/
├── enrollment-service/
├── payment-service/
├── docker/
├── terraform/
│   ├── main.tf
│   ├── variables.tf
│   ├── outputs.tf
│   └── versions.tf
├── Dockerfile
├── docker-compose.yml
├── pom.xml
└── README.md
```

## Prerequisites

-   Java 17 and Maven
-   Git
-   Docker Desktop with Docker Compose
-   Terraform CLI
-   Cloudflared (optional, for public access)
-   Postman or another REST client

## Getting started

Clone the repository and enter the directory containing the parent `pom.xml` and Docker Compose configuration.

``` bash
git clone https://github.com/nihar200710/SOAPRO.git
cd SOAPRO
```

Create a local `.env` from `.env.example` if provided. Set `DB_PASSWORD` and `JWT_SECRET` to strong private values. Use the same JWT secret across the services. Never commit credentials.

### Option A: Docker Compose

``` bash
docker compose build
docker compose up -d
docker compose ps
```

API Gateway: http://localhost:8080

Eureka dashboard: http://localhost:8761

### Option B: Terraform (local Docker infrastructure)

Build the images first. Stop the Compose deployment if it is running to avoid unnecessary duplicate services.

``` bash
docker compose build
docker compose stop
cd terraform
terraform init
terraform validate
terraform plan
terraform apply
```

Supply the existing database password and JWT secret when prompted. Review the plan before approving it.

``` bash
terraform state list
terraform output
docker ps --filter name=soapro-tf
```

  Resource                     Expected configuration
  ---------------------------- ------------------------
  Docker images                7
  Docker containers            7
  Docker network               1
  Persistent database volume   1
  Terraform resources          16
  API Gateway                  http://localhost:8090
  Eureka dashboard             http://localhost:8762

Do not run `terraform destroy` unless you intend to remove the infrastructure, including the managed database volume. Keep Terraform state and variable files containing secrets private.

### Public HTTPS access

With the Terraform deployment running, open a separate terminal:

``` bash
cloudflared tunnel --url http://localhost:8090
```

Copy the generated `https://...trycloudflare.com` URL into your API client. Quick Tunnel URLs are temporary and may change when restarted. Keep Docker, the laptop and the tunnel process running.

**Deployment scope:** This is local Docker hosting with public HTTPS access, not independent AWS or Azure cloud hosting. Quick Tunnels have no uptime guarantee.

## API demonstration

Use the appropriate base URL for your deployment. For protected requests, set `Authorization: Bearer <JWT_TOKEN>`.

  --------------------------------------------------------------------------------------------
  Method                  Endpoint                              Purpose
  ----------------------- ------------------------------------- ------------------------------
  POST                    `/api/auth/register`                  Register a user

  POST                    `/api/auth/login`                     Authenticate and obtain JWT

  GET                     `/api/courses`                        List courses

  GET                     `/api/courses/{id}/recommendations`   Retrieve alternative courses

  POST                    `/api/enrollments`                    Attempt enrollment

  GET                     `/api/enrollments/{id}`               View enrollment

  POST                    `/api/payments`                       Submit simulated payment

  GET                     `/api/payments/{id}`                  View payment
  --------------------------------------------------------------------------------------------

For enrollment, send JSON with an existing course ID:

``` json
{"courseId": 1}
```

To demonstrate automatic recommendations, replace `1` with the ID of an existing full course. The expected conflict response is HTTP 409 with alternative recommendations. Course IDs and availability depend on the current database. Consult the project's Postman collection and controller DTOs for exact request fields, especially registration and payment.

## Security

JWT-based authentication protects API access. Demonstrate missing and invalid tokens returning HTTP 401 and valid authorized requests succeeding. Verify role restrictions independently before claiming complete RBAC coverage. Use test accounts and never publish JWTs, passwords, `.env` files or Terraform state.

## Testing

Run the Maven test suite from the project root:

``` bash
mvn test
```

Use Postman to verify registration, login, protected course retrieval, enrollment, recommendations and simulated payments. Include the full-course scenario and unauthorized requests. JUnit completion was reported during project development; consult current test output for exact pass counts and coverage.

## Technical demonstration

1.  Show the repository and microservices structure.
2.  Show Docker images and running containers.
3.  Show Terraform state and outputs.
4.  Open Eureka and verify service registration.
5.  Log in and retrieve courses using JWT.
6.  Attempt enrollment in a full course and show recommendations.
7.  Enroll in an available course and demonstrate simulated payment.
8.  Show JUnit and API test results.

## Limitations and future enhancements

-   Payment processing is simulated, not a real banking integration.
-   Public access currently depends on the local host and temporary tunnel.
-   Future work: cloud VM deployment, CI/CD, monitoring, real payment integration and expanded automated testing.

## Repository

https://github.com/nihar200710/SOAPRO
