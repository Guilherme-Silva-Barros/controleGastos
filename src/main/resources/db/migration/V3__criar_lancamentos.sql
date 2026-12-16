CREATE TABLE lancamento (
                            id BIGINT AUTO_INCREMENT PRIMARY KEY,
                            tipo VARCHAR(10) NOT NULL,
                            descricao VARCHAR(100) NOT NULL,
                            valor DECIMAL(12,2) NOT NULL,
                            data DATE NOT NULL,
                            repeticao VARCHAR(10) NOT NULL,
                            parcelas INT NOT NULL,
                            data_fim DATE NULL,
                            forma_pagamento VARCHAR(10) NOT NULL,
                            categoria_id BIGINT NULL,
                            usuario_id BIGINT NOT NULL,
                            FOREIGN KEY (categoria_id) REFERENCES categoria(id),
                            FOREIGN KEY (usuario_id) REFERENCES usuario(id)
);
