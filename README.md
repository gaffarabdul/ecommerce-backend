# E-commerce Backend Application

A comprehensive Spring Boot-based e-commerce backend application implementing all major e-commerce features including user management, product catalog, shopping cart, order management, and payment processing.

## 🚀 Features Implemented

### ✅ User Management
- User registration and login
- JWT-based authentication with OAuth2 Authorization Server
- Profile management (view/update profile)
- Password reset functionality
- Session management

### ✅ Product Catalog
- Product CRUD operations
- Category management
- Product search by keywords
- Product filtering by category
- Pagination support
- Product browsing with detailed information

### ✅ Shopping Cart
- Add products to cart
- Update cart item quantities
- Remove items from cart
- Clear entire cart
- Cart persistence per user

### ✅ Order Management
- Checkout process (convert cart to order)
- Order creation with tracking numbers
- Order history with pagination
- Order status updates
- Order tracking by tracking number
- Order confirmation emails

### ✅ Payment Integration
- Stripe payment gateway integration
- Payment link generation
- Secure payment processing

### ✅ Security & Authentication
- OAuth2 Authorization Server
- JWT token-based authentication
- Role-based access control
- Secure API endpoints

### ✅ Additional Features
- Email notifications via Kafka
- Caching with Redis (for product data)
- Comprehensive API documentation with Swagger
- Database auditing
- Error handling and validation
- Logging

## 🛠 Technology Stack

- **Framework**: Spring Boot 3.x
- **Security**: Spring Security, OAuth2 Authorization Server
- **Database**: MySQL with JPA/Hibernate
- **Caching**: Redis
- **Message Queue**: Apache Kafka
- **Payment**: Stripe API
- **Documentation**: SpringDoc OpenAPI (Swagger)
- **Build Tool**: Maven
- **Java Version**: 21

## 📊 Database Schema

The application uses the following main entities:

```
Users → Roles (Many-to-Many)
Users → Cart (One-to-One)
Users → Orders (One-to-Many)
Cart → CartItems (One-to-Many)
Orders → OrderItems (One-to-Many)
Products → Categories (Many-to-One)
CartItems/OrderItems → Products (Many-to-One)
```

## 🚀 Getting Started

### Prerequisites
- Java 21
- Maven 3.6+
- MySQL 8.0+ (Running and accessible)
- Redis Server (Running and accessible)
- Kafka Server (Running and accessible)
- Stripe Account & API Key

### Environment Variables
Before running the application, set up the following environment variables:

```bash
# Required
STRIPE_API_KEY=your_stripe_secret_key_here

# Optional (with defaults)
MYSQL_HOST=localhost
REDIS_HOST=localhost
KAFKA_BOOTSTRAP_SERVERS=localhost:9092
```

### Installation & Setup

1.  **Clone the repository:**
    ```bash
    git clone https://github.com/gaffarabdul/ecommerce-backend.git
    cd ecommerce-backend
    ```

2.  **Database Setup (MySQL):**
    *   Ensure your MySQL server is running.
    *   Create a database named `ecommerce`.
        ```sql
        CREATE DATABASE ecommerce;
        ```
    *   Create a MySQL user (e.g., `ecommerceuser`) with a password (e.g., `ecommercepass`) and grant privileges to the `ecommerce` database.
        ```sql
        CREATE USER 'ecommerceuser'@'localhost' IDENTIFIED BY 'ecommercepass';
        GRANT ALL PRIVILEGES ON ecommerce.* TO 'ecommerceuser'@'localhost';
        FLUSH PRIVILEGES;
        ```
    *   Alternatively, you can use the provided `setup-database.bat` script if you are on Windows and have appropriate MySQL client tools in your PATH. *(Note: For non-Windows users or for more control, manual setup is recommended.)*

3.  **External Services:**
    *   **Redis:** Ensure your Redis server is running on its default port (`localhost:6379`) or update the configuration in `application.properties` if it's running elsewhere.
    *   **Kafka:** Ensure your Kafka server (and Zookeeper, if required by your Kafka setup) is running on its default port (`localhost:9092`) or update the configuration if needed. The application uses topics: `sendEmail`, `orderCreated`, `cart-events`, `payment-events`. These topics will typically be auto-created by Spring Kafka if not present, but manual creation might be preferred in some environments.

