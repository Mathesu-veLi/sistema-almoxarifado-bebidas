-- Criação do banco (H2)
-- Adaptado do schema MySQL original (Entregaveis/banco/schema.sql)
-- H2 não suporta: CREATE DATABASE/USE, ENUM, DELIMITER, stored functions,
-- triggers com SIGNAL, TIMESTAMP(6) com precisão de microssegundos e
-- fuso horário nativo dessa forma. As validações de RN-02, RN-06, RN-07,
-- RN-11 e RN-13 que estavam em triggers/funções continuam aplicadas no
-- Service Java (camada de negócio).

DROP TABLE IF EXISTS movimentacoes;
DROP TABLE IF EXISTS insumos;
DROP TABLE IF EXISTS fornecedores;
DROP TABLE IF EXISTS setores;
DROP TABLE IF EXISTS usuarios;

CREATE TABLE usuarios (
    id          BIGINT       NOT NULL AUTO_INCREMENT,
    nome        VARCHAR(150) NOT NULL,
    login       VARCHAR(50)  NOT NULL,
    senha_hash  VARCHAR(255) NOT NULL,               -- BCrypt, nunca senha em texto puro
    ativo       TINYINT      NOT NULL DEFAULT 1,
    PRIMARY KEY (id),
    CONSTRAINT uk_usuarios_login UNIQUE (login),
    CONSTRAINT ck_usuarios_ativo CHECK (ativo IN (0,1))
);

CREATE TABLE setores (
    id         BIGINT       NOT NULL AUTO_INCREMENT,
    nome       VARCHAR(150) NOT NULL, -- Nome unico APENAS entre os setores ativos: garantido pelo Service
                                       -- (decisao da equipe); o banco nao tem indice unico para isso.
    descricao  VARCHAR(255) NULL,
    ativo      TINYINT      NOT NULL DEFAULT 1,
    PRIMARY KEY (id),
    KEY idx_setores_nome_ativo (nome, ativo),
    CONSTRAINT ck_setores_ativo CHECK (ativo IN (0,1))
);

CREATE TABLE fornecedores (
    id        BIGINT       NOT NULL AUTO_INCREMENT,
    nome      VARCHAR(150) NOT NULL,
    cnpj      CHAR(14)     NOT NULL,                 -- 14 digitos, sem mascara
    telefone  VARCHAR(20)  NULL,
    ativo     TINYINT      NOT NULL DEFAULT 1,
    PRIMARY KEY (id),
    CONSTRAINT uk_fornecedores_cnpj UNIQUE (cnpj),
    CONSTRAINT ck_fornecedores_ativo CHECK (ativo IN (0,1)),
    KEY idx_fornecedores_nome (nome)
);

CREATE TABLE insumos (
    id               BIGINT       NOT NULL AUTO_INCREMENT,
    nome             VARCHAR(150) NOT NULL,
    unidade_medida   VARCHAR(10)  NOT NULL CHECK (unidade_medida IN ('UN','KG','L')), -- UN -> quantidades inteiras; KG/L -> ate 3 casas decimais.
    quantidade_atual DECIMAL(15,3) NOT NULL DEFAULT 0,
    estoque_minimo   DECIMAL(15,3) NOT NULL,          -- alerta quando quantidade_atual <= estoque_minimo
    fornecedor_id    BIGINT       NOT NULL,
    ativo            TINYINT      NOT NULL DEFAULT 1,
    PRIMARY KEY (id),
    KEY idx_insumos_nome_ativo (ativo, nome),        -- WHERE ativo = 1 ORDER BY nome sai do indice, sem filesort
    KEY idx_insumos_fornecedor (fornecedor_id),
    CONSTRAINT fk_insumos_fornecedor
        FOREIGN KEY (fornecedor_id) REFERENCES fornecedores (id)
        ON DELETE RESTRICT
        ON UPDATE RESTRICT,
    CONSTRAINT ck_insumos_ativo      CHECK (ativo IN (0,1)),
    CONSTRAINT ck_insumos_saldo      CHECK (quantidade_atual >= 0),   -- RN-01/RN-03
    CONSTRAINT ck_insumos_minimo     CHECK (estoque_minimo >= 0),
    CONSTRAINT ck_insumos_un_inteira CHECK (unidade_medida <> 'UN'    -- RN-02: UN = quantidades inteiras
                                        OR (quantidade_atual = FLOOR(quantidade_atual)
                                            AND estoque_minimo = FLOOR(estoque_minimo)))
);

