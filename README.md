# Sistema de Gerenciamento de Benefícios

Sistema fullstack integrado em camadas com correção de bugs críticos no EJB, implementando arquitetura limpa e design patterns modernos.

## Arquitetura

```
┌─────────────┐      ┌──────────────────┐      ┌─────────────┐      ┌──────────────┐
│   Angular   │ ───► │  Spring Boot API │ ───► │  EJB Layer  │ ───► │  PostgreSQL  │
│  (Frontend) │      │  (backend-module)│      │(ejb-module) │      │  (Database)  │
└─────────────┘      └──────────────────┘      └─────────────┘      └──────────────┘
     Port 4200              Port 8080           OpenEJB/WildFly         Port 5432
```

**Camadas:**
- Frontend: Angular 17 com standalone components e Material Design
- Backend: Spring Boot 3.2 com REST API
- EJB: Jakarta EE 10 com regras de negócio e validações
- Database: PostgreSQL 15 com suporte a H2 para testes

## Correção de Bugs Críticos

### Bug Original no EJB

```java
// ANTES - Permitia saldo negativo e race conditions
public void transfer(Long fromId, Long toId, BigDecimal amount) {
    Beneficio from = findById(fromId);
    Beneficio to = findById(toId);
    
    from.setValor(from.getValor().subtract(amount));  // Sem validação de saldo
    to.setValor(to.getValor().add(amount));
}
```

**Problemas identificados:**
- Permitia saldo negativo
- Race conditions (lost updates)
- Sem validação de benefícios ativos
- Sem verificação de IDs válidos

### Solução Implementada

```java
// DEPOIS - Com validações e locks
@Override
public void transfer(Long fromId, Long toId, BigDecimal amount) {
    // Lock pessimista para evitar lost updates
    Beneficio from = repository.findByIdWithLock(fromId);
    Beneficio to = repository.findByIdWithLock(toId);
    
    // Validações com Strategy Pattern
    if (!validator.podeTransferir(fromId, toId, amount, from, to)) {
        String motivo = validator.obterMotivoFalhaTransferencia(fromId, toId, amount, from, to);
        throw new IllegalStateException(motivo);
    }
    
    // Operação segura
    from.setValor(from.getValor().subtract(amount));
    to.setValor(to.getValor().add(amount));
    
    repository.save(from);
    repository.save(to);
}
```

**Correções aplicadas:**
- Lock pessimista (PESSIMISTIC_WRITE) para prevenir race conditions
- Validação de saldo suficiente
- Validação de benefícios ativos
- Validação de IDs válidos e diferentes
- Bean Validation para performance
- Strategy Pattern para validações extensíveis

## Design Patterns Implementados

### 1. Strategy Pattern (Validações)
```java
interface TransferenciaValidationRule {
    boolean isValid(...);
    String getErrorMessage();
}

// Implementações:
- SaldoSuficienteRule
- BeneficiosAtivosRule
- IdsValidosRule
- IdsDiferentesRule
- ValorPositivoRule
- BeneficiosExistemRule
```

### 2. Clean Architecture (Separação de Responsabilidades)
```
BeneficioEjbService (Orquestração e Transações)
    ├── BeneficioValidator (Regras de Negócio)
    └── BeneficioRepository (Acesso a Dados)
```

### 3. DTO Pattern
- Desacoplamento entre camadas
- Validações específicas por contexto
- Controle sobre serialização JSON

### 4. Mapper Pattern
- Conversão Entity ↔ DTO centralizada
- Testável isoladamente

## Estrutura do Projeto

```
bip-teste-integrado-main/
├── pom.xml                                    # Parent POM
├── ejb-module/                                # Camada de Negócio
│   ├── pom.xml
│   └── src/main/java/com/example/ejb/
│       ├── BeneficioEjbService.java           # EJB Stateless
│       ├── BeneficioEjbServiceRemote.java     # Interface remota
│       ├── model/
│       │   └── Beneficio.java                 # Entidade JPA
│       ├── repository/
│       │   └── BeneficioRepository.java       # Acesso a dados + Lock
│       └── validator/
│           ├── BeneficioValidator.java        # Coordenador
│           └── rule/                          # Strategy Pattern
│               └── *.java                     # Regras de validação
├── backend-module/                            # Camada REST API
│   ├── pom.xml
│   └── src/main/java/com/example/backend/
│       ├── BackendApplication.java            # Spring Boot App
│       ├── config/
│       │   ├── EjbConfiguration.java          # JNDI + OpenEJB
│       │   └── OpenApiConfiguration.java      # Swagger/OpenAPI
│       ├── controller/
│       │   └── BeneficioController.java       # REST endpoints
│       ├── service/
│       │   └── BeneficioService.java          # Integração EJB
│       ├── dto/
│       │   ├── BeneficioDTO.java
│       │   ├── TransferenciaDTO.java
│       │   └── ErrorResponseDTO.java
│       ├── mapper/
│       │   └── BeneficioMapper.java           # Entity ↔ DTO
│       └── exception/
│           └── GlobalExceptionHandler.java    # Tratamento erros
├── frontend/                                  # Camada de Apresentação
│   ├── src/app/
│   │   ├── core/                              # Services e Interceptors
│   │   ├── shared/                            # Componentes reutilizáveis
│   │   └── features/                          # Componentes de funcionalidade
│   │       ├── dashboard/
│   │       ├── beneficio-list/
│   │       ├── beneficio-form/
│   │       └── transferencia/
│   └── angular.json
├── db/
│   ├── schema.sql                             # DDL
│   └── seed.sql                               # Dados iniciais
└── docker-compose.yml                         # Orquestração Docker
```

## Endpoints REST

```
GET    /api/v1/beneficios                    - Listar todos
GET    /api/v1/beneficios?apenasAtivos=true  - Listar ativos
GET    /api/v1/beneficios/{id}               - Buscar por ID
GET    /api/v1/beneficios/buscar?nome=X      - Buscar por nome
POST   /api/v1/beneficios                    - Criar
PUT    /api/v1/beneficios/{id}               - Atualizar
PATCH  /api/v1/beneficios/{id}/desativar     - Desativar
DELETE /api/v1/beneficios/{id}               - Deletar
POST   /api/v1/beneficios/transferir         - Transferir (Bug corrigido)
GET    /api/v1/beneficios/estatisticas       - Estatísticas
```

## Tecnologias

**Backend:**
- Java 17 (LTS)
- Jakarta EE 10
- Spring Boot 3.2
- OpenEJB 9.1.2
- JPA/Hibernate
- PostgreSQL 15 / H2

**Frontend:**
- Angular 17.2.0 (standalone components)
- Angular Material 17.2.0
- RxJS 7.8.1
- TypeScript 5.3.3

**Tools:**
- Maven 3.9
- Docker & Docker Compose
- Swagger/OpenAPI 3.0

## Instalação e Execução

### Opção 1: Docker (Recomendado)

Inicia todos os serviços (Frontend + Backend + Database):

**Windows:**
```cmd
docker-start.bat
```

**Linux/Mac:**
```bash
chmod +x docker-start.sh
./docker-start.sh
```

**Serviços disponíveis:**
- Frontend: http://localhost
- Backend API: http://localhost:8080/api/v1
- Swagger UI: http://localhost:8080/swagger-ui.html
- Database: localhost:5432 (postgres/postgres)

### Opção 2: Execução Local

**Pré-requisitos:**
- Java 17+
- Maven 3.8+
- PostgreSQL 15+ (ou H2 in-memory)
- Node.js 18+
- Angular CLI 17+

**Build e execução:**

1. Compilar módulos:
```bash
mvn clean install
```

2. Executar backend:
```bash
cd backend-module
mvn spring-boot:run
```

3. Executar frontend:
```bash
cd frontend
npm install
npm start
```

**Acessar:**
- Frontend: http://localhost:4200
- Backend: http://localhost:8080
- Swagger: http://localhost:8080/swagger-ui.html

## Configuração

### Database

**PostgreSQL (Produção):**
```yaml
spring:
  datasource:
    url: jdbc:postgresql://localhost:5432/beneficiodb
    username: postgres
    password: postgres
```

**H2 (Desenvolvimento):**
```yaml
spring:
  datasource:
    url: jdbc:h2:mem:testdb
    username: sa
    password:
```

### Profiles

- `dev`: H2 in-memory
- `docker`: PostgreSQL no Docker
- `prod`: PostgreSQL em produção

Ativar profile:
```bash
mvn spring-boot:run -Dspring-boot.run.profiles=docker
```

## Testes

### Backend

```bash
# Testes unitários
mvn test

# Testes de integração
mvn integration-test

# Coverage
mvn jacoco:report
```

### Frontend

```bash
cd frontend

# Testes unitários
npm test

# Testes e2e
npm run e2e
```

## Docker

### Comandos

```bash
# Build e start
docker-compose up -d --build

# Ver logs
docker-compose logs -f

# Parar
docker-compose down

# Parar e limpar volumes
docker-compose down -v

# Rebuild específico
docker-compose build backend
docker-compose up -d backend
```

### Estrutura

- **db**: PostgreSQL 15-alpine com volume persistente
- **backend**: Spring Boot + EJB (multi-stage build)
- **frontend**: Angular + Nginx (multi-stage build)

**Features:**
- Multi-stage builds otimizados
- Health checks configurados
- Usuário não-root (segurança)
- Volume persistente para PostgreSQL
- Proxy reverso Nginx para API

## Validações Implementadas

1. **Saldo Suficiente**: `from.getValor() >= amount`
2. **Valores Positivos**: `amount > 0`
3. **IDs Válidos**: `fromId != null && toId != null`
4. **IDs Diferentes**: `!fromId.equals(toId)`
5. **Benefícios Existem**: `from != null && to != null`
6. **Benefícios Ativos**: `from.getAtivo() && to.getAtivo()`
7. **Lock Pessimista**: `LockModeType.PESSIMISTIC_WRITE`

## API Examples

### Criar Benefício

```bash
curl -X POST http://localhost:8080/api/v1/beneficios \
  -H "Content-Type: application/json" \
  -d '{
    "nome": "Vale Alimentação",
    "valor": 500.00,
    "ativo": true
  }'
```

### Transferir (Bug Corrigido)

```bash
curl -X POST http://localhost:8080/api/v1/beneficios/transferir \
  -H "Content-Type: application/json" \
  -d '{
    "fromId": 1,
    "toId": 2,
    "amount": 100.00
  }'
```

### Listar Ativos

```bash
curl http://localhost:8080/api/v1/beneficios?apenasAtivos=true
```

## Funcionalidades Frontend

**Dashboard:**
- Cards com estatísticas em tempo real
- Total de benefícios ativos
- Valor total em benefícios
- Valor médio por benefício

**Listagem:**
- Tabela Material com paginação
- Filtro "Apenas Ativos"
- Busca por nome
- Ações: Editar, Transferir, Desativar, Deletar

**Formulário:**
- Validações client-side
- Modo criar e editar
- Feedback de sucesso/erro

**Transferência:**
- Seleção origem/destino
- Preview de saldos finais
- Warning se saldo insuficiente
- Confirmação antes de executar

## Documentação Técnica

Para documentação detalhada sobre decisões arquiteturais, linha de pensamento e evolução do código, consulte:

```
DOCUMENTACAO_COMPLETA.txt
```

Contém:
- Análise do problema original
- Justificativa das decisões técnicas
- Evolução cronológica do código
- Aplicação de design patterns
- Otimizações de performance
- Roadmap de desenvolvimento

## Swagger/OpenAPI

A API está totalmente documentada com Swagger/OpenAPI 3.0.

**Acessar:**
- UI Interativa: http://localhost:8080/swagger-ui.html
- Spec JSON: http://localhost:8080/v3/api-docs

**Features:**
- Todos os endpoints documentados
- Exemplos realistas
- Validações visíveis
- Testável pelo navegador
- Exportável para Postman/Insomnia

## Troubleshooting

### Backend não inicia

```bash
# Verificar logs
docker-compose logs backend

# Verificar conectividade DB
docker exec -it bip-backend sh
ping db
```

### Frontend não carrega dados

```bash
# Verificar se backend está rodando
curl http://localhost:8080/actuator/health

# Ver logs do frontend
docker-compose logs frontend
```

### Porta já em uso

```bash
# Windows
netstat -ano | findstr :8080

# Linux/Mac
lsof -i :8080
```

## Licença

MIT License

## Autor

Desenvolvido como parte do desafio técnico BIP  
Data: 24 de Fevereiro de 2026
