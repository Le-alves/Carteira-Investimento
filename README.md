# API de Gerenciamento de Carteira de Investimentos

# CSI607 - Sistemas WEB II - 

## Descrição

Sistema completo para gerenciamento de carteira de investimentos com API RESTful desenvolvida em Spring Boot 3.x e interface web em React.js. O sistema permite aos usuários cadastrarem ativos financeiros, atualizarem informações, acompanharem saldos, obterem resumo da carteira e gerenciarem preços de mercado com cálculo de lucro/prejuízo.

## Tecnologias Utilizadas

### Backend
- **Java 17**
- **Spring Boot 3.5.6**
- **Spring Data JPA**
- **Spring Cloud Netflix Eureka**
- **PostgreSQL 17.6**
- **Docker & Docker Compose**
- **Maven**
- **Lombok**

### Frontend
- **React 19**
- **TypeScript**
- **Vite**
- **Tailwind CSS**
- **React Router DOM**
- **Axios**

## Arquitetura

### Estrutura de Camadas


br.edu.ufop.web.investments/
├── controller/     
├── service/        
├── repository/     
├── entity/         
├── dto/            
├── converter/      
├── usecase/        
├── enums/         
└── exception/     
```

### Tipos de Investimento Suportados

- `ACAO` - Ações da bolsa
- `CRIPTO` - Criptomoedas
- `FUNDO` - Fundos de Investimento
- `RENDA_FIXA` - Títulos de renda fixa
- `OUTRO` - Outros tipos de investimento


## Funcionalidades

### Backend API
- CRUD completo de investimentos
- Filtros por tipo de investimento
- Resumo da carteira com totais e estatísticas
- Atualização de preços de mercado com cálculo automático de lucro/prejuízo

### Frontend 

Interface web completa disponível em `http://localhost:3000`:

- Interface para gerenciamento
- Dashboard com resumo da carteira
- Filtros por tipo de investimento
- Cálculos de lucro/prejuízo


## Pré-requisitos

- Java 17+
- Node.js 18+
- Maven 3.8+
- Docker & Docker Compose

## Executar o Projeto

### 1. Clonar o repositório

```bash
git clone <repository-url>
cd investment-portfolio-api
```

### 2. Iniciar o banco de dados PostgreSQL

```bash
cd docker
docker-compose up -d
```

### 3. Verificar se o banco está rodando

```bash
docker-compose ps
```

### 3. Executar a aplicação backend

```bash
# Voltar ao diretório raiz
cd ..

# Executar com Maven
./mvnw spring-boot:run
```

### 4. Executar o frontend

```bash
# Em outro terminal, navegar para o frontend
cd investment-portfolio-frontend

# Instalar dependências
npm install

# Executar em modo desenvolvimento
npm run dev
```

### 5. Acessar o sistema

- **Frontend**: http://localhost:3000
- **API Backend**: http://localhost:8080
- **Documentação**: Ver arquivo `investments.rest` para exemplos

## Endpoints da API

### Base URL
```
http://localhost:8080/investments
```

### Endpoints Disponíveis

| Método | Endpoint | Descrição |
|--------|----------|-----------|
| POST | `/investments` | Cadastrar novo ativo |
| GET | `/investments` | Listar todos os ativos |
| GET | `/investments/{id}` | Buscar ativo específico |
| GET | `/investments?type=ACAO` | Filtrar ativos por tipo |
| PUT | `/investments/{id}` | Atualizar ativo existente |
| DELETE | `/investments/{id}` | Remover ativo |
| PATCH | `/investments/{id}/market-price` | Atualizar preço de mercado |
| GET | `/investments/summary` | Resumo da carteira |
| GET | `/investments/health` | Verificação de saúde |

### Exemplos de Uso

Veja os arquivos para exemplos detalhados:
- `investments.rest` - Endpoints básicos de CRUD
- `profit-loss-tests.rest` - Testes de cálculo de lucro/prejuízo

### Exemplo: Cadastrar Investimento
```json
POST /investments
{
  "type": "ACAO",
  "symbol": "PETR4",
  "quantity": 100,
  "purchasePrice": 25.50,
  "purchaseDate": "2025-01-15"
}
```

### Exemplo: Atualizar Preço de Mercado
```json
PATCH /investments/{id}/market-price
{
  "currentPrice": 28.75
}
```

## Configuração do Banco de Dados

### Parâmetros de Conexão

- **Host**: localhost
- **Porta**: 5433 (mapeada do container)
- **Database**: investment_portfolio_db
- **Usuário**: portfolio_user
- **Senha**: portfolio_password
- **Container**: investment-portfolio-database

### Scripts de Inicialização

O banco é automaticamente inicializado via Docker com o script `docker/init-database.sql`.

## Testes

### Executar testes unitários

```bash
./mvnw test
```

### Executar testes de integração

```bash
./mvnw verify
```


## Estrutura do Projeto

investment-portfolio/
├── investment-portfolio-api/     # Backend Spring Boot 3.x
│   ├── src/main/java/           # Código fonte Java
│   ├── docker/                  # Docker Compose e scripts
│   ├── investments.rest         # Testes de API
│   └── profit-loss-tests.rest   # Testes de lucro/prejuízo
└── investment-portfolio-frontend/ # Frontend React + TypeScript
    ├── src/components/          # Componentes React
    ├── src/pages/              # Páginas da aplicação
    ├── src/services/           # Serviços de API
    └── src/types/              # Interfaces TypeScript
```
Vídeo de Apresentação do projeto: 

https://youtu.be/rGNbK9XLnu0