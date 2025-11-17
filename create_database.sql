-- Run this SQL in your MySQL client to create the database and tables

CREATE DATABASE IF NOT EXISTS house_renting_system;
USE house_renting_system;

CREATE TABLE IF NOT EXISTS houses (
  id INT AUTO_INCREMENT PRIMARY KEY,
  address VARCHAR(255) NOT NULL,
  rent_amount DOUBLE NOT NULL,
  bedrooms INT NOT NULL,
  bathrooms INT NOT NULL,
  area_sqft INT NOT NULL,
  available BOOLEAN NOT NULL DEFAULT TRUE,
  owner_name VARCHAR(100),
  contact_number VARCHAR(50)
);

CREATE TABLE IF NOT EXISTS tenants (
  id INT AUTO_INCREMENT PRIMARY KEY,
  name VARCHAR(100) NOT NULL,
  email VARCHAR(100),
  phone VARCHAR(50),
  house_id INT,
  lease_start DATE,
  lease_end DATE,
  FOREIGN KEY (house_id) REFERENCES houses(id) ON DELETE SET NULL
);