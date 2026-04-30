-- CLEANUP AND RELOAD SCRIPT
-- Execute this in Neon SQL Editor to fix enum mismatch errors

-- Step 1: Delete all data with wrong enum values
DELETE FROM real_estate_changes_histories;
DELETE FROM real_estate_images;
DELETE FROM real_estate_communications;
DELETE FROM real_estates;
DELETE FROM users WHERE role != 'ADMIN';
DELETE FROM sub_districts;
DELETE FROM districts;
DELETE FROM series;
DELETE FROM apartment_complexes;
DELETE FROM communications;

-- Step 2: Reset sequences
ALTER SEQUENCE districts_id_seq RESTART WITH 1;
ALTER SEQUENCE sub_districts_id_seq RESTART WITH 1;
ALTER SEQUENCE series_id_seq RESTART WITH 1;
ALTER SEQUENCE apartment_complexes_id_seq RESTART WITH 1;
ALTER SEQUENCE communications_id_seq RESTART WITH 1;
ALTER SEQUENCE users_id_seq RESTART WITH 2;
ALTER SEQUENCE real_estates_id_seq RESTART WITH 1;

-- Now restart your Spring Boot application
-- It will automatically load data from src/main/resources/data.sql with correct enum values