CREATE TABLE movimentacoes (
    id                BIGINT       NOT NULL AUTO_INCREMENT,
    insumo_id         BIGINT       NOT NULL,
    tipo              VARCHAR(10)  NOT NULL CHECK (tipo IN ('ENTRADA','SAIDA')),
    quantidade        DECIMAL(15,3) NOT NULL,
    setor_id          BIGINT       NULL, -- obrigatorio em SAIDA (setor ativo); opcional em ENTRADA;
    usuario_id        BIGINT       NOT NULL,         -- vem do JWT, nunca do corpo
    data_movimentacao DATE         NOT NULL,
    -- TIMESTAMP guarda o instante; H2 nao tem TIMESTAMP WITH TIME ZONE nativo
    -- com a mesma semântica do MySQL. A aplicacao grava OffsetDateTime com fuso -03:00.
    data_registro     TIMESTAMP    NOT NULL DEFAULT CURRENT_TIMESTAMP,
    lote              VARCHAR(50)  NULL, -- lote/validade: opcionais, apenas em ENTRADA, sem saldo por lote.
    validade          DATE         NULL,
    saldo_anterior    DECIMAL(15,3) NOT NULL,
    saldo_atual       DECIMAL(15,3) NOT NULL,
    PRIMARY KEY (id),
    KEY idx_mov_insumo_registro (insumo_id, data_registro),
    KEY idx_mov_registro_id (data_registro DESC, id DESC), -- ordenacao padrao do historico
    KEY idx_mov_data (data_movimentacao),
    KEY idx_mov_setor (setor_id),
    KEY idx_mov_usuario (usuario_id),
    KEY idx_mov_tipo_data (tipo, data_registro),
    CONSTRAINT fk_movimentacoes_insumo
        FOREIGN KEY (insumo_id) REFERENCES insumos (id)
        ON DELETE RESTRICT
        ON UPDATE RESTRICT,
    CONSTRAINT fk_movimentacoes_usuario
        FOREIGN KEY (usuario_id) REFERENCES usuarios (id)
        ON DELETE RESTRICT
        ON UPDATE RESTRICT,
    CONSTRAINT fk_movimentacoes_setor
        FOREIGN KEY (setor_id) REFERENCES setores (id)
        ON DELETE RESTRICT
        ON UPDATE RESTRICT,
    CONSTRAINT ck_mov_quantidade        CHECK (quantidade > 0),                  -- RN-02
    CONSTRAINT ck_mov_saldo_anterior    CHECK (saldo_anterior >= 0),             -- RN-03
    CONSTRAINT ck_mov_saldo_atual       CHECK (saldo_atual >= 0),                -- RN-03
    CONSTRAINT ck_mov_setor_saida       CHECK (tipo = 'ENTRADA'
                                         OR setor_id IS NOT NULL),                -- RN-06: SAIDA exige setor
    CONSTRAINT ck_mov_sem_lote_saida    CHECK (tipo = 'ENTRADA'
                                         OR (lote IS NULL AND validade IS NULL)), -- RN-06
    CONSTRAINT ck_mov_validade          CHECK (validade IS NULL
                                         OR validade >= data_movimentacao),
    CONSTRAINT ck_mov_saldo_calc        CHECK (                                  -- RN-05
        (tipo = 'ENTRADA' AND saldo_atual = saldo_anterior + quantidade) OR
        (tipo = 'SAIDA'   AND saldo_atual = saldo_anterior - quantidade))
);
