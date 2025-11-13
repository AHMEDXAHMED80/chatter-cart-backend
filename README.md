# ChatterCart

E-commerce backend API for multi-store marketplace platform. ChatterCart provides JWT-secured REST APIs for authentication, store management, product catalog, shopping cart, order processing, and Stripe payment integration. Built with Spring Boot 3.5 and MySQL.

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
ChatterCart is a comprehensive e-commerce backend service enabling multi-store marketplace operations. Users can register as buyers or sellers, manage stores, create product catalogs, add items to cart, and complete purchases through integrated Stripe payment processing. JWT tokens enforce stateless authentication, while JPA/Hibernate manages persistence against MySQL.

## Architecture
- **Runtime:** Spring Boot 3.5.6, Java 17, Maven build
- **Persistence:** Spring Data JPA with MySQL 8.x, automatic schema updates (`ddl-auto=update`) for development
- **Security:** Spring Security with stateless JWT authentication, BCrypt password encryption
- **Payment Processing:** Stripe API v25.0.0 with webhook support for real-time payment events
- **Validation:** Jakarta Bean Validation for request payloads
- **Testing:** JUnit 5 + Mockito for service layer unit tests

## Features

### Authentication & Authorization
- User registration with email validation and BCrypt password encryption
- JWT-based login with access and refresh token pair
- Token refresh mechanism for session management
- Role-based access control (USER/ADMIN)

### Store Management
- Multi-tenant architecture (users can own multiple stores)
- Store CRUD operations with category classification
- Logo upload support (binary storage)
- Owner-scoped store operations

### Product Catalog
- Product management with multi-image support (up to 6 images per product)
- Inventory tracking with stock quantity management
- Product attributes: SKU, price, cost, dimensions, weight
- Category-based organization
- Product status management (ACTIVE/INACTIVE)

### Shopping Cart
- Persistent cart system linked to user accounts
- Add/update/remove cart items
- Real-time cart total calculation
- Cart item quantity management

### Order Processing
- Cart-to-order conversion with automatic store-based splitting
- Multi-store order support (single checkout creates separate orders per store)
- Order status tracking (PENDING, PROCESSING, SHIPPED, DELIVERED, CANCELLED)
- Order history for buyers and sellers
- Order cancellation support

### Payment Integration
- Stripe payment intent creation and management
- Checkout entity linking orders to payment intents
- Webhook handling for real-time payment status updates
- Secure payment processing with client secret generation

### Additional Features
- Centralized API route constants for maintainability
- DTO pattern for clean entity-response separation
- Custom exception handling with domain-specific errors
- Developer-friendly HTTP client collection (`test_api.http`)

## Getting Started

### Prerequisites
- Java Development Kit 17+
- Maven 3.9+ (or use included `mvnw`/`mvnw.cmd` wrappers)
- MySQL 8.x
- Stripe Account (for payment processing)
- Environment variables:
  - `JWT_SECRET_B64` - Base64-encoded 256-bit secret for JWT signing
  - `STRIPE_SECRET_KEY` - Your Stripe secret API key
  - `STRIPE_PUBLISHABLE_KEY` - Your Stripe publishable key
  - `STRIPE_WEBHOOK_SECRET` - Your Stripe webhook signing secret

### Setup
1. **Clone the repository:**
   ```bash
   git clone https://github.com/AHMEDXAHMED80/chatter-cart-backend.git
   cd nanoerp
   ```

2. **Create MySQL database:**
   ```sql
   CREATE DATABASE chattercart;
   CREATE USER 'root'@'localhost' IDENTIFIED BY 'root';
   GRANT ALL PRIVILEGES ON chattercart.* TO 'root'@'localhost';
   FLUSH PRIVILEGES;
   ```
   Or update `src/main/resources/application.properties` with your credentials.

