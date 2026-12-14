CREATE TABLE IF NOT EXISTS dish (
    id               BIGSERIAL PRIMARY KEY,      -- H2: BIGINT AUTO_INCREMENT
    name             VARCHAR(100) NOT NULL,
    description      VARCHAR(500),
    region           VARCHAR(10)  NOT NULL,      -- enum stored as text: COSTA/SIERRA/SELVA
    preparation_time BIGINT       NOT NULL       -- Duration stored as minutes
);