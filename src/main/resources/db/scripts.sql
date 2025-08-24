create database ecommerce

use ecommerce

-- Base tables for product catalog
CREATE TABLE category (
                          id BIGINT AUTO_INCREMENT PRIMARY KEY,
                          title VARCHAR(255),
                          created_at TIMESTAMP,
                          last_modified_at TIMESTAMP,
                          deleted BOOLEAN DEFAULT FALSE
);

CREATE TABLE product (
                         id BIGINT AUTO_INCREMENT PRIMARY KEY,
                         title VARCHAR(255),
                         description TEXT,
                         price DOUBLE,
                         image_url VARCHAR(1024),
                         category_id BIGINT,
                         created_at TIMESTAMP,
                         last_modified_at TIMESTAMP,
                         deleted BOOLEAN DEFAULT FALSE,
                         FOREIGN KEY (category_id) REFERENCES category(id)
);

-- User authentication and authorization tables
CREATE TABLE roles (
                       id BIGINT AUTO_INCREMENT PRIMARY KEY,
                       value VARCHAR(50),
                       created_at TIMESTAMP,
                       last_modified_at TIMESTAMP,
                       deleted BOOLEAN DEFAULT FALSE
);

CREATE TABLE users (
                       id BIGINT AUTO_INCREMENT PRIMARY KEY,
                       name VARCHAR(255),
                       email VARCHAR(255) UNIQUE,
                       password VARCHAR(255),
                       created_at TIMESTAMP,
                       last_modified_at TIMESTAMP,
                       deleted BOOLEAN DEFAULT FALSE
);

CREATE TABLE users_roles (
                             users_id BIGINT,
                             roles_id BIGINT,
                             PRIMARY KEY (users_id, roles_id),
                             FOREIGN KEY (users_id) REFERENCES users(id),
                             FOREIGN KEY (roles_id) REFERENCES roles(id)
);

CREATE TABLE token (
                       id BIGINT AUTO_INCREMENT PRIMARY KEY,
                       value VARCHAR(255) UNIQUE,
                       created_at TIMESTAMP,
                       last_modified_at TIMESTAMP,
                       deleted BOOLEAN DEFAULT FALSE,
                       user_id BIGINT,
                       FOREIGN KEY (user_id) REFERENCES users(id)
);

-- Cart tables for shopping cart functionality
CREATE TABLE cart (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    user_id BIGINT UNIQUE,
    status ENUM('ACTIVE', 'CHECKED_OUT', 'ABANDONED') DEFAULT 'ACTIVE',
    total_amount DOUBLE DEFAULT 0.0,
    created_at TIMESTAMP,
    last_modified_at TIMESTAMP,
    deleted BOOLEAN DEFAULT FALSE,
    FOREIGN KEY (user_id) REFERENCES users(id)
);

CREATE TABLE cart_item (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    cart_id BIGINT,
    product_id BIGINT,
    quantity INT NOT NULL,
    unit_price DOUBLE NOT NULL,
    total_price DOUBLE NOT NULL,
    created_at TIMESTAMP,
    last_modified_at TIMESTAMP,
    deleted BOOLEAN DEFAULT FALSE,
    FOREIGN KEY (cart_id) REFERENCES cart(id),
    FOREIGN KEY (product_id) REFERENCES product(id),
    UNIQUE KEY unique_cart_product (cart_id, product_id)
);

-- Order tables for order management
CREATE TABLE orders (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    user_id BIGINT,
    status ENUM('PENDING', 'CONFIRMED', 'SHIPPED', 'DELIVERED', 'CANCELLED') DEFAULT 'PENDING',
    total_amount DOUBLE NOT NULL,
    delivery_address TEXT,
    payment_method VARCHAR(50),
    payment_transaction_id VARCHAR(255),
    tracking_number VARCHAR(50) UNIQUE,
    created_at TIMESTAMP,
    last_modified_at TIMESTAMP,
    deleted BOOLEAN DEFAULT FALSE,
    FOREIGN KEY (user_id) REFERENCES users(id)
);

CREATE TABLE order_item (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    order_id BIGINT,
    product_id BIGINT,
    quantity INT NOT NULL,
    unit_price DOUBLE NOT NULL,
    total_price DOUBLE NOT NULL,
    created_at TIMESTAMP,
    last_modified_at TIMESTAMP,
    deleted BOOLEAN DEFAULT FALSE,
    FOREIGN KEY (order_id) REFERENCES orders(id),
    FOREIGN KEY (product_id) REFERENCES product(id)
);

-- OAuth2 Authorization Server tables
CREATE TABLE `client` (
                          id VARCHAR(255) PRIMARY KEY,
                          client_id VARCHAR(255) UNIQUE,
                          client_id_issued_at TIMESTAMP,
                          client_secret VARCHAR(255),
                          client_secret_expires_at TIMESTAMP,
                          client_name VARCHAR(255),
                          client_authentication_methods VARCHAR(1000),
                          authorization_grant_types VARCHAR(1000),
                          redirect_uris VARCHAR(1000),
                          post_logout_redirect_uris VARCHAR(1000),
                          scopes VARCHAR(1000),
                          client_settings VARCHAR(2000),
                          token_settings VARCHAR(2000)
);

CREATE TABLE `authorization` (
                                 id VARCHAR(255) PRIMARY KEY,
                                 registered_client_id VARCHAR(255),
                                 principal_name VARCHAR(255),
                                 authorization_grant_type VARCHAR(255),
                                 authorized_scopes TEXT,
                                 attributes TEXT,
                                 state TEXT,
                                 authorization_code_value TEXT,
                                 authorization_code_issued_at TIMESTAMP,
                                 authorization_code_expires_at TIMESTAMP,
                                 authorization_code_metadata VARCHAR(2000),
                                 access_token_value TEXT,
                                 access_token_issued_at TIMESTAMP,
                                 access_token_expires_at TIMESTAMP,
                                 access_token_metadata VARCHAR(2000),
                                 access_token_type VARCHAR(255),
                                 access_token_scopes TEXT,
                                 refresh_token_value TEXT,
                                 refresh_token_issued_at TIMESTAMP,
                                 refresh_token_expires_at TIMESTAMP,
                                 refresh_token_metadata VARCHAR(2000),
                                 oidc_id_token_value TEXT,
                                 oidc_id_token_issued_at TIMESTAMP,
                                 oidc_id_token_expires_at TIMESTAMP,
                                 oidc_id_token_metadata VARCHAR(2000),
                                 oidc_id_token_claims TEXT,
                                 user_code_value VARCHAR(255),
                                 user_code_issued_at TIMESTAMP,
                                 user_code_expires_at TIMESTAMP,
                                 user_code_metadata VARCHAR(2000),
                                 device_code_value VARCHAR(255),
                                 device_code_issued_at TIMESTAMP,
                                 device_code_expires_at TIMESTAMP,
                                 device_code_metadata VARCHAR(2000)
);

CREATE TABLE `authorizationConsent` (
                                        registered_client_id VARCHAR(255),
                                        principal_name VARCHAR(255),
                                        authorities VARCHAR(1000),
                                        PRIMARY KEY (registered_client_id, principal_name)
);