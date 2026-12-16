CREATE DATABASE IF NOT EXISTS vehicle_service_db CHARACTER SET utf8mb4;
USE vehicle_service_db;
CREATE TABLE IF NOT EXISTS service_booking (
    booking_id INT AUTO_INCREMENT PRIMARY KEY,
    customer_id VARCHAR(20) NOT NULL,
    customer_name VARCHAR(100) NOT NULL,
    phone_number VARCHAR(20) NOT NULL,
    vehicle_registration VARCHAR(20) NOT NULL,
    vehicle_model VARCHAR(100) NOT NULL,
    service_type VARCHAR(50) NOT NULL,
    appointment_date DATE NOT NULL,
    appointment_time VARCHAR(10) NOT NULL
);
