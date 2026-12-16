CREATE TABLE categoria (
                           id BIGINT AUTO_INCREMENT PRIMARY KEY,
                           nome VARCHAR(60) NOT NULL UNIQUE
);

INSERT INTO categoria (nome) VALUES
                                 ('Moradia'),
                                 ('Mercado'),
                                 ('Transporte'),
                                 ('Saúde'),
                                 ('Lazer'),
                                 ('Contas da casa');