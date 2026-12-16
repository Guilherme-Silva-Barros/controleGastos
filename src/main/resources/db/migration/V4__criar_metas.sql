CREATE TABLE meta (
                      id BIGINT AUTO_INCREMENT PRIMARY KEY,
                      nome VARCHAR(80) NOT NULL,
                      valor_alvo DECIMAL(12,2) NOT NULL,
                      valor_guardado DECIMAL(12,2) NOT NULL,
                      prazo DATE NOT NULL
);
