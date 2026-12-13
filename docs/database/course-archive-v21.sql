-- Safe, repeatable schema upgrade. Run with the course service stopped.
BEGIN;
ALTER TABLE courses ADD COLUMN IF NOT EXISTS archived boolean NOT NULL DEFAULT false;
COMMIT;
