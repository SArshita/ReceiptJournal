ALTER TABLE refresh_tokens
    ALTER COLUMN token_hash TYPE VARCHAR(64) USING rtrim(token_hash)::VARCHAR(64);

ALTER TABLE accounts
    ALTER COLUMN currency TYPE VARCHAR(3) USING rtrim(currency)::VARCHAR(3);

ALTER TABLE categories
    ALTER COLUMN color TYPE VARCHAR(7) USING rtrim(color)::VARCHAR(7);

ALTER TABLE transactions
    ALTER COLUMN currency TYPE VARCHAR(3) USING rtrim(currency)::VARCHAR(3);

ALTER TABLE savings_goals
    ALTER COLUMN color TYPE VARCHAR(7) USING rtrim(color)::VARCHAR(7);

ALTER TABLE receipts
    ALTER COLUMN file_hash TYPE VARCHAR(64) USING rtrim(file_hash)::VARCHAR(64);

ALTER TABLE financial_documents
    ALTER COLUMN file_hash TYPE VARCHAR(64) USING rtrim(file_hash)::VARCHAR(64);

ALTER TABLE notifications
    ALTER COLUMN fingerprint TYPE VARCHAR(64) USING rtrim(fingerprint)::VARCHAR(64);
