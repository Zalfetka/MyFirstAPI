ALTER TABLE todo ADD COLUMN description VARCHAR(255) DEFAULT 'DEFAULT_VALUE';

UPDATE todo
SET description = 'soME VALUE!!!!'
WHERE description == NULL;
