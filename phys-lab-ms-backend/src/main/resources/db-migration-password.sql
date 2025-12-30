-- Add password column to student table
ALTER TABLE student ADD COLUMN IF NOT EXISTS password VARCHAR(255);

-- Add password column to teacher table
ALTER TABLE teacher ADD COLUMN IF NOT EXISTS password VARCHAR(255);

-- Add password column to staff table  
ALTER TABLE staff ADD COLUMN IF NOT EXISTS password VARCHAR(255);

-- Optional: Set default passwords for existing users (CHANGE THESE IN PRODUCTION!)
-- Students: password is 'student123'
-- Teachers: password is 'teacher123'
-- Staff: password is 'staff123'
-- These are bcrypt hashed versions of the above passwords

UPDATE student SET password = '$2a$10$8K1p/EBo0TgN0H6z5mvj9eqwfFJlQZNJ5hN3BEfGDz1CU.IlZ0B7m' WHERE password IS NULL;
UPDATE teacher SET password = '$2a$10$8K1p/EBo0TgN0H6z5mvj9eqwfFJlQZNJ5hN3BEfGDz1CU.IlZ0B7m' WHERE password IS NULL;
UPDATE staff SET password = '$2a$10$8K1p/EBo0TgN0H6z5mvj9eqwfFJlQZNJ5hN3BEfGDz1CU.IlZ0B7m' WHERE password IS NULL;

-- Note: The hashed password above is for 'password123'
-- All existing users will have this default password
-- Users should change their passwords after first login
