CREATE TABLE pedidos (
                         id BIGSERIAL PRIMARY KEY,
                         produto_id BIGINT NOT NULL,
                         produto_nome VARCHAR(255) NOT NULL,
                         quantidade INTEGER NOT NULL CHECK (quantidade > 0),
                         preco_unitario DECIMAL(10,2) NOT NULL,
                         valor_total DECIMAL(10,2) NOT NULL,
                         status VARCHAR(50) NOT NULL DEFAULT 'PENDENTE',
                         cliente_nome VARCHAR(255),
                         created_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,
                         updated_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP
);

CREATE INDEX idx_pedidos_produto_id ON pedidos(produto_id);
CREATE INDEX idx_pedidos_status ON pedidos(status);
CREATE INDEX idx_pedidos_created_at ON pedidos(created_at);
