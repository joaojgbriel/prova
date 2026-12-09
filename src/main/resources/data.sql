-- Dados iniciais da Loja Web.
-- Só são inseridos quando a tabela produto está vazia (primeira execução).

INSERT INTO usuario (nome, email, senha, ativo) VALUES ('Carlos Lima', 'carlos@email.com', '123456', TRUE);
INSERT INTO usuario (nome, email, senha, ativo) VALUES ('Ana Beatriz Santos', 'ana@email.com', '123456', TRUE);
INSERT INTO usuario (nome, email, senha, ativo) VALUES ('Usuário Inativo', 'inativo@email.com', '123456', FALSE);

INSERT INTO produto (nome, descricao, preco, ativo, icone) VALUES ('Notebook', 'Notebook para trabalho e estudos.', 3500.00, TRUE, '💻');
INSERT INTO produto (nome, descricao, preco, ativo, icone) VALUES ('Mouse', 'Mouse óptico USB.', 80.00, TRUE, '🖱️');
INSERT INTO produto (nome, descricao, preco, ativo, icone) VALUES ('Teclado Mecânico', 'Teclado mecânico para produtividade.', 250.00, TRUE, '⌨️');
INSERT INTO produto (nome, descricao, preco, ativo, icone) VALUES ('Monitor', 'Monitor para estação de trabalho.', 1200.00, TRUE, '🖥️');
INSERT INTO produto (nome, descricao, preco, ativo, icone) VALUES ('Headset', 'Headset para aulas e reuniões.', 180.00, TRUE, '🎧');
