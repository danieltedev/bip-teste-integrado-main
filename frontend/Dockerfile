# ============================================
# Multi-stage Dockerfile para Frontend Angular
# ============================================

# Stage 1: Build da aplicação Angular
FROM node:18-alpine AS build

WORKDIR /app

# Copiar package.json e package-lock.json
COPY package*.json ./

# Instalar dependências (com cache npm)
RUN --mount=type=cache,target=/root/.npm \
    npm install --legacy-peer-deps

# Copiar código fonte
COPY . .

# Build de produção
RUN npm run build -- --configuration production

# Stage 2: Servir com Nginx
FROM nginx:1.25-alpine

# Copiar configuração customizada do Nginx
COPY nginx.conf /etc/nginx/nginx.conf

# Copiar arquivos buildados do Angular
COPY --from=build /app/dist/beneficio-frontend/browser /usr/share/nginx/html

# Expor porta 80
EXPOSE 80

# Health check
HEALTHCHECK --interval=30s --timeout=10s --start-period=10s --retries=3 \
  CMD wget --no-verbose --tries=1 --spider http://localhost:80 || exit 1

# Nginx já roda em foreground por padrão
CMD ["nginx", "-g", "daemon off;"]
