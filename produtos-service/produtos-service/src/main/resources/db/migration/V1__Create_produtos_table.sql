CREATE TABLE produtos (
                          id BIGSERIAL PRIMARY KEY,
                          nome VARCHAR(255) NOT NULL,
                          descricao TEXT,
                          preco DECIMAL(10,2) NOT NULL CHECK (preco >= 0),
                          estoque INTEGER NOT NULL DEFAULT 0 CHECK (estoque >= 0),
                          created_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,
                          updated_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP
);

CREATE INDEX idx_produtos_nome ON produtos(nome);