-- Run once against existing KoyoTask databases before starting the updated backend.
-- PostgreSQL retains the values and updates index references when renaming the column.
BEGIN;
SET LOCAL lock_timeout = '5s';
SET LOCAL statement_timeout = '30s';
ALTER TABLE public.project_column RENAME COLUMN position_y TO position_x;
COMMIT;
