# Investments API - Carteira de Investimentos

Plataforma de gerenciamento de carteira de investimentos com arquitetura de **microserviços**, desenvolvida com Java 17, Spring Boot 3.2 e React 18.

## Arquitetura

```
Frontend (React) :3000 → API Gateway :8080 → auth-service :8081    [users_db]
                                            → investment-service :8082 [investments_db]
```

### Microserviços

| Serviço | Porta | Responsabilidade |
|---------|-------|-----------------|
| **api-gateway** | 8080 | Roteamento, validação JWT, CORS |
| **auth-service** | 8081 | Registro, login, geração de tokens JWT |
| **investment-service** | 8082 | CRUD de investimentos, cotações externas, simulação, WebSocket |
| **frontend** | 3000 | Interface React com atualização em tempo real |

## Tecnologias Utilizadas

### Backend
- **Java 17** + **Spring Boot 3.2.5**
- **Spring Cloud Gateway** - API Gateway reativo
- **Spring Security + JWT (jjwt 0.12.5)** - Autenticação stateless
- **Spring Data JPA** - Persistência e ORM
- **Spring WebSocket (STOMP)** - Preços em tempo real
- **PostgreSQL 16** - Banco de dados (um por serviço)
- **Lombok** + **Bean Validation**
- **SpringDoc OpenAPI (Swagger)**

### Frontend
- **React 18** + **Vite 6**
- **@stomp/stompjs** - Cliente WebSocket
- **CSS puro** (sem frameworks)

### Infraestrutura
- **Docker Compose** - Orquestração de 6 containers
- **Nginx** - Servidor do frontend em produção
- **Multi-stage Docker builds** - Imagens otimizadas

## Estrutura do Projeto

```
investments-api/
├── api-gateway/               # Spring Cloud Gateway + filtro JWT
│   └── filter/JwtAuthFilter   # Valida JWT, injeta X-User-Id header
├── auth-service/              # Autenticação e usuários
│   ├── controller/AuthController
│   ├── security/JwtService
│   └── config/DataLoader      # Seed: admin/123456
├── investment-service/        # Investimentos e cotações
│   ├── controller/InvestmentController
│   ├── controller/SimulationController
│   ├── service/InvestmentService
│   ├── service/SimulationService      # Variações ±2% a cada 10s
│   ├── service/PriceSchedulerService  # BRAPI + CoinGecko a cada 5min
│   ├── service/BrapiService           # Cotações ações B3
│   ├── service/CoinGeckoService       # Cotações criptomoedas
│   └── config/WebSocketConfig         # STOMP /topic/prices
├── frontend/                  # React SPA
│   ├── src/api/               # Chamadas REST + auth headers
│   ├── src/components/        # Dashboard, InvestmentList, AuthPage...
│   ├── src/hooks/useWebSocket # Atualização em tempo real
│   └── src/context/AuthContext
└── docker-compose.yml         # 6 containers
```

## Endpoints da API

### Autenticação (auth-service)

| Método | Endpoint | Descrição | Auth |
|--------|----------|-----------|------|
| `POST` | `/auth/register` | Registrar novo usuário | Livre |
| `POST` | `/auth/login` | Login (retorna JWT) | Livre |
| `GET` | `/auth/validate` | Validar token JWT | Livre |

### Investimentos (investment-service)

| Método | Endpoint | Descrição | Auth |
|--------|----------|-----------|------|
| `POST` | `/investments` | Cadastrar novo ativo | JWT |
| `GET` | `/investments` | Listar ativos do usuário | JWT |
| `GET` | `/investments?type=ACAO` | Filtrar por tipo | JWT |
| `GET` | `/investments/{id}` | Buscar ativo por ID | JWT |
| `PUT` | `/investments/{id}` | Atualizar ativo | JWT |
| `PATCH` | `/investments/{id}/market-price` | Atualizar preço de mercado | JWT |
| `DELETE` | `/investments/{id}` | Remover ativo | JWT |
| `GET` | `/investments/summary` | Resumo consolidado da carteira | JWT |

### Simulação (investment-service)

| Método | Endpoint | Descrição | Auth |
|--------|----------|-----------|------|
| `POST` | `/simulation/start` | Ativar simulação (±2% a cada 10s) | Livre |
| `POST` | `/simulation/stop` | Desativar simulação | Livre |
| `GET` | `/simulation/status` | Status da simulação | Livre |

### WebSocket

| Endpoint | Protocolo | Descrição |
|----------|-----------|-----------|
| `/ws` | STOMP/SockJS | Conexão WebSocket |
| `/topic/prices` | STOMP Subscribe | Receber atualizações de preço |

## Tipos de Ativos

| Tipo | Descrição |
|------|-----------|
| `ACAO` | Ações da bolsa (B3) |
| `CRIPTO` | Criptomoedas |
| `FUNDO` | Fundos de Investimento |
| `RENDA_FIXA` | Títulos de renda fixa |
| `OUTRO` | Qualquer outro tipo |

## Como Rodar

### Pré-requisitos

- Docker e Docker Compose

### 1. Clonar e subir

```bash
git clone <url-do-repositorio>
cd investments-api
docker compose up --build
```

Isso cria **6 containers**:
- `auth-db` (PostgreSQL, porta 5433) - banco `users_db`
- `investments-db` (PostgreSQL, porta 5434) - banco `investments_db`
- `auth-service` (porta 8081)
- `investment-service` (porta 8082)
- `api-gateway` (porta 8080)
- `investments-frontend` (porta 3000)

### 2. Acessar

- **Frontend**: http://localhost:3000
- **Swagger auth-service**: http://localhost:8081/swagger-ui.html
- **Swagger investment-service**: http://localhost:8082/swagger-ui.html

### 3. Credenciais padrão

- **Usuário**: `admin`
- **Senha**: `123456`

### Resetar dados

```bash
docker compose down -v && docker compose up --build
```

## Exemplos de Uso

### Login

```bash
curl -X POST http://localhost:8080/auth/login \
  -H "Content-Type: application/json" \
  -d '{"username": "admin", "password": "123456"}'
```

### Cadastrar um ativo (com token)

```bash
curl -X POST http://localhost:8080/investments \
  -H "Content-Type: application/json" \
  -H "Authorization: Bearer <TOKEN>" \
  -d '{
    "type": "ACAO",
    "symbol": "BBAS3",
    "quantity": 100,
    "purchasePrice": 19.68,
    "purchaseDate": "2025-07-31"
  }'
```

### Resumo da carteira

```bash
curl http://localhost:8080/investments/summary \
  -H "Authorization: Bearer <TOKEN>"
```

### Ativar simulação de preços

```bash
curl -X POST http://localhost:8080/simulation/start
```

## Funcionalidades

- **Autenticação JWT** com registro e login de usuários
- **Carteira isolada por usuário** - cada usuário vê apenas seus investimentos
- **Cotações reais** via BRAPI (ações B3) e CoinGecko (criptomoedas) a cada 5 minutos
- **Simulação de mercado** com variações aleatórias de ±2% a cada 10 segundos
- **Atualização em tempo real** via WebSocket (STOMP) - dashboard atualiza automaticamente
- **API Gateway** centralizado com validação JWT e roteamento para microserviços
- **Bancos separados** por serviço (users_db e investments_db)
- **Cálculo de lucro/prejuízo** automático (valor absoluto e percentual)
- **Frontend React** responsivo com painel, lista de ativos e toggle de simulação
- **Swagger UI** disponível por serviço para documentação interativa

## Decisões de Arquitetura

1. **Microserviços**: Separação entre autenticação (auth-service) e lógica de negócio (investment-service), comunicando via API Gateway
2. **API Gateway (Spring Cloud Gateway)**: Ponto único de entrada, validação JWT centralizada, injeção de `X-User-Id` header para serviços downstream
3. **Banco por serviço**: Cada microserviço tem seu próprio PostgreSQL, seguindo o padrão Database per Service
4. **JWT com claim userId**: Token inclui `userId` permitindo o gateway extrair e propagar identidade sem chamada inter-serviço
5. **Investment sem Spring Security**: O investment-service confia nos headers do gateway, eliminando dependência de segurança duplicada
6. **BigDecimal para valores monetários**: Precisão adequada para cálculos financeiros
7. **WebSocket via Gateway**: Conexões STOMP são roteadas pelo gateway para o investment-service