3. **Set environment variables:**
   
   **PowerShell (Windows):**
   ```powershell
   # Generate JWT secret
   $bytes = New-Object byte[] 32
   (New-Object System.Security.Cryptography.RNGCryptoServiceProvider).GetBytes($bytes)
   $env:JWT_SECRET_B64 = [Convert]::ToBase64String($bytes)
   
   # Set Stripe keys (get from https://dashboard.stripe.com/test/apikeys)
   $env:STRIPE_SECRET_KEY = "sk_test_your_secret_key"
   $env:STRIPE_PUBLISHABLE_KEY = "pk_test_your_publishable_key"
   $env:STRIPE_WEBHOOK_SECRET = "whsec_your_webhook_secret"
   ```
   
   **Bash (Mac/Linux):**
   ```bash
   # Generate JWT secret
   export JWT_SECRET_B64=$(openssl rand -base64 32)
   
   # Set Stripe keys
   export STRIPE_SECRET_KEY="sk_test_your_secret_key"
   export STRIPE_PUBLISHABLE_KEY="pk_test_your_publishable_key"
   export STRIPE_WEBHOOK_SECRET="whsec_your_webhook_secret"
   ```

4. **Install dependencies:**
   ```bash
   ./mvnw clean install
   ```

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
Tests are located in `src/test/java/dev/ahmed/nanoerp/service` and cover:
- Store service operations
- Product service CRUD operations
- Cart service functionality

## API Overview
Base URL: `http://localhost:8080`

All endpoints except authentication require a valid Bearer token in the `Authorization` header.

### Authentication Endpoints
| Method | Path | Description | Auth Required |
|--------|------|-------------|---------------|
| `POST` | `/Auth/Register` | Register new user account | No |
| `POST` | `/Auth/Login` | Login and obtain JWT tokens | No |
| `POST` | `/Auth/refresh` | Refresh access token | No |

### Store Endpoints
| Method | Path | Description | Auth Required |
|--------|------|-------------|---------------|
| `POST` | `/api/store/create` | Create new store | Yes |
| `GET` | `/api/store/Stores` | List stores owned by user | Yes |
| `PATCH` | `/api/store/edit/{id}` | Update store details | Yes (Owner) |
| `DELETE` | `/api/store/delete/{id}` | Delete store | Yes (Owner) |

### Product Endpoints
| Method | Path | Description | Auth Required |
|--------|------|-------------|---------------|
| `GET` | `/api/product/{storeId}/products` | List all products in store | No |
| `POST` | `/api/product/{storeId}/create` | Create product | Yes (Store Owner) |
| `PATCH` | `/api/product/{storeId}/edit/{productId}` | Update product | Yes (Store Owner) |
| `DELETE` | `/api/product/{storeId}/delete/{productId}` | Delete product | Yes (Store Owner) |

### Cart Endpoints
| Method | Path | Description | Auth Required |
|--------|------|-------------|---------------|
| `GET` | `/api/cart/view` | Get user's cart | Yes |
| `POST` | `/api/cart/{cartId}/add` | Add item to cart | Yes |
| `PATCH` | `/api/cart/{cartId}/update/{cartItemId}` | Update cart item quantity | Yes |
| `DELETE` | `/api/cart/{cartId}/remove/{cartItemId}` | Remove item from cart | Yes |
| `GET` | `/api/cart/{cartId}/total/{cartItemsId}` | Get cart item total | Yes |

### Order Endpoints
| Method | Path | Description | Auth Required |
|--------|------|-------------|---------------|
| `POST` | `/api/order/create` | Create order from cart items | Yes |
| `GET` | `/api/order/buyer` | Get buyer's order history | Yes (Buyer) |
| `GET` | `/api/order/seller/store/{storeId}` | Get store orders | Yes (Seller) |
| `GET` | `/api/order/{orderId}/order` | Get order details | Yes |
| `PATCH` | `/api/order/{orderId}/status` | Update order status | Yes (Seller) |
| `DELETE` | `/api/order/{orderId}/cancel` | Cancel order | Yes |

### Payment Endpoints
| Method | Path | Description | Auth Required |
|--------|------|-------------|---------------|
| `POST` | `/api/stripe/webhook` | Stripe webhook for payment events | No (Stripe signature) |

For detailed request/response examples, see `API_TESTING_GUIDE.md` and `test_api.http`.

## Configuration

