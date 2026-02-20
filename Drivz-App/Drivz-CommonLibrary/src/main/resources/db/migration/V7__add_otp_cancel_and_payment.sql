ALTER TABLE booking
    add otp VARCHAR(4);
    
CREATE TABLE cancel_ride(
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    created_at DATETIME NOT NULL,
    user_id BIGINT not null,
    role ENUM('DRIVER','PASSENGER'),
    reason VARCHAR(1000), 
    booking_id BIGINT NOT NULL,
    FOREIGN KEY(booking_id) REFERENCES booking(id) On DELETE CASCADE 
);

CREATE TABLE payment(
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    created_at DATETIME NOT NULL,
    amount DOUBLE not null,
    payment_mode ENUM('CASH','UPI'),
    payment_status ENUM('PENDING','PAID','FAILED'),
   
    booking_id BIGINT NOT NULL,
    FOREIGN KEY(booking_id) REFERENCES booking(id) On DELETE CASCADE
);