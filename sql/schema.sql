CREATE TABLE IF NOT EXISTS library_card_categories (
    id         SERIAL PRIMARY KEY,
    name       VARCHAR(100) NOT NULL UNIQUE,
    book_limit INTEGER      NOT NULL CHECK (book_limit > 0)
);

CREATE TABLE IF NOT EXISTS library_cards (
    id              SERIAL PRIMARY KEY,
    start_date      DATE    NOT NULL,
    expiration_date DATE    NOT NULL CHECK (expiration_date > start_date),
    category_id     INTEGER NOT NULL REFERENCES library_card_categories(id)
);

CREATE TABLE IF NOT EXISTS books (
    id     SERIAL PRIMARY KEY,
    title  VARCHAR(300) NOT NULL,
    author VARCHAR(200) NOT NULL,
    genre  VARCHAR(100),
    year   SMALLINT,
    isbn   VARCHAR(20) UNIQUE
);

CREATE TABLE IF NOT EXISTS readers (
    id                SERIAL PRIMARY KEY,
    library_card_id   INTEGER      NOT NULL REFERENCES library_cards(id),
    full_name         VARCHAR(200) NOT NULL,
    email             VARCHAR(150) UNIQUE,
    phone_number      VARCHAR(30),
    registration_date DATE         NOT NULL DEFAULT CURRENT_DATE
);

CREATE TABLE IF NOT EXISTS loans (
    id          SERIAL  PRIMARY KEY,
    book_id     INTEGER NOT NULL REFERENCES books(id)   ON DELETE CASCADE,
    reader_id   INTEGER NOT NULL REFERENCES readers(id) ON DELETE CASCADE,
    issued_at   DATE    NOT NULL DEFAULT CURRENT_DATE,
    returned_at DATE,
    CONSTRAINT uq_active_loan UNIQUE (book_id, returned_at)
);

CREATE INDEX IF NOT EXISTS idx_books_title      ON books  USING btree (title);
CREATE INDEX IF NOT EXISTS idx_books_title_trgm ON books  USING gin   (title gin_trgm_ops);
CREATE INDEX IF NOT EXISTS idx_loans_reader     ON loans  (reader_id);
CREATE INDEX IF NOT EXISTS idx_loans_active     ON loans  (book_id) WHERE returned_at IS NULL;
CREATE INDEX IF NOT EXISTS idx_readers_card     ON readers (library_card_id);

INSERT INTO library_card_categories (name, book_limit)
VALUES
    ('Стандартный', 3),
    ('Расширенный',  7),
    ('Студенческий', 5)
ON CONFLICT (name) DO NOTHING;