### Database Configuration
Edit `src/main/resources/application.properties`:
```properties
spring.datasource.url=jdbc:mysql://localhost:3306/chattercart
spring.datasource.username=root
spring.datasource.password=root
spring.jpa.hibernate.ddl-auto=update
spring.jpa.show-sql=true
```

### Environment Variables (Required)
- **`JWT_SECRET_B64`**: Base64-encoded secret for JWT signing (minimum 32 bytes)
- **`STRIPE_SECRET_KEY`**: Stripe secret API key (starts with `sk_test_` for test mode)
- **`STRIPE_PUBLISHABLE_KEY`**: Stripe publishable key (starts with `pk_test_` for test mode)
- **`STRIPE_WEBHOOK_SECRET`**: Stripe webhook signing secret (starts with `whsec_`)

### Security Configuration
- CORS is preconfigured for `http://localhost:5173` (typical Vite/React dev server)
- Adjust `SecurityConfig.java` to add additional allowed origins
- JWT tokens expire after configured time (default in `JwtUtil.java`)

### Stripe Webhook Setup
1. Install Stripe CLI: https://stripe.com/docs/stripe-cli
2. Forward webhooks to local server:
   ```bash
   stripe listen --forward-to localhost:8080/api/stripe/webhook
   ```
3. Copy the webhook signing secret to `STRIPE_WEBHOOK_SECRET` environment variable

**Important:** Never commit secrets to version control. Use environment variables or external configuration management.

## Development Tips
- **API Routes:** All endpoint paths are defined in `ApiConstants.java` for consistency and easy maintenance
- **DTOs:** Use existing mappers in `dev.ahmed.nanoerp.mapper` package to convert entities to responses
- **Testing:** Import `test_api.http` into IntelliJ IDEA, VS Code with REST Client extension, or any HTTP file-compatible tool
- **Database:** Use MySQL Workbench or CLI to inspect schema changes during development
- **Stripe Testing:** Use Stripe test cards (e.g., `4242 4242 4242 4242`) for payment testing
- **Image Limits:** ProductsService enforces a 6-image maximum per product
- **Transaction Management:** Use `@Transactional` for multi-step operations to ensure data consistency
- **Error Handling:** Custom exceptions in `dev.ahmed.nanoerp.exception` package provide domain-specific error responses

## Project Structure
```
src/main/java/dev/ahmed/nanoerp/
├── config/              # Configuration classes (Stripe, Security)
├── constants/           # API endpoint constants
├── controller/          # REST controllers
├── dto/                 # Data Transfer Objects (requests/responses)
├── exception/           # Custom exception classes
├── mapper/              # Entity-to-DTO mappers
├── model/               # JPA entities
├── repository/          # Spring Data JPA repositories
├── security/            # JWT filters and authentication
└── service/             # Business logic layer
```

## Database Schema
Key entities and relationships:
- **User** → owns → **Store** (one-to-many)
- **Store** → contains → **Product** (one-to-many)
- **User** → has → **Cart** → contains → **CartItems** (one-to-many)
- **User** (buyer) → places → **Order** → contains → **OrderItems** (one-to-many)
- **User** (seller) ← receives → **Order** (one-to-many)
- **Order** → linked to → **Checkout** → associated with → **Payment** (one-to-one-to-one)

## Contributing
1. Fork the repository and create a feature branch
2. Ensure all tests pass: `./mvnw test`
3. Add tests for new functionality
4. Follow existing code style and conventions
5. Keep DTOs and entities separated
6. Document non-trivial logic with comments
7. Update API documentation if adding/modifying endpoints
8. Open a pull request with clear description of changes

## License
No license file currently provided. Add appropriate license before public distribution.

## Tech Stack
- **Backend Framework:** Spring Boot 3.5.6
- **Language:** Java 17
- **Database:** MySQL 8.x
- **ORM:** Hibernate (Spring Data JPA)
- **Security:** Spring Security + JWT (jjwt 0.11.5)
- **Payment Processing:** Stripe Java SDK 25.0.0
- **Validation:** Jakarta Bean Validation
- **Build Tool:** Maven
- **Testing:** JUnit 5, Mockito

## Support
For issues, questions, or contributions, please open an issue on GitHub: https://github.com/AHMEDXAHMED80/chatter-cart-backend/issues

