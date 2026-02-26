#!/bin/bash
# Script para configurar Git usando credenciais do arquivo .env

echo "=== Configurando Git ==="
echo ""

# Verificar se o arquivo .env existe
if [ ! -f .env ]; then
    echo "ERRO: Arquivo .env não encontrado!"
    echo "Por favor, copie .env.example para .env e configure suas credenciais."
    exit 1
fi

# Carregar variáveis do .env
export $(grep -v '^#' .env | xargs)

# Configurar nome e email
if [ -n "$GIT_USER_NAME" ]; then
    git config user.name "$GIT_USER_NAME"
    echo "Nome configurado: $GIT_USER_NAME"
fi

if [ -n "$GIT_USER_EMAIL" ]; then
    git config user.email "$GIT_USER_EMAIL"
    echo "Email configurado: $GIT_USER_EMAIL"
fi

# Configurar remote com token (se fornecido)
if [ -n "$GIT_TOKEN" ] && [ -n "$GIT_REMOTE_URL" ]; then
    # Extrair usuario e repo da URL
    GIT_USER=$(echo $GIT_REMOTE_URL | cut -d'/' -f4)
    GIT_REPO=$(echo $GIT_REMOTE_URL | cut -d'/' -f5)
    
    # Configurar remote com token na URL
    git remote set-url origin https://${GIT_TOKEN}@github.com/${GIT_USER}/${GIT_REPO} 2>/dev/null || \
    git remote add origin https://${GIT_TOKEN}@github.com/${GIT_USER}/${GIT_REPO}
    
    echo "Remote configurado com token"
fi

echo ""
echo "Configuração concluída!"
echo "Agora você pode fazer: git push -u origin main"
echo ""
