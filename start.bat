@echo off
echo ===============================================
echo   BIP - Build e Start Completo
echo ===============================================
echo.

echo [1/5] Parando containers existentes...
docker-compose down -v
echo.

echo [2/5] Limpando build anterior...
mvn clean
echo.

echo [3/5] Compilando projeto (ejb + backend)...
mvn install -DskipTests
if %ERRORLEVEL% NEQ 0 (
    echo ERRO: Falha na compilacao!
    pause
    exit /b 1
)
echo.

echo [4/5] Buildando imagens Docker...
docker-compose build --no-cache
if %ERRORLEVEL% NEQ 0 (
    echo ERRO: Falha no build Docker!
    pause
    exit /b 1
)
echo.

echo [5/5] Iniciando containers...
docker-compose up -d
echo.

echo ===============================================
echo   Aguardando containers iniciarem...
echo ===============================================
timeout /t 10 /nobreak >nul

echo.
echo Verificando status dos containers:
docker-compose ps
echo.

echo ===============================================
echo   Verificando logs do EJB Server
echo ===============================================
timeout /t 5 /nobreak >nul
docker logs bip-ejb-server 2>&1 | findstr /i "deployed ejb"
echo.

echo ===============================================
echo   Sistema iniciado!
echo ===============================================
echo.
echo   - Frontend:      http://localhost:4200
echo   - Backend API:   http://localhost:8081
echo   - Swagger:       http://localhost:8081/swagger-ui.html
echo   - EJB Server:    http://localhost:8080
echo   - WildFly Admin: http://localhost:9990
echo   - Database:      localhost:5432
echo.
echo Para ver logs em tempo real:
echo   docker logs -f bip-backend
echo   docker logs -f bip-ejb-server
echo.
pause
