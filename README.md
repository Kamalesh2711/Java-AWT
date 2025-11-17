# HouseRentingSystem — local run instructions

Quick steps to enable DB persistence and run tests locally.

1) Add MySQL Connector/J (JDBC) jar
   - Download from: https://dev.mysql.com/downloads/connector/j/
   - Place the jar file into the `lib/` folder of this project (e.g. `lib/mysql-connector-java-8.xx.x.jar`).

2) Create `config.properties`
   - Copy `config.properties.template` to `config.properties` in the project root.
   - Edit `config.properties` and set `user`, `password`, and `url` as needed.

3) Create the database and tables (run in MySQL client):

```sql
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
```

4) Compile and run (PowerShell):

```powershell
cd 'C:\Users\kamal\Desktop\HouseRentingSystem'
javac -cp "lib/*" *.java
java -cp ".;lib/*" TestAddHouse
```

If runtime errors say the driver is missing, double-check the jar is in `lib/` and the classname `com.mysql.cj.jdbc.Driver` is available in the jar.

If you want me to try running tests here, I can — but I cannot access your local MySQL instance or automatically download the JDBC driver. I can, however, run the `TestAddHouse` here and show exact error messages so you know what's missing.