4.  **Configuration (`application.properties`):**
    *   Open `src/main/resources/application.properties`.
    *   **Database:**
        *   Verify `spring.datasource.url`, `spring.datasource.username`, and `spring.datasource.password` match your MySQL setup.
        *   If your MySQL server is not on `localhost` or port `3306`, update `MYSQL_HOST` environment variable or directly change `spring.datasource.url`.
            ```properties
            # Example if MYSQL_HOST environment variable is set:
            # spring.datasource.url=jdbc:mysql://${MYSQL_HOST:127.0.0.1}:3306/ecommerce?createDatabaseIfNotExist=true
            # Example for direct configuration:
            # spring.datasource.url=jdbc:mysql://your-mysql-host:3306/ecommerce?createDatabaseIfNotExist=true
            spring.datasource.username=ecommerceuser
            spring.datasource.password=ecommercepass
            ```
    *   **Stripe API Key:**
        *   Set the `STRIPE_API_KEY` environment variable with your actual Stripe secret key:
            ```bash
            # Windows PowerShell
            $env:STRIPE_API_KEY="sk_test_YOUR_STRIPE_SECRET_KEY"
            
            # Windows Command Prompt
            set STRIPE_API_KEY=sk_test_YOUR_STRIPE_SECRET_KEY
            
            # Linux/Mac
            export STRIPE_API_KEY="sk_test_YOUR_STRIPE_SECRET_KEY"
            ```
        *   Alternatively, you can create a `.env` file in the project root (this file is already in .gitignore):
            ```properties
            STRIPE_API_KEY=sk_test_YOUR_STRIPE_SECRET_KEY
            ```
    *   **Redis (Optional):** If Redis is not on `localhost:6379`.
        ```properties
        # spring.redis.host=your-redis-host
        # spring.redis.port=your-redis-port
        ```
    *   **Kafka (Optional):** If Kafka is not on `localhost:9092`.
        ```properties
        # spring.kafka.bootstrap-servers=your-kafka-host:9092
        ```

5.  **Build the application (optional, as `spring-boot:run` will also build):**
    ```bash
    mvn clean install
    ```

6.  **Run the application:**
    ```bash
    mvn spring-boot:run
    ```
    The application will attempt to start on `http://localhost:7070`.

7.  **Access API Documentation (Swagger UI):**
    Once the application is running successfully (logs indicate startup without errors and connection to database/services), you can access the Swagger UI in your browser to explore and test the APIs:
    *   **Swagger UI:** [http://localhost:7070/swagger-ui.html](http://localhost:7070/swagger-ui.html)
- **OpenAPI Spec**: http://localhost:7070/v3/api-docs

## 🔗 API Endpoints

### Authentication
- `POST /users/signup` - User registration
- `POST /users/login` - User login
- `POST /users/logout` - User logout
- `GET /users/profile` - Get user profile
- `PUT /users/update-profile` - Update user profile
- `POST /users/request-password-reset` - Request password reset
- `POST /users/reset-password` - Reset password

### Products
- `GET /products` - Get all products (paginated)
- `GET /product/{id}` - Get product by ID
- `GET /products/search?keyword={keyword}` - Search products
- `GET /products/category/{categoryId}` - Get products by category
- `POST /product` - Create new product
- `PUT /product/{id}` - Update product
- `DELETE /product/{id}` - Delete product

### Categories
- `GET /categories` - Get all categories
- `POST /category` - Create new category
- `GET /productsInCategory/{category}` - Get products in category

### Shopping Cart
- `POST /cart/add` - Add product to cart
- `GET /cart` - Get user's cart
- `PUT /cart/item/{cartItemId}?quantity={quantity}` - Update cart item
- `DELETE /cart/item/{cartItemId}` - Remove item from cart
- `DELETE /cart/clear` - Clear entire cart

### Orders
- `POST /orders/checkout` - Checkout cart and create order
- `GET /orders/{orderId}` - Get order details
- `GET /orders/history` - Get order history (paginated)
- `GET /orders/track/{trackingNumber}` - Track order
- `PUT /orders/{orderId}/status` - Update order status (Admin)

### Payment
- `POST /payment/` - Create payment link

## 🔒 Authentication

The API uses Bearer token authentication. After login, include the token in the Authorization header:

```
Authorization: Bearer <your-jwt-token>
```

## 📧 Email Notifications

The application sends email notifications for:
- Welcome email on registration
- Order confirmation
- Order status updates
- Password reset links

## 🏗 Architecture

The application follows a layered architecture:

```
Controllers → Services → Repositories → Database
```

Key architectural decisions:
- **Service Layer**: Business logic isolation
- **Repository Pattern**: Data access abstraction
- **DTO Pattern**: Data transfer between layers
- **OAuth2**: Secure authentication
- **Event-Driven**: Kafka for async communication

## 🧪 Testing

```bash
# Run tests
mvn test

# Run with coverage
mvn test jacoco:report
```

## 🚀 Deployment

The application can be deployed using:
- Docker containers
- Traditional war deployment
- Cloud platforms (AWS, GCP, Azure)

## 🤝 Contributing

1. Fork the repository
2. Create a feature branch
3. Commit your changes
4. Push to the branch
5. Create a Pull Request

## 📄 License

This project is licensed under the MIT License.

## 🆘 Support

For support, please create an issue in the repository or contact the development team.

### Troubleshooting Startup Issues
*   **Database Connection Refused:** Ensure MySQL is running and accessible. Check credentials and host/port in `application.properties`.
*   **Redis Connection Refused:** Ensure Redis is running.
*   **Kafka Connection Refused:** Ensure Kafka is running.
*   **Port Conflicts:** If port `7070` is in use, change `server.port` in `application.properties`.

---

**Note**: This e-commerce backend implementation aims to follow industry best practices and requirements from the PRD document.
