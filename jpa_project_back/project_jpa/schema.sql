DROP TABLE IF EXISTS order_items;
DROP TABLE IF EXISTS deliveries;
DROP TABLE IF EXISTS orders;
DROP TABLE IF EXISTS carts;
DROP TABLE IF EXISTS category_maps;
DROP TABLE IF EXISTS albums;
DROP TABLE IF EXISTS books;
DROP TABLE IF EXISTS movies;
DROP TABLE IF EXISTS items;
DROP TABLE IF EXISTS categories;
DROP TABLE IF EXISTS members;

-- Members Table
CREATE TABLE members (
    member_id BIGINT AUTO_INCREMENT PRIMARY KEY,
    name VARCHAR(255),
    email VARCHAR(255),
    password VARCHAR(255),
    phone VARCHAR(255),
    role VARCHAR(20),
    city VARCHAR(255),
    street VARCHAR(255),
    zip_code VARCHAR(255),
    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    updated_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP
);

-- Categories Table
CREATE TABLE categories (
    category_id BIGINT AUTO_INCREMENT PRIMARY KEY,
    name VARCHAR(20) NOT NULL UNIQUE,
    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    updated_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP
);

-- Items Table (Inheritance Root)
CREATE TABLE items (
    item_id BIGINT AUTO_INCREMENT PRIMARY KEY,
    name VARCHAR(255),
    price INT,
    stock_quantity INT,
    item_type VARCHAR(31),
    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    updated_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP
);

-- Albums Table
CREATE TABLE albums (
    item_id BIGINT PRIMARY KEY,
    artist VARCHAR(255),
    etc VARCHAR(255),
    CONSTRAINT fk_albums_items FOREIGN KEY (item_id) REFERENCES items (item_id)
);

-- Books Table
CREATE TABLE books (
    item_id BIGINT PRIMARY KEY,
    author VARCHAR(255),
    isbn VARCHAR(255),
    CONSTRAINT fk_books_items FOREIGN KEY (item_id) REFERENCES items (item_id)
);

-- Movies Table
CREATE TABLE movies (
    item_id BIGINT PRIMARY KEY,
    director VARCHAR(255),
    actor VARCHAR(255),
    CONSTRAINT fk_movies_items FOREIGN KEY (item_id) REFERENCES items (item_id)
);

-- CategoryMaps Table (Many-to-Many Link)
CREATE TABLE category_maps (
    category_map_id BIGINT AUTO_INCREMENT PRIMARY KEY,
    category_id BIGINT,
    item_id BIGINT,
    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    updated_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
    CONSTRAINT fk_category_maps_category FOREIGN KEY (category_id) REFERENCES categories (category_id),
    CONSTRAINT fk_category_maps_item FOREIGN KEY (item_id) REFERENCES items (item_id),
    UNIQUE (category_id, item_id)
);

-- Carts Table
CREATE TABLE carts (
    cart_id BIGINT AUTO_INCREMENT PRIMARY KEY,
    member_id BIGINT NOT NULL,
    item_id BIGINT NOT NULL,
    quantity INT,
    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    updated_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
    CONSTRAINT fk_carts_member FOREIGN KEY (member_id) REFERENCES members (member_id),
    CONSTRAINT fk_carts_item FOREIGN KEY (item_id) REFERENCES items (item_id)
);

-- Orders Table
CREATE TABLE orders (
    order_id BIGINT AUTO_INCREMENT PRIMARY KEY,
    member_id BIGINT,
    status VARCHAR(20),
    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    updated_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
    CONSTRAINT fk_orders_member FOREIGN KEY (member_id) REFERENCES members (member_id)
);

-- Deliveries Table
CREATE TABLE deliveries (
    delivery_id BIGINT AUTO_INCREMENT PRIMARY KEY,
    order_id BIGINT,
    city VARCHAR(255),
    street VARCHAR(255),
    zip_code VARCHAR(255),
    status VARCHAR(20),
    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    updated_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
    CONSTRAINT fk_deliveries_order FOREIGN KEY (order_id) REFERENCES orders (order_id)
);

-- OrderItems Table
CREATE TABLE order_items (
    order_item_id BIGINT AUTO_INCREMENT PRIMARY KEY,
    order_id BIGINT,
    item_id BIGINT,
    price INT,
    quantity INT,
    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    updated_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
    CONSTRAINT fk_order_items_order FOREIGN KEY (order_id) REFERENCES orders (order_id),
    CONSTRAINT fk_order_items_item FOREIGN KEY (item_id) REFERENCES items (item_id)
);
