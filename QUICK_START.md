# Inventory Product Service - Quick Start Guide

## 📋 Pre-Flight Checklist

### ✅ File Creation Status
- [x] 20 Java source files created
- [x] 2 Test files created  
- [x] Configuration files (pom.xml, application.properties)
- [x] Documentation (README.md, IMPLEMENTATION_SUMMARY.md)
- [x] Database schema (database-schema.sql)
- [x] Postman collection (Postman_Collection.json)

### 🗂️ Directory Structure
```
inventory-product-service/
├── src/main/java/org/example/product/
│   ├── InventoryProductServiceApplication.java ✅
│   ├── config/
│   │   ├── OpenAPIConfig.java ✅
│   │   └── SecurityConfig.java ✅
│   ├── controller/
│   │   ├── InventoryController.java ✅
│   │   └── ProductController.java ✅
│   ├── dto/
│   │   ├── ErrorResponse.java ✅
│   │   ├── InventoryResponse.java ✅
│   │   ├── ProductRequest.java ✅
│   │   ├── ProductResponse.java ✅
│   │   └── StockUpdateRequest.java ✅
│   ├── entity/
│   │   └── Product.java ✅
│   ├── exception/
│   │   ├── GlobalExceptionHandler.java ✅
│   │   ├── InsufficientStockException.java ✅
│   │   ├── ProductAlreadyExistsException.java ✅
│   │   └── ProductNotFoundException.java ✅
│   ├── repository/
│   │   └── ProductRepository.java ✅
│   ├── security/
│   │   ├── JwtAuthenticationFilter.java ✅
│   │   └── JwtService.java ✅
│   └── service/
│       ├── InventoryService.java ✅
│       └── ProductService.java ✅
└── src/test/java/org/example/product/service/
    ├── InventoryServiceTest.java ✅
    └── ProductServiceTest.java ✅
```

## 🚀 How to Start

### Step 1: Prerequisites Check
```bash
# Check Java version (need 11+, recommended 21)
java -version

# Check Maven installation
mvn -version

# Check MySQL is running
mysql --version
```

### Step 2: Database Setup
```bash
# Login to MySQL
mysql -u root -p

# Create database and run schema
CREATE DATABASE inventory_service;
USE inventory_service;
SOURCE database-schema.sql;
```

Or manually run the SQL in `database-schema.sql`

### Step 3: Update Configuration (if needed)
Edit `src/main/resources/application.properties`:
```properties
# Update these if your MySQL credentials differ
spring.datasource.username=root
spring.datasource.password=root123
```

### Step 4: Build the Project
```bash
cd d:\workspace\internal\inventory-product-service
mvn clean install
```

Expected output:
```
[INFO] BUILD SUCCESS
[INFO] Total time: XX s
```

### Step 5: Run Tests
```bash
mvn test
```

Expected: 20 tests should pass ✅

### Step 6: Start the Application
```bash
mvn spring-boot:run
```

Expected output:
```
Started InventoryProductServiceApplication in X seconds
```

The service runs on: **http://localhost:8082**

### Step 7: Verify Service is Running
Open browser and visit:
```
http://localhost:8082/swagger-ui.html
```

You should see the Swagger UI with all API endpoints.

## 🔑 Authentication Setup

### Option 1: Use Auth Service
1. Start Auth Service on port 8081
2. Register a user:
```bash
curl -X POST http://localhost:8081/api/auth/register \
  -H "Content-Type: application/json" \
  -d '{
    "username": "admin",
    "email": "admin@test.com",
    "password": "password",
    "role": "ADMIN"
  }'
```

3. Login to get JWT token:
```bash
curl -X POST http://localhost:8081/api/auth/login \
  -H "Content-Type: application/json" \
  -d '{
    "username": "admin",
    "password": "password"
  }'
```

4. Copy the `accessToken` from response

### Option 2: Use Postman
1. Import `Postman_Collection.json` into Postman
2. Run the "Login (Get Token)" request
3. Token will be auto-saved to collection variable
4. All other requests will use this token automatically

## 🧪 Testing the APIs

### Test 1: Create a Product (ADMIN only)
```bash
curl -X POST http://localhost:8082/api/products \
  -H "Authorization: Bearer YOUR_TOKEN_HERE" \
  -H "Content-Type: application/json" \
  -d '{
    "name": "Gaming Laptop",
    "description": "High-performance gaming laptop",
    "price": 1499.99,
    "stockQuantity": 25,
    "lowStockThreshold": 5,
    "category": "Electronics",
    "sku": "GAME-LAP-001"
  }'
```

