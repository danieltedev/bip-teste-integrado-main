# Sistema de Gerenciamento de Benefícios

Sistema fullstack para gestão de benefícios com arquitetura em camadas.

## Visão Geral

Sistema completo de gerenciamento de benefícios implementado com arquitetura em três camadas, integrando Jakarta EE, Spring Boot e Angular.

## Arquitetura

### Camadas do Sistema

1. Frontend - Angular 17 com Material Design
2. Backend REST - Spring Boot acessando EJB remotamente
3. Camada de Negócio - EJB com lógica de negócio e acesso a dados
4. Banco de Dados - PostgreSQL

### Estrutura de Diretórios

```
bip-teste-integrado-main/
├── ejb-module/
│   ├── model/
│   ├── repository/
│   ├── validator/
│   └── BeneficioEjbService.java
├── backend-module/
│   ├── controller/
│   ├── service/
│   ├── dto/
│   ├── mapper/
│   ├── config/
│   └── exception/
├── frontend/
│   ├── core/
│   ├── shared/
│   └── features/
├── db/
│   ├── schema.sql
│   └── seed.sql
└── docker-compose.yml
```

## Tecnologias

### Backend
- Java 17
- Jakarta EE 10
- Spring Boot 2.7.18
- WildFly 27
- JPA/Hibernate
- PostgreSQL 15

### Frontend
- Angular 17
- TypeScript 5
- Angular Material 17
- RxJS 7

### Infraestrutura
- Docker
- Docker Compose
- Maven 3.9
- Nginx

## Instalação e Execução

### Docker

```bash
docker-compose up -d --build
```

### Acessos

- Frontend: http://localhost
- Backend API: http://localhost:8081/api/v1
- Swagger: http://localhost:8081/swagger-ui.html
- WildFly: http://localhost:8080
- PostgreSQL: localhost:5432

### Credenciais Padrão

- Banco de dados: postgres / postgres
- WildFly EJB: admin / admin123

## API Endpoints

### Benefícios

```
GET    /api/v1/beneficios
GET    /api/v1/beneficios?apenasAtivos=true
GET    /api/v1/beneficios/{id}
GET    /api/v1/beneficios/buscar?nome={nome}
POST   /api/v1/beneficios
PUT    /api/v1/beneficios/{id}
PATCH  /api/v1/beneficios/{id}/desativar
DELETE /api/v1/beneficios/{id}
POST   /api/v1/beneficios/transferir
GET    /api/v1/beneficios/estatisticas
```

### Exemplos de Requisições

Criar benefício:
```json
POST /api/v1/beneficios
{
  "nome": "Vale Alimentação",
  "valor": 500.00,
  "ativo": true
}
```

Transferir valor:
```json
POST /api/v1/beneficios/transferir
{
  "fromId": 1,
  "toId": 2,
  "amount": 100.00
}
```

## Funcionalidades

### Dashboard
- Total de benefícios ativos
- Valor total acumulado
- Média de valores
- Estatísticas gerais

### Gestão de Benefícios
- Listagem com filtros
- Criação de novos benefícios
- Edição de benefícios existentes
- Desativação de benefícios
- Exclusão de benefícios
- Busca por nome

### Transferências
- Transferência de valores entre benefícios
- Validação de saldo suficiente
- Preview de saldos finais
- Confirmação de operação

## Validações Implementadas

1. Valores positivos
2. Saldo suficiente para transferências
3. IDs válidos e distintos
4. Benefícios existentes
5. Benefícios ativos
6. Lock pessimista para concorrência

## Configuração

### Profiles Spring Boot

- default: H2 em memória
- docker: PostgreSQL no Docker

### Variáveis de Ambiente

Backend:
```
SPRING_PROFILES_ACTIVE=docker
EJB_SERVER_HOST=ejb-server
EJB_SERVER_PORT=8080
DB_HOST=db
DB_PORT=5432
DB_NAME=beneficiodb
DB_USER=postgres
DB_PASSWORD=postgres
```

## Comandos Docker

### Gestão de Containers

```bash
docker-compose up -d
docker-compose down
docker-compose logs -f
docker-compose ps
docker-compose restart backend
docker-compose down -v
```

### Verificar Logs

```bash
docker logs bip-backend
docker logs bip-ejb-server
docker logs bip-frontend
docker logs bip-postgres
```

### Acessar Containers

```bash
docker exec -it bip-backend sh
docker exec -it bip-ejb-server bash
docker exec -it bip-postgres psql -U postgres
```

## Build Manual

### Backend

```bash
mvn clean install
cd backend-module
mvn spring-boot:run
```

### EJB Module

```bash
cd ejb-module
mvn clean package
```

### Frontend

```bash
cd frontend
npm install
ng serve
```

## Testes

### Backend

```bash
mvn test
mvn verify
```

### Frontend

```bash
cd frontend
npm test
npm run e2e
```

## Troubleshooting

### Backend não conecta ao EJB

Verificar se WildFly está rodando:
```bash
docker ps | grep ejb
docker logs bip-ejb-server
```

Testar conectividade:
```bash
docker exec bip-backend wget -q --spider http://ejb-server:8080
```

### Frontend não carrega dados

Verificar API:
```bash
curl http://localhost:8081/actuator/health
curl http://localhost:8081/api/v1/beneficios
```

### Porta em uso

Windows:
```bash
netstat -ano | findstr :8080
```

Linux:
```bash
lsof -i :8080
```

### Limpar ambiente

```bash
docker-compose down -v
docker system prune -a
docker volume prune
```

## Estrutura do Banco de Dados

### Tabela beneficio

```sql
CREATE TABLE beneficio (
    id BIGSERIAL PRIMARY KEY,
    nome VARCHAR(100) NOT NULL,
    valor DECIMAL(19,2) NOT NULL CHECK (valor >= 0),
    ativo BOOLEAN NOT NULL DEFAULT true,
    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    updated_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP
);
```

## Padrões de Design

- Strategy Pattern: Sistema de validações
- DTO Pattern: Separação de camadas
- Repository Pattern: Acesso a dados
- Mapper Pattern: Conversão de objetos
- Factory Pattern: Criação de validadores

## Segurança

- Validação de entrada em todas as camadas
- Prepared statements para SQL
- CORS configurado
- Headers de segurança no Nginx
- Usuário não-root nos containers

## Performance

- Lock pessimista para transações
- Connection pooling configurado
- Lazy loading no JPA
- Gzip compression no Nginx
- Cache de dependências no Docker

## Observabilidade

- Logs estruturados
- Health checks configurados
- Métricas Spring Actuator
- Swagger para documentação

## Desenvolvimento

### Pré-requisitos

- JDK 17
- Maven 3.8+
- Node.js 18+
- Docker Desktop
- PostgreSQL 15

### Setup Local

```bash
git clone [repository]
cd bip-teste-integrado-main
docker-compose up -d db
mvn clean install
cd backend-module && mvn spring-boot:run &
cd frontend && npm install && ng serve
```

## Manutenção

### Backup do Banco

```bash
docker exec bip-postgres pg_dump -U postgres beneficiodb > backup.sql
```

### Restaurar Backup

```bash
cat backup.sql | docker exec -i bip-postgres psql -U postgres -d beneficiodb
```

### Atualizar Dependências

```bash
mvn versions:display-dependency-updates
cd frontend && npm outdated
```

## Limitações Conhecidas

- Sem autenticação implementada
- Sem cache de dados
- Sem paginação na lista de benefícios
- Sem auditoria de operações
- Sem testes de carga

## Roadmap Futuro

- Implementar autenticação JWT
- Adicionar cache Redis
- Implementar paginação
- Adicionar auditoria
- Implementar testes E2E
- CI/CD pipeline
- Monitoramento com Prometheus
- Logs centralizados

## Contato e Suporte

Para questões técnicas, consulte a documentação completa ou os logs do sistema.

Data: 26 de Fevereiro de 2026
