CREATE TABLE wallets (
         id UUID PRIMARY KEY,
         label VARCHAR(255) NOT NULL,
         coin VARCHAR(50) NOT NULL,
         network VARCHAR(50) NOT NULL,
         status VARCHAR(50) NOT NULL,
         created_at TIMESTAMP NOT NULL
);