# ============================================
# Multi-stage Dockerfile - WildFly (EJB) + Spring Boot (Backend)
# ============================================

# ============================================
# Stage 1: Build - Compila EJB e Backend
# ============================================
FROM maven:3.9-eclipse-temurin-17-alpine AS build

WORKDIR /build

# Copiar POMs
COPY pom.xml .
COPY ejb-module/pom.xml ejb-module/
COPY backend-module/pom.xml backend-module/

# Download dependencies (com cache Maven)
RUN --mount=type=cache,target=/root/.m2 \
    mvn dependency:go-offline -B

# Copiar código fonte e buildar
COPY ejb-module/src ejb-module/src
COPY backend-module/src backend-module/src

RUN --mount=type=cache,target=/root/.m2 \
    mvn clean package -DskipTests -B

# ============================================
# Stage 2: WildFly - Servidor EJB
# ============================================
FROM quay.io/wildfly/wildfly:27.0.0.Final-jdk17 AS wildfly-ejb

# Adicionar PostgreSQL driver como módulo WildFly
USER root
RUN mkdir -p /opt/jboss/wildfly/modules/system/layers/base/org/postgresql/main
ADD https://jdbc.postgresql.org/download/postgresql-42.7.1.jar /opt/jboss/wildfly/modules/system/layers/base/org/postgresql/main/
RUN chown -R jboss:jboss /opt/jboss/wildfly/modules

USER jboss

# Copiar configurações WildFly
COPY --chown=jboss:jboss wildfly-module.xml /opt/jboss/wildfly/modules/system/layers/base/org/postgresql/main/module.xml
COPY --chown=jboss:jboss standalone.xml /opt/jboss/wildfly/standalone/configuration/

# Deploy EJB JAR
COPY --from=build --chown=jboss:jboss /build/ejb-module/target/*.jar /opt/jboss/wildfly/standalone/deployments/

EXPOSE 8080 4447 9990

HEALTHCHECK --interval=30s --timeout=10s --start-period=90s --retries=3 \
  CMD curl -f http://localhost:9990/health || exit 1

# ============================================
# Stage 3: Spring Boot Backend - Cliente EJB
# ============================================
FROM eclipse-temurin:17-jre-alpine AS spring-backend

WORKDIR /app

# Criar usuário não-root para segurança
RUN addgroup -S spring && adduser -S spring -G spring

# Copiar JAR compilado do stage anterior
COPY --from=build --chown=spring:spring /build/backend-module/target/*.jar app.jar

USER spring:spring

# Variáveis de ambiente
ENV SPRING_PROFILES_ACTIVE=docker
ENV SERVER_PORT=8080
ENV DB_HOST=db
ENV DB_PORT=5432
ENV DB_NAME=beneficiodb
ENV DB_USER=postgres
ENV DB_PASSWORD=postgres
ENV EJB_SERVER_HOST=ejb-server
ENV EJB_SERVER_PORT=4447

# Expor porta
EXPOSE 8080

# Health check
HEALTHCHECK --interval=30s --timeout=10s --start-period=60s --retries=3 \
  CMD wget --no-verbose --tries=1 --spider http://localhost:8080/actuator/health || exit 1

# Executar Spring Boot JAR
ENTRYPOINT ["java", \
    "-XX:+UseContainerSupport", \
    "-XX:MaxRAMPercentage=75.0", \
    "-Djava.security.egd=file:/dev/./urandom", \
    "-jar", \
    "app.jar"]
