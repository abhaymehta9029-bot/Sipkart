-- SipKart PostgreSQL 18 Initialization Script
-- Run this once as a PostgreSQL superuser (e.g., postgres) against the 'postgres' database:
--   psql -U postgres -h localhost -f database/init-db.sql
--
-- Once the 'sipkart' database exists, Spring Boot Flyway migrations
-- (backend/src/main/resources/db/migration/V1__*.sql .. V5__*.sql)
-- will automatically create and verify all 37 tables and initial seed records.

SELECT 'CREATE DATABASE sipkart'
WHERE NOT EXISTS (SELECT FROM pg_database WHERE datname = 'sipkart')\gexec
