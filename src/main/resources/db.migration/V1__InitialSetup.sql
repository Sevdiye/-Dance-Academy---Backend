
CREATE TABLE membership (
                            id BIGINT AUTO_INCREMENT PRIMARY KEY,
                            name VARCHAR(100) NOT NULL UNIQUE,
                            CHECK (CHAR_LENGTH(name) >= 3)
);


CREATE TABLE category (
                          id BIGINT AUTO_INCREMENT PRIMARY KEY,
                          name VARCHAR(100) NOT NULL UNIQUE,
                          CHECK (CHAR_LENGTH(name) >= 3)
);


CREATE TABLE users (
                       id BIGINT AUTO_INCREMENT PRIMARY KEY,
                       first_name VARCHAR(50) NOT NULL CHECK (CHAR_LENGTH(first_name) >= 2),
                       last_name VARCHAR(50) NOT NULL CHECK (CHAR_LENGTH(last_name) >= 2),
                       email VARCHAR(255) NOT NULL UNIQUE CHECK (email LIKE '%_@__%.__%'),
                       password VARCHAR(255) NOT NULL,
                       user_role ENUM('ADMIN', 'STUDENT') NOT NULL,
                       membership_id BIGINT,
                       created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
                       updated_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
                       CONSTRAINT fk_membership FOREIGN KEY (membership_id) REFERENCES membership(id)
);


CREATE TABLE dance_class (
                             id BIGINT AUTO_INCREMENT PRIMARY KEY,
                             name VARCHAR(100) NOT NULL CHECK (CHAR_LENGTH(name) >= 3),
                             start_time TIMESTAMP NOT NULL,
                             end_time TIMESTAMP NOT NULL,
                             capacity INT NOT NULL CHECK (capacity > 0),
                             category_id BIGINT NOT NULL,
                             CONSTRAINT fk_category FOREIGN KEY (category_id) REFERENCES category(id),
                             CHECK (end_time > start_time)
);


CREATE TABLE booking (
                         id BIGINT AUTO_INCREMENT PRIMARY KEY,
                         user_id BIGINT NOT NULL,
                         dance_class_id BIGINT NOT NULL,
                         booking_date TIMESTAMP NOT NULL,
                         booking_status ENUM('PENDING', 'CONFIRMED', 'CANCELLED') NOT NULL,
                         created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
                         CONSTRAINT fk_user FOREIGN KEY (user_id) REFERENCES users(id),
                         CONSTRAINT fk_dance_class FOREIGN KEY (dance_class_id) REFERENCES dance_class(id),
                         CHECK (booking_date <= CURRENT_TIMESTAMP)
);


CREATE INDEX idx_email ON users(email);
