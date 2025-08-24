@echo off
echo Creating database for ecommerce application...

mysql -u root -p -e "CREATE DATABASE IF NOT EXISTS ecommerce;"

echo Database created successfully!
echo Creating ecommerce application user...

REM Create a new MySQL user with a password and grant privileges
mysql -u root -p -e "CREATE USER IF NOT EXISTS 'ecommerceuser'@'localhost' IDENTIFIED BY 'ecommercepass';"
mysql -u root -p -e "GRANT ALL PRIVILEGES ON ecommerce.* TO 'ecommerceuser'@'localhost';"
mysql -u root -p -e "FLUSH PRIVILEGES;"

echo User 'ecommerceuser' created successfully!
echo Running initialization scripts...

mysql -u root -p ecommerce < src\main\resources\db\scripts.sql

echo Database setup completed!
