CREATE TABLE notification
(
    notification_id BIGINT AUTO_INCREMENT PRIMARY KEY,
    date DATE NOT NULL,
    user_id BIGINT NOT NULL,
    message LONGTEXT NOT NULL,
    is_read BOOLEAN NOT NULL,

    FOREIGN KEY (user_id) REFERENCES users(id)
);