Expected: HTTP 201 Created with product details

### Test 2: Get All Products
```bash
curl -X GET http://localhost:8082/api/products \
  -H "Authorization: Bearer YOUR_TOKEN_HERE"
```

Expected: HTTP 200 OK with array of products

### Test 3: Search Products
```bash
curl -X GET "http://localhost:8082/api/products/search?keyword=laptop" \
  -H "Authorization: Bearer YOUR_TOKEN_HERE"
```

Expected: HTTP 200 OK with matching products

### Test 4: Get Inventory Status
```bash
curl -X GET http://localhost:8082/api/inventory/1 \
  -H "Authorization: Bearer YOUR_TOKEN_HERE"
```

Expected: HTTP 200 OK with inventory details

### Test 5: Update Stock (ADMIN only)
```bash
curl -X POST http://localhost:8082/api/inventory/1/add \
  -H "Authorization: Bearer YOUR_TOKEN_HERE" \
  -H "Content-Type: application/json" \
  -d '{"quantity": 10}'
```

Expected: HTTP 200 OK with updated inventory

## 🐛 Troubleshooting

### Problem: Port 8082 already in use
**Solution**: Change port in `application.properties`
```properties
server.port=8085
```

### Problem: Cannot connect to database
**Solutions**:
1. Verify MySQL is running: `sudo service mysql status`
2. Check database exists: `SHOW DATABASES;`
3. Verify credentials in application.properties
4. Check MySQL is on port 3306

### Problem: JWT Authentication fails
**Solutions**:
1. Ensure Auth Service is running on port 8081
2. Verify JWT secret matches between services
3. Check token hasn't expired (15 min default)
4. Ensure token includes "Bearer " prefix

### Problem: Tests fail
**Solutions**:
1. Check H2 database dependency in pom.xml
2. Verify test/resources/application.properties exists
3. Run: `mvn clean test`

### Problem: Maven command not found
**Solutions**:
1. Install Maven: https://maven.apache.org/download.cgi
2. Add Maven to PATH
3. Verify: `mvn -version`

## 📊 Verification Checklist

After starting the service, verify:

- [ ] Application starts without errors
- [ ] Swagger UI is accessible at http://localhost:8082/swagger-ui.html
- [ ] Database tables are created (check MySQL)
- [ ] Can authenticate using JWT token
- [ ] Can create a product (ADMIN)
- [ ] Can view products
- [ ] Can search products
- [ ] Can update inventory (ADMIN)
- [ ] Can check stock availability
- [ ] All 20 unit tests pass

## 📝 Next Steps

1. ✅ **Complete**: Product Service Implementation
2. 🔄 **Next**: Implement Order Service
3. 🔄 **Future**: Integration between services
4. 🔄 **Future**: End-to-end testing
5. 🔄 **Future**: Docker containerization

## 🎯 Quick Command Reference

```bash
# Build
mvn clean install

# Run tests
mvn test

# Start service
mvn spring-boot:run

# Skip tests and build
mvn clean install -DskipTests

# Package as JAR
mvn package

# Run JAR
java -jar target/inventory-product-service-1.0-SNAPSHOT.jar
```

## 📚 Documentation Links

- **Swagger UI**: http://localhost:8082/swagger-ui.html
- **API Docs JSON**: http://localhost:8082/v3/api-docs
- **README**: See README.md
- **Implementation Details**: See IMPLEMENTATION_SUMMARY.md
- **Database Schema**: See database-schema.sql
- **Postman Collection**: Import Postman_Collection.json

## ✅ Success Indicators

You'll know everything is working when:

1. ✅ Maven build completes successfully
2. ✅ All 20 tests pass
3. ✅ Application starts on port 8082
4. ✅ Swagger UI loads without errors
5. ✅ Can create a product via API
6. ✅ Can view products via API
7. ✅ Can update inventory via API

## 🆘 Need Help?

Common issues and solutions are in the Troubleshooting section above.

For detailed implementation info, see:
- `README.md` - Full documentation
- `IMPLEMENTATION_SUMMARY.md` - Technical details
- Swagger UI - Interactive API testing

---

**Service Port**: 8082  
**Auth Service Port**: 8081 (required)  
**Database**: MySQL on port 3306  
**Status**: ✅ Ready for testing
