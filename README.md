# E-Commerce Microservices Project

This project is a Spring Boot microservices e-commerce application. Requests normally enter through the API Gateway, while each business service owns its own data and communicates with other services through Eureka-discovered Feign clients.

## Architecture

```text
                         +----------------+
                         |   Postman/UI   |
                         +--------+-------+
                                  |
                                  v
                         +----------------+
                         |   API Gateway  |
                         | localhost:8080 |
                         +--------+-------+
                                  |
              +-------------------+-------------------+
              |                   |                   |
              v                   v                   v
        +-----------+       +-----------+       +-----------+
        |   User    |       | Inventory |       |   Cart    |
        |  Service  |       |  Service  |       |  Service  |
        +-----+-----+       +-----+-----+       +-----+-----+
              |                   |                   |
              v                   v                   v
        User PostgreSQL     Inventory PostgreSQL   Cart PostgreSQL
              ^                   ^                   ^
              |                   |                   |
              +-------------------+-------------------+
                                  |
                         +--------+-------+
                         |  Order Service |
                         +--------+-------+
                                  |
                                  v
                         +----------------+
                         |Payment Service |
                         +----------------+

        Config Server: localhost:8888
        Eureka Server: localhost:8761
```

## Services

| Service | Responsibility | Main data |
|---|---|---|
| `config-server` | Loads shared configuration from the configuration repository | Configuration only |
| `discovery-service` | Eureka service registry | Service registrations |
| `api-gateway` | Single public entry point, routing, authentication and logging filters | No business data |
| `user-service` | Registration, login, JWT creation, current-user lookup and addresses | `users`, `addresses` |
| `inventory-service` | Product catalog, stock reduction and stock restoration | `products` |
| `cart-service` | Add, view, update and delete cart items; starts checkout | `cart_items` |
| `order-service` | Creates pending orders, validates addresses, reduces stock and changes order status | `orders`, `order_items` |
| `payment-service` | Creates, completes and fails payments; coordinates order/cart/inventory updates | `payments` |

## Database Flow

Each business service should use its own database/schema. Services do not directly query another service's tables.

```text
User registration -> user-service -> users
Address creation  -> user-service -> addresses

Product creation/read -> inventory-service -> products
Cart changes          -> cart-service -> cart_items
Order creation        -> order-service -> orders + order_items
Payment operations    -> payment-service -> payments
```

The relationships between services are logical, not database foreign keys:

```text
cart_items.product_id -> inventory-service product id
orders.user_id        -> user-service user id
orders.address_id     -> user-service address id
order_items.product_id -> inventory-service product id
payments.order_id     -> order-service order id
```

## Business Flow

1. The user registers and logs in through `user-service`.
2. Login returns a JWT containing the user ID and role.
3. The client sends the JWT to the gateway.
4. The gateway authenticates the request and supplies `X-User-Id` to protected services.
5. The user creates an address and adds products to the cart.
6. Checkout validates the address and reduces inventory while creating a `PENDING` order.
7. Payment is created separately with `PENDING` status.
8. Successful payment changes payment to `PAID`, changes the order to `CONFIRMED`, and clears the cart.
9. Failed payment changes payment to `FAILED`, changes the order to its failure/cancelled state, restores inventory, and keeps the cart available.

## Gateway API Testing Guide

Base URL:

```text
http://localhost:8080
```

For protected requests, use:

```http
Authorization: Bearer <accessToken>
Content-Type: application/json
```

### 1. Register and login

```http
POST /api/v1/auth/register
```

```json
{
  "name": "John Doe",
  "email": "john@example.com",
  "password": "password123"
}
```

```http
POST /api/v1/auth/login
```

```json
{
  "email": "john@example.com",
  "password": "password123"
}
```

Save the returned `accessToken` and `userId`.

### 2. User and address APIs

```http
GET    /api/v1/users/me
GET    /api/v1/users/me/addresses
POST   /api/v1/users/me/addresses
GET    /api/v1/users/me/addresses/{addressId}
PUT    /api/v1/users/me/addresses/{addressId}
DELETE /api/v1/users/me/addresses/{addressId}
```

Address creation body:

```json
{
  "fullName": "John Doe",
  "phone": "9876543210",
  "line1": "Main Street",
  "line2": "Apartment 2A",
  "city": "Delhi",
  "state": "Delhi",
  "postalCode": "110001",
  "country": "India",
  "defaultAddress": true
}
```

### 3. Inventory APIs

```http
GET /api/v1/inventory/products
GET /api/v1/inventory/products/{productId}
```

### 4. Cart APIs

```http
GET    /api/v1/cart
POST   /api/v1/cart/items
PUT    /api/v1/cart/items/{productId}
DELETE /api/v1/cart/items/{productId}
DELETE /api/v1/cart
POST   /api/v1/cart/checkout
```

Add-item body:

```json
{
  "productId": 7,
  "quantity": 2
}
```

Checkout body:

```json
{
  "addressId": 1
}
```

### 5. Order APIs

```http
POST /api/v1/orders/core/create-order
GET  /api/v1/orders/core
GET  /api/v1/orders/core/{orderId}
PUT  /api/v1/orders/core/{orderId}/status
```

### 6. Payment APIs

```http
POST /api/v1/payments/core/orders/{orderId}
GET  /api/v1/payments/core/{paymentId}
PUT  /api/v1/payments/core/{paymentId}/complete
PUT  /api/v1/payments/core/{paymentId}/fail
```

Expected payment outcomes:

| Action | Payment | Order | Cart | Inventory |
|---|---|---|---|---|
| Create payment | `PENDING` | `PENDING` | Retained | Already reduced |
| Complete payment | `PAID` | `CONFIRMED` | Cleared | Remains reduced |
| Fail payment | `FAILED` | Failed/cancelled | Retained | Restored |

## Startup Instructions

Start the services in this order:

1. Start PostgreSQL databases and verify credentials.
2. Start `discovery-service` on port `8761`.
3. Start `config-server` on port `8888`.
4. Start `user-service`.
5. Start `inventory-service`.
6. Start `order-service`.
7. Start `cart-service`.
8. Start `payment-service`.
9. Start `api-gateway` on port `8080`.

From each service directory, run:

```bash
mvn spring-boot:run
```

Verify the platform before testing business APIs:

```text
Eureka: http://localhost:8761
Gateway: http://localhost:8080
Config:  http://localhost:8888
```

Then confirm that all business services appear as registered in Eureka.

## Test Commands

Run unit tests for one service:

```bash
mvn test
```

Run one integration test class:

```bash
mvn -Dtest=UserIntegrationTest test
```

Use Java 21 for this project if the machine default is a newer JDK and Mockito or Spring test startup fails.

## Current Testing Strategy

- Unit tests verify service business logic with mocked repositories and clients.
- Controller tests verify HTTP routes, headers, validation and response status codes.
- Integration tests verify Spring MVC, services, repositories and an H2 test database together.
- Final manual testing verifies the complete gateway checkout and payment flow.

## Security Note

Production secrets must not be committed to source control. Keep database passwords, JWT secrets, payment credentials and configuration-repository credentials in environment variables or a secret manager. Rotate any credential that has previously been exposed in a local configuration file.
