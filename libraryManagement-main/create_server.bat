@echo off
echo Creating PostgreSQL LIBRARY database...

REM Connect to PostgreSQL and create database
psql -U postgres -c "CREATE DATABASE LIBRARY;"

REM Connect to LIBRARY database and create tables
psql -U postgres -d LIBRARY -f create_library_db.sql

echo Database LIBRARY created successfully!
pause