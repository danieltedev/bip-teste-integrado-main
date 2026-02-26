@echo off
REM Script para configurar Git usando credenciais do arquivo .env

echo === Configurando Git ===
echo.

REM Verificar se o arquivo .env existe
if not exist .env (
    echo ERRO: Arquivo .env nao encontrado!
    echo Por favor, copie .env.example para .env e configure suas credenciais.
    pause
    exit /b 1
)

REM Ler variáveis do .env
for /f "tokens=1,2 delims==" %%a in (.env) do (
    if "%%a"=="GIT_USER_NAME" set GIT_USER_NAME=%%b
    if "%%a"=="GIT_USER_EMAIL" set GIT_USER_EMAIL=%%b
    if "%%a"=="GIT_REMOTE_URL" set GIT_REMOTE_URL=%%b
    if "%%a"=="GIT_TOKEN" set GIT_TOKEN=%%b
)

REM Configurar nome e email
if defined GIT_USER_NAME (
    git config user.name "%GIT_USER_NAME%"
    echo Nome configurado: %GIT_USER_NAME%
)

if defined GIT_USER_EMAIL (
    git config user.email "%GIT_USER_EMAIL%"
    echo Email configurado: %GIT_USER_EMAIL%
)

REM Configurar remote com token (se fornecido)
if defined GIT_TOKEN (
    if defined GIT_REMOTE_URL (
        REM Extrair usuario e repo da URL
        for /f "tokens=4,5 delims=/" %%a in ("%GIT_REMOTE_URL%") do (
            set GIT_USER=%%a
            set GIT_REPO=%%b
        )
        
        REM Configurar remote com token na URL
        git remote set-url origin https://%GIT_TOKEN%@github.com/%GIT_USER%/%GIT_REPO% 2>nul
        if errorlevel 1 (
            git remote add origin https://%GIT_TOKEN%@github.com/%GIT_USER%/%GIT_REPO%
        )
        echo Remote configurado com token
    )
)

echo.
echo Configuracao concluida!
echo Agora voce pode fazer: git push -u origin main
echo.
pause
