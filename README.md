# ChatterCart

Backend services for managing multi-store commerce workflows. ChatterCart provides JWT-secured APIs for user onboarding, store administration, and catalog management, built with Spring Boot 3 and MySQL.

## Table of Contents
- [Overview](#overview)
- [Architecture](#architecture)
- [Features](#features)
- [Getting Started](#getting-started)
  - [Prerequisites](#prerequisites)
  - [Setup](#setup)
  - [Running Locally](#running-locally)
- [Testing](#testing)
- [API Overview](#api-overview)
- [Configuration](#configuration)
- [Development Tips](#development-tips)
- [Contributing](#contributing)

## Overview
ChatterCart is a Spring Boot service that powers the store-management side of NanoERP. Authenticated merchants can register, curate stores, and manage product catalogs through RESTful endpoints. JSON Web Tokens (JWT) enforce stateless authentication, while JPA/Hibernate manages persistence against a MySQL database.

## Architecture
- **Runtime:** Spring Boot 3.5, Java 17, Maven build.
- **Persistence:** Spring Data JPA backed by MySQL, with automatic schema updates (`ddl-auto=update`) for development.
- **Security:** Spring Security with stateless JWT authentication (`JwtAuthenticationFilter`, `JwtUtil`).
- **Validation:** Jakarta Bean Validation for request payloads.
- **Testing:** JUnit 5 + Mockito unit tests for service layer.

## Features
- User registration, login, and refresh tokens with signed JWTs.
- Store lifecycle management (create, list, update, delete) scoped to the authenticated owner.
- Product catalog management per store, including inventory, pricing, and image metadata.
- Centralized API route constants to keep controllers consistent.
- Developer-facing HTTP client collection (`test_api.http`) and API testing guide.

## Getting Started

### Prerequisites
- Java Development Kit 17+
- Maven 3.9+ (or use the included `mvnw`/`mvnw.cmd` wrappers)
- MySQL 8.x
- A Base64-encoded 256-bit secret for signing JWTs (`JWT_SECRET_B64`)

### Setup
1. Clone the repository:
   ```bash
   git clone <your-fork-or-clone-url>
   cd nanoerp
   ```
2. Create a MySQL database and user (defaults expect the schema `nanoerp` and `root/root` credentials). Update `src/main/resources/application.properties` or supply environment variables for your environment-specific values.
3. Export a JWT signing secret. Example on macOS/Linux:
   ```bash
   export JWT_SECRET_B64=$(openssl rand -base64 32)
   ```
   PowerShell equivalent:
   ```powershell
   $env:JWT_SECRET_B64 = [Convert]::ToBase64String((New-Object byte[] 32 | %{Random} ))
   ```
4. (Optional) Copy `application.properties` to an environment-specific profile (e.g., `application-local.properties`) if you want to keep secrets out of version control.

### Running Locally
- Unix-like shells:
  ```bash
  ./mvnw spring-boot:run
  ```
- Windows PowerShell:
  ```powershell
  .\mvnw.cmd spring-boot:run
  ```

The service starts on `http://localhost:8080` by default. CORS is preconfigured for `http://localhost:5173`; adjust `SecurityConfig` if your frontend runs elsewhere.

## Testing
Run the unit test suite:
```bash
./mvnw test
```
The primary tests live under `src/test/java/dev/ahmed/nanoerp/service`, covering store and product service flows with Mockito-based mocking.

## API Overview
All routes except authentication require a valid Bearer token.

| Area   | Method & Path                               | Description                          |
|--------|---------------------------------------------|--------------------------------------|
| Auth   | `POST /Auth/Register`                       | Register a new merchant account      |
| Auth   | `POST /Auth/Login`                          | Authenticate and obtain JWT pair     |
| Auth   | `POST /Auth/refresh`                        | Exchange a refresh token for a new pair |
| Store  | `POST /api/store/create`                    | Create a store owned by the caller   |
| Store  | `GET /api/store/Stores`                     | List stores owned by the caller      |
| Store  | `PATCH /api/store/edit/{id}`                | Update store metadata                |
| Store  | `DELETE /api/store/delete/{id}`             | Delete a store                       |
| Product| `GET /api/product/{storeId}/products`       | List products for a store            |
| Product| `POST /api/product/{storeId}/create`        | Create a product in a store          |
| Product| `PATCH /api/product/{storeId}/edit/{productId}` | Update product details           |
| Product| `DELETE /api/product/{storeId}/delete/{productId}` | Remove a product               |

See `API_TESTING_GUIDE.md` and `test_api.http` for payload examples, headers, and testing tips.

## Configuration
- `spring.datasource.*`: Connection settings for MySQL. Override via environment variables or Spring profiles in production.
- `JWT_SECRET_B64`: Required environment variable. The application fails fast if it is missing.
- `SecurityConfig`: Adjust allowed CORS origins and HTTP methods.
- `application.properties`: Development defaults; avoid committing production credentials.

## Development Tips
- When adding new endpoints, mirror existing route constants in `ApiConstants` for consistency.
- Use the existing mappers in `dev.ahmed.nanoerp.mapper` to translate entities to DTOs and keep controllers thin.
- For manual API testing, import `test_api.http` into IntelliJ IDEA, VS Code, or any REST client that supports HTTP files.
- Keep an eye on the 6-image cap enforced in `ProductsService` when expanding media-related features.

## Contributing
1. Fork the repo and create a feature branch.
2. Ensure tests pass (`./mvnw test`) and add coverage for new functionality.
3. Follow conventional Java formatting and document non-trivial logic with concise comments.
4. Open a pull request describing the change, testing performed, and any configuration updates required.

> **Note:** No license file is currently provided. Add one before distributing binaries or deploying publicly.

