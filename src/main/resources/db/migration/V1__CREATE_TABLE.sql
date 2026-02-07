CREATE TABLE hibernate_sequence (
                                    next_val BIGINT
);

INSERT INTO hibernate_sequence (next_val) VALUES (1);
INSERT INTO hibernate_sequence (next_val) VALUES (1);

CREATE TABLE user1 (
    id BIGSERIAL PRIMARY KEY,
    password VARCHAR(64) NOT NULL,
    username VARCHAR(64) NOT NULL UNIQUE
);

CREATE TABLE todo (
    id BIGSERIAL PRIMARY KEY,
    title VARCHAR(64) NOT NULL,
    completed BOOLEAN NOT NULL
);