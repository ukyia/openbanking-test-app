CREATE TABLE accounts (
                          id UUID PRIMARY KEY,
                          iban VARCHAR(34) NOT NULL UNIQUE,
                          created_at TIMESTAMP WITH TIME ZONE DEFAULT CURRENT_TIMESTAMP,
                          updated_at TIMESTAMP WITH TIME ZONE DEFAULT CURRENT_TIMESTAMP
);
