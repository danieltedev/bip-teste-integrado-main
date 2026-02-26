# BIP Teste Integrado - Backend Module

## 📋 Visão Geral

REST API desenvolvida com **Spring Boot 3.2.5** que consome o **EJB Module** para gerenciar benefícios.

## 🏗️ Arquitetura

```
Frontend → Spring Boot (REST API) → EJB (Business Logic) → PostgreSQL
```

## 📦 Estrutura

```
backend-module/
├── src/main/java/com/example/backend/
│   ├── BackendApplication.java          # Aplicação Spring Boot
│   ├── config/
│   │   └── EjbConfiguration.java        # Configuração JNDI/OpenEJB
│   ├── controller/
│   │   └── BeneficioController.java     # REST endpoints
│   ├── dto/
│   │   ├── BeneficioDTO.java            # DTO para Beneficio
│   │   ├── TransferenciaDTO.java        # DTO para transferências
│   │   └── ErrorResponseDTO.java        # DTO para erros
│   ├── exception/
│   │   └── GlobalExceptionHandler.java  # Tratamento global de exceções
│   ├── mapper/
│   │   └── BeneficioMapper.java         # Conversão Entity ↔ DTO
│   └── service/
│       └── BeneficioService.java        # Camada de serviço
├── src/main/resources/
│   └── application.yml                   # Configurações
└── pom.xml
```

## 🔌 Integração com EJB

### Opção 1: OpenEJB Embedded (Padrão)
```yaml
# application.yml já configurado
openejb:
  embedded:
    enabled: true
```

### Opção 2: WildFly Remoto
Alterar em `EjbConfiguration.java`:
```java
properties.setProperty(Context.INITIAL_CONTEXT_FACTORY, 
        "org.wildfly.naming.client.WildFlyInitialContextFactory");
properties.setProperty(Context.PROVIDER_URL, "http-remoting://localhost:8080");
```

## 🚀 Endpoints REST

### Listar Benefícios
```bash
GET /api/v1/beneficios?apenasAtivos=true
```

### Buscar por ID
```bash
GET /api/v1/beneficios/{id}
```

### Criar Benefício
```bash
POST /api/v1/beneficios
Content-Type: application/json

{
  "nome": "Vale Alimentação",
  "descricao": "Benefício mensal",
  "valor": 500.00,
  "ativo": true
}
```

### Atualizar Benefício
```bash
PUT /api/v1/beneficios/{id}
Content-Type: application/json

{
  "nome": "Vale Alimentação",
  "valor": 600.00
}
```

### Transferir entre Benefícios
```bash
POST /api/v1/beneficios/transferir
Content-Type: application/json

{
  "fromId": 1,
  "toId": 2,
  "amount": 100.00
}
```

### Desativar Benefício
```bash
PATCH /api/v1/beneficios/{id}/desativar
```

### Deletar Benefício
```bash
DELETE /api/v1/beneficios/{id}
```

### Obter Estatísticas
```bash
GET /api/v1/beneficios/estatisticas
```

Resposta:
```json
{
  "quantidadeAtivos": 5,
  "valorTotal": 2500.00
}
```

## 🧪 Executar Testes

```bash
mvn test
```

## ▶️ Executar Aplicação

```bash
# Desenvolvimento
mvn spring-boot:run

# Produção
mvn clean package
java -jar target/backend-module-1.0.0-SNAPSHOT.jar
```

A aplicação estará disponível em: `http://localhost:8080`

## 📝 Validações

- ✅ Nome obrigatório (não vazio)
- ✅ Valor obrigatório e não negativo
- ✅ Transferência apenas entre benefícios ativos
- ✅ Saldo suficiente para transferência
- ✅ IDs diferentes para origem e destino

## 🔧 Configurações

Editar `application.yml`:
```yaml
server:
  port: 8080  # Alterar porta se necessário

logging:
  level:
    com.example: DEBUG  # Nível de log
```

## 📊 Tratamento de Erros

Todas as exceções retornam JSON padronizado:
```json
{
  "status": 400,
  "message": "Operação inválida",
  "details": "Saldo insuficiente",
  "timestamp": "2026-02-24T10:30:00",
  "path": "/api/v1/beneficios/transferir"
}
```

## 🔗 Dependências Principais

- Spring Boot Web
- Spring Boot Validation
- OpenEJB Core & Client
- PostgreSQL Driver
- Lombok
- JUnit & RestAssured (testes)
