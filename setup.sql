CREATE TABLE Driver (
 license_number VARCHAR(16) PRIMARY KEY,
 driver_name VARCHAR(80) NOT NULL,
 age INT NOT NULL CHECK (age BETWEEN 1 AND 120),
 license_type VARCHAR(30) NOT NULL,
 violation_count INT NOT NULL CHECK (violation_count >= 0)
);
CREATE TABLE Violation (
 violation_code VARCHAR(10) PRIMARY KEY,
 description VARCHAR(100) NOT NULL,
 base_fine DECIMAL(12,3) NOT NULL CHECK (base_fine >= 0),
 base_points INT NOT NULL CHECK (base_points BETWEEN 0 AND 100)
);
INSERT INTO Driver VALUES
 ('L101','Amal Said',24,'Light',0),
 ('L102','Salim Ali',31,'Heavy',1),
 ('L103','Maha Nasir',28,'Light',2),
 ('L104','Omar Hilal',40,'Heavy',3),
 ('L105','Huda Salim',36,'Light',4),
 ('L106','Khalid Said',48,'Heavy',5);
INSERT INTO Violation VALUES
 ('V01','Parking violation',10.000,0),
 ('V02','Seat belt violation',15.000,2),
 ('V03','Speeding',25.000,4),
 ('V04','Red light violation',50.000,6),
 ('V05','Dangerous driving',75.000,8);
