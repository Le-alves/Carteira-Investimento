-- Inicialização do banco de dados para API de Carteira de Investimentos
-- CSI607 - Sistemas WEB II

-- Criação do usuário e banco de dados (caso não existam)
CREATE DATABASE investment_portfolio_db OWNER portfolio_user;

-- Conecta ao banco criado
\c investment_portfolio_db;

-- Criação da tabela de investimentos (será gerenciada pelo Hibernate, mas mantida para referência)
-- CREATE TABLE IF NOT EXISTS tb_investments (
--     id UUID PRIMARY KEY DEFAULT gen_random_uuid(),
--     type INTEGER NOT NULL,
--     symbol VARCHAR(20) NOT NULL,
--     quantity DECIMAL(15,6) NOT NULL CHECK (quantity > 0),
--     purchase_price DECIMAL(15,2) NOT NULL CHECK (purchase_price > 0),
--     purchase_date DATE NOT NULL,
--     created_at TIMESTAMP WITH TIME ZONE DEFAULT CURRENT_TIMESTAMP,
--     updated_at TIMESTAMP WITH TIME ZONE DEFAULT CURRENT_TIMESTAMP,
--     active BOOLEAN DEFAULT true
-- );

-- Índices para otimização de consultas
-- CREATE INDEX IF NOT EXISTS idx_investments_type ON tb_investments(type);
-- CREATE INDEX IF NOT EXISTS idx_investments_symbol ON tb_investments(symbol);
-- CREATE INDEX IF NOT EXISTS idx_investments_active ON tb_investments(active);
-- CREATE INDEX IF NOT EXISTS idx_investments_purchase_date ON tb_investments(purchase_date);

-- Schema será criado automaticamente pelo Hibernate com ddl-auto: update
SELECT 'Banco de dados investment_portfolio_db inicializado com sucesso!' as status;