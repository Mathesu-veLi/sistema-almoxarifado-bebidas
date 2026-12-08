-- Dados de demonstração para o banco H2 (adaptado do seed.sql MySQL)
-- Execute após o schema-h2.sql.

-- Usuarios (admin padrao: login admin / senha admin)
-- senha_hash e BCrypt de "admin" e "User@123" (rounds=10)
INSERT INTO usuarios (id, nome, login, senha_hash, ativo) VALUES
(1, 'Administrador', 'admin', '$2b$10$cOeBRhg3g5O.ZppfuzbF5ue.Ml8XNphozPVVZhfi55Ygduoxf36Ra', 1),
(2, 'Usuario Teste', 'usuario', '$2b$10$ZkLy0N4HWkmOwKIKnJf6muqu6Yit6/m8qA5wuPdV20RjFhe7Cmz7W', 1);

-- Setores
INSERT INTO setores (id, nome, descricao, ativo) VALUES
(1, 'Producao', 'Setor de engarrafamento e rotulagem', 1),
(2, 'Expedicao', 'Setor de expedição de produtos acabados', 1),
(3, 'Estoque', 'Setor de estoque geral de insumos', 1);

-- Fornecedores
INSERT INTO fornecedores (id, nome, cnpj, telefone, ativo) VALUES
(1, 'Bebidas S.A.', '12345678000190', '11999990000', 1),
(2, 'Copos & Tampas LTDA', '98765432000180', '11888880000', 1);

-- Insumos
-- quantidade_atual reflete o saldo após as movimentações abaixo
INSERT INTO insumos (id, nome, unidade_medida, quantidade_atual, estoque_minimo, fornecedor_id, ativo) VALUES
(1, 'Garrafa PET 600ml', 'UN', 70, 20, 1, 1),
(2, 'Rotulo Cerveja 600ml', 'UN', 500, 100, 1, 1),
(3, 'Gas CO2', 'KG', 50, 10, 1, 1),
(4, 'Agua Mineral', 'L', 200, 50, 1, 1),
(5, 'Tampinha Plastica', 'UN', 1000, 200, 2, 1);

-- Movimentações (saldo_anterior e saldo_atual conferem com a quantidade_atual)
-- Garrafa PET 600ml: entrada de 100, saída de 30 -> saldo 70
INSERT INTO movimentacoes (id, insumo_id, tipo, quantidade, setor_id, usuario_id, data_movimentacao, data_registro, lote, validade, saldo_anterior, saldo_atual) VALUES
(1, 1, 'ENTRADA', 100, NULL, 1, '2026-01-10', '2026-01-10 08:00:00', 'LOTE-202601-A', '2027-01-10', 0, 100),
(2, 1, 'SAIDA', 30, 1, 2, '2026-01-15', '2026-01-15 09:30:00', NULL, NULL, 100, 70);

-- Rotulo Cerveja 600ml: entrada de 500 -> saldo 500
INSERT INTO movimentacoes (id, insumo_id, tipo, quantidade, setor_id, usuario_id, data_movimentacao, data_registro, lote, validade, saldo_anterior, saldo_atual) VALUES
(3, 2, 'ENTRADA', 500, NULL, 1, '2026-01-10', '2026-01-10 08:15:00', 'LOTE-ROT-202601', '2027-01-10', 0, 500);

-- Gas CO2: entrada de 50 kg -> saldo 50
INSERT INTO movimentacoes (id, insumo_id, tipo, quantidade, setor_id, usuario_id, data_movimentacao, data_registro, lote, validade, saldo_anterior, saldo_atual) VALUES
(4, 3, 'ENTRADA', 50, NULL, 1, '2026-01-10', '2026-01-10 08:30:00', 'LOTE-CO2-202601', '2026-07-10', 0, 50);

-- Agua Mineral: entrada de 200 L -> saldo 200
INSERT INTO movimentacoes (id, insumo_id, tipo, quantidade, setor_id, usuario_id, data_movimentacao, data_registro, lote, validade, saldo_anterior, saldo_atual) VALUES
(5, 4, 'ENTRADA', 200, NULL, 1, '2026-01-10', '2026-01-10 08:45:00', 'LOTE-AGU-202601', '2027-01-10', 0, 200);

-- Tampinha Plastica: entrada de 1000 -> saldo 1000
INSERT INTO movimentacoes (id, insumo_id, tipo, quantidade, setor_id, usuario_id, data_movimentacao, data_registro, lote, validade, saldo_anterior, saldo_atual) VALUES
(6, 5, 'ENTRADA', 1000, NULL, 1, '2026-01-10', '2026-01-10 09:00:00', 'LOTE-TAM-202601', NULL, 0, 1000);

-- Reinicia os contadores de identity: o seed insere com ids explicitos e o H2
-- nao avanca a sequence, entao o primeiro INSERT sem id colidiria com o id 1.
ALTER TABLE usuarios      ALTER COLUMN id RESTART WITH 3;
ALTER TABLE setores       ALTER COLUMN id RESTART WITH 4;
ALTER TABLE fornecedores  ALTER COLUMN id RESTART WITH 3;
ALTER TABLE insumos       ALTER COLUMN id RESTART WITH 6;
ALTER TABLE movimentacoes ALTER COLUMN id RESTART WITH 7;
