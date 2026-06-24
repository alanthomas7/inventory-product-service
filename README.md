# Inventory Product Service

## Overview
Product Service is a microservice responsible for managing products and inventory in the Inventory & Order Management System. It provides RESTful APIs for CRUD operations on products and inventory management.

## Features
- **Product Management**
  - Create, Read, Update, Delete products
  - Search products by name or description
  - Filter products by category
  - Soft delete (mark as inactive)
  
- **Inventory Management**
  - Check stock availability
  - Update stock quantities
  - Add/Reduce stock
  - Low stock alerts
  - Reserve stock for orders

- **Security**
  - JWT-based authentication
  - Role-based authorization (ADMIN, CUSTOMER)
  - Secured endpoints

- **Documentation**
  - Swagger/OpenAPI documentation
  - Interactive API testing

## Technology Stack
- Java 21
- Spring Boot 3.3.5
- Spring Security
- Spring Data JPA
- MySQL (Production)
- H2 (Testing)
- JWT (Authentication)
- Lombok
- Maven
- Swagger/OpenAPI

## Prerequisites
- Java 21 or higher
- Maven 3.6+
- MySQL 8.0+
- Auth Service running (for JWT validation)

## Database Setup

### MySQL
```sql
CREATE DATABASE inventory_service;
```

Configure database credentials in `application.properties`:
```properties
spring.datasource.url=jdbc:mysql://localhost:3306/inventory_service
spring.datasource.username=root
spring.datasource.password=root123
```

## Build and Run

### Build
```bash
mvn clean install
```

### Run
```bash
mvn spring-boot:run
```

The service will start on port **8082**.

## API Documentation

Once the application is running, access Swagger UI at:
```
http://localhost:8082/swagger-ui.html
```

OpenAPI JSON:
```
http://localhost:8082/v3/api-docs
```

## API Endpoints

### Product Endpoints

| Method | Endpoint | Access | Description |
|--------|----------|--------|-------------|
| POST | `/api/products` | ADMIN | Create new product |
| GET | `/api/products` | ALL | Get all products |
| GET | `/api/products/{id}` | ALL | Get product by ID |
| GET | `/api/products/category/{category}` | ALL | Get products by category |
| GET | `/api/products/search?keyword={keyword}` | ALL | Search products |
| PUT | `/api/products/{id}` | ADMIN | Update product |
| DELETE | `/api/products/{id}` | ADMIN | Soft delete product |
| DELETE | `/api/products/{id}/hard` | ADMIN | Hard delete product |

### Inventory Endpoints

| Method | Endpoint | Access | Description |
|--------|----------|--------|-------------|
| GET | `/api/inventory/{productId}` | ALL | Get inventory status |
| PUT | `/api/inventory/{productId}` | ADMIN | Update stock quantity |
| POST | `/api/inventory/{productId}/add` | ADMIN | Add stock |
| POST | `/api/inventory/{productId}/reduce` | ADMIN | Reduce stock |
| GET | `/api/inventory/low-stock` | ADMIN | Get low stock products |
| GET | `/api/inventory/{productId}/check?quantity={qty}` | ALL | Check stock availability |

## Sample Requests

### 1. Create Product (ADMIN)
```bash
curl -X POST http://localhost:8082/api/products \
  -H "Authorization: Bearer YOUR_JWT_TOKEN" \
  -H "Content-Type: application/json" \
  -d '{
    "name": "Laptop",
    "description": "Gaming Laptop",
    "price": 1299.99,
    "stockQuantity": 50,
    "lowStockThreshold": 10,
    "category": "Electronics",
    "sku": "LAP-001"
  }'
```

### 2. Get All Products
```bash
curl -X GET http://localhost:8082/api/products \
  -H "Authorization: Bearer YOUR_JWT_TOKEN"
```

### 3. Search Products
```bash
curl -X GET "http://localhost:8082/api/products/search?keyword=laptop" \
  -H "Authorization: Bearer YOUR_JWT_TOKEN"
```

### 4. Update Stock (ADMIN)
```bash
curl -X PUT http://localhost:8082/api/inventory/1 \
  -H "Authorization: Bearer YOUR_JWT_TOKEN" \
  -H "Content-Type: application/json" \
  -d '{
    "quantity": 100
  }'
```

### 5. Check Stock Availability
```bash
curl -X GET "http://localhost:8082/api/inventory/1/check?quantity=5" \
  -H "Authorization: Bearer YOUR_JWT_TOKEN"
```

## Authentication

This service validates JWT tokens issued by the Auth Service. Include the JWT token in the Authorization header:

```
Authorization: Bearer YOUR_JWT_TOKEN
```

To obtain a token, login through the Auth Service:
```bash
curl -X POST http://localhost:8081/api/auth/login \
  -H "Content-Type: application/json" \
  -d '{
    "username": "admin",
    "password": "password"
  }'
```

## Testing

Run unit tests:
```bash
mvn test
```

Run with coverage:
```bash
mvn clean test jacoco:report
```

## Project Structure
```
inventory-product-service/
├── src/
│   ├── main/
│   │   ├── java/org/example/product/
│   │   │   ├── config/          # Configuration classes
│   │   │   ├── controller/      # REST controllers
│   │   │   ├── dto/             # Data Transfer Objects
│   │   │   ├── entity/          # JPA entities
│   │   │   ├── exception/       # Custom exceptions
│   │   │   ├── repository/      # JPA repositories
│   │   │   ├── security/        # Security components
│   │   │   └── service/         # Business logic
│   │   └── resources/
│   │       └── application.properties
│   └── test/
│       ├── java/org/example/product/
│       │   └── service/         # Unit tests
│       └── resources/
│           └── application.properties
└── pom.xml
```

## Configuration

Key configuration properties in `application.properties`:

```properties
# Server
server.port=8082

# Database
spring.datasource.url=jdbc:mysql://localhost:3306/inventory_service
spring.datasource.username=root
spring.datasource.password=root123

# JPA
spring.jpa.hibernate.ddl-auto=update
spring.jpa.show-sql=true

# JWT
application.security.jwt.secret-key=aW52ZW50b3J5LWF1dGgtc2VydmljZS1zZWNyZXQta2V5MQ==
```

## Error Handling

The service provides comprehensive error handling:
- `404 Not Found` - Product not found
- `409 Conflict` - Product already exists
- `400 Bad Request` - Validation errors, insufficient stock
- `401 Unauthorized` - Invalid/missing token
- `403 Forbidden` - Insufficient permissions
- `500 Internal Server Error` - Unexpected errors

## Business Rules

1. **Product Names** must be unique
2. **SKUs** must be unique (if provided)
3. **Stock Quantity** cannot be negative
4. **Low Stock Threshold** triggers alerts when stock falls below
5. **Soft Delete** marks products as inactive instead of removing
6. **Stock Reservation** validates availability before reducing

## Integration with Other Services

- **Auth Service** (Port 8081): For JWT token validation
- **Order Service** (Port 8083): For stock reservation during order placement

## Troubleshooting

### Issue: Cannot connect to database
- Verify MySQL is running
- Check database credentials in `application.properties`
- Ensure database `inventory_service` exists

### Issue: JWT authentication fails
- Ensure Auth Service is running
- Verify JWT secret matches Auth Service
- Check token hasn't expired

### Issue: Port 8082 already in use
Change port in `application.properties`:
```properties
server.port=8085
```

## Future Enhancements
- Product images support
- Batch operations
- Product variants
- Stock history tracking
- Price history
- Product reviews/ratings
- Caching with Redis
- Event-driven architecture

## Support
For issues and questions, contact: product-service@inventory.com

## License
Internal Use Only
