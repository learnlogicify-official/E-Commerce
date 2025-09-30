# E-Commerce Spring Boot Application

A comprehensive e-commerce application built with Spring Boot, featuring user management, product catalog, shopping cart, and order processing.

## Features

- **User Management**: User registration, authentication, and profile management
- **Product Catalog**: Product management with categories, search, and filtering
- **Shopping Cart**: Add/remove items, update quantities, and cart management
- **Order Processing**: Create orders from cart, order tracking, and status management
- **RESTful API**: Complete REST API for all operations
- **Database Integration**: MySQL database with JPA/Hibernate
- **Security**: Basic security configuration with password encoding

## Technology Stack

- **Backend**: Spring Boot 3.2.0
- **Database**: MySQL 8.0
- **ORM**: Spring Data JPA with Hibernate
- **Security**: Spring Security
- **Build Tool**: Maven
- **Java Version**: 17

## Project Structure

```
src/main/java/com/ecommerce/
├── EcommerceApplication.java          # Main application class
├── config/
│   ├── DataInitializer.java          # Sample data initialization
│   └── SecurityConfig.java           # Security configuration
├── controller/
│   ├── CartController.java           # Cart management endpoints
│   ├── CategoryController.java       # Category management endpoints
│   ├── OrderController.java          # Order management endpoints
│   ├── ProductController.java        # Product management endpoints
│   └── UserController.java           # User management endpoints
├── entity/
│   ├── Cart.java                     # Cart entity
│   ├── CartItem.java                 # Cart item entity
│   ├── Category.java                 # Category entity
│   ├── Order.java                    # Order entity
│   ├── OrderItem.java                # Order item entity
│   ├── Product.java                  # Product entity
│   └── User.java                     # User entity
├── repository/
│   ├── CartItemRepository.java       # Cart item repository
│   ├── CartRepository.java           # Cart repository
│   ├── CategoryRepository.java       # Category repository
│   ├── OrderItemRepository.java      # Order item repository
│   ├── OrderRepository.java          # Order repository
│   ├── ProductRepository.java        # Product repository
│   └── UserRepository.java           # User repository
└── service/
    ├── CartService.java              # Cart business logic
    ├── CategoryService.java          # Category business logic
    ├── OrderService.java             # Order business logic
    ├── ProductService.java           # Product business logic
    └── UserService.java              # User business logic
```

## Prerequisites

- Java 17 or higher
- Maven 3.6 or higher
- MySQL 8.0 or higher

## Setup Instructions

### 1. Database Setup

Create a MySQL database named `ecommerce_db`:

```sql
CREATE DATABASE ecommerce_db;
```

Update the database credentials in `src/main/resources/application.properties` if needed:

```properties
spring.datasource.username=your_username
spring.datasource.password=your_password
```

### 2. Build and Run

```bash
# Clone or navigate to the project directory
cd e-commerce

# Build the project
mvn clean install

# Run the application
mvn spring-boot:run
```

The application will start on `http://localhost:8080`

### 3. Sample Data

The application automatically initializes sample data including:
- 4 users (1 admin, 3 regular users)
- 6 categories (Electronics, Clothing, Books, etc.)
- 16 sample products across different categories

## API Endpoints

### Users
- `GET /api/users` - Get all users
- `POST /api/users` - Create new user
- `GET /api/users/{id}` - Get user by ID
- `PUT /api/users/{id}` - Update user
- `DELETE /api/users/{id}` - Delete user

### Categories
- `GET /api/categories` - Get all categories
- `POST /api/categories` - Create new category
- `GET /api/categories/{id}` - Get category by ID
- `PUT /api/categories/{id}` - Update category
- `DELETE /api/categories/{id}` - Delete category

### Products
- `GET /api/products` - Get all products
- `GET /api/products/active` - Get active products
- `GET /api/products/{id}` - Get product by ID
- `POST /api/products` - Create new product
- `PUT /api/products/{id}` - Update product
- `GET /api/products/search?keyword=...` - Search products
- `GET /api/products/category/{categoryId}` - Get products by category

### Cart
- `GET /api/cart/{userId}` - Get user's cart
- `POST /api/cart/{userId}/add?productId=...&quantity=...` - Add item to cart
- `PUT /api/cart/{userId}/update?productId=...&quantity=...` - Update cart item
- `DELETE /api/cart/{userId}/remove?productId=...` - Remove item from cart
- `DELETE /api/cart/{userId}/clear` - Clear cart

### Orders
- `GET /api/orders` - Get all orders
- `GET /api/orders/{id}` - Get order by ID
- `POST /api/orders/from-cart/{userId}` - Create order from cart
- `PUT /api/orders/{id}/status?status=...` - Update order status
- `PUT /api/orders/{id}/cancel` - Cancel order

## Sample Users

The application creates these sample users:

1. **Admin User**
   - Username: `admin`
   - Email: `admin@ecommerce.com`
   - Password: `admin123`
   - Role: ADMIN

2. **Regular Users**
   - Username: `john_doe`, Email: `john@example.com`, Password: `password123`
   - Username: `jane_smith`, Email: `jane@example.com`, Password: `password123`
   - Username: `bob_wilson`, Email: `bob@example.com`, Password: `password123`

## Testing the Application

### 1. Test User Registration
```bash
curl -X POST http://localhost:8080/api/users \
  -H "Content-Type: application/json" \
  -d '{
    "username": "testuser",
    "email": "test@example.com",
    "password": "password123",
    "firstName": "Test",
    "lastName": "User"
  }'
```

### 2. Test Product Search
```bash
curl http://localhost:8080/api/products/search?keyword=iPhone
```

### 3. Test Cart Operations
```bash
# Add item to cart
curl -X POST "http://localhost:8080/api/cart/2/add?productId=1&quantity=2"

# Get cart items
curl http://localhost:8080/api/cart/2/items
```

### 4. Test Order Creation
```bash
# Create order from cart
curl -X POST http://localhost:8080/api/orders/from-cart/2
```

## Database Schema

The application creates the following tables:
- `users` - User information and authentication
- `categories` - Product categories
- `products` - Product catalog
- `carts` - Shopping carts
- `cart_items` - Items in shopping carts
- `orders` - Customer orders
- `order_items` - Items in orders

## Configuration

Key configuration options in `application.properties`:

```properties
# Server port
server.port=8080

# Database connection
spring.datasource.url=jdbc:mysql://localhost:3306/ecommerce_db
spring.datasource.username=root
spring.datasource.password=password

# JPA settings
spring.jpa.hibernate.ddl-auto=update
spring.jpa.show-sql=true

# Logging
logging.level.com.ecommerce=DEBUG
```

## Development Notes

- The application uses `spring.jpa.hibernate.ddl-auto=update` for automatic schema updates
- All passwords are encoded using BCrypt
- CORS is enabled for all origins (configure appropriately for production)
- Security is currently disabled for API endpoints (implement proper authentication for production)

## Future Enhancements

- Implement JWT authentication
- Add payment processing
- Add product images upload
- Implement email notifications
- Add order tracking
- Implement inventory management
- Add product reviews and ratings
- Implement recommendation engine


