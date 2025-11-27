@echo off
REM Payment Gateway - Quick Start Script (Windows)
REM This script helps you quickly start the application with Docker

echo ===================================
echo Payment Gateway - Quick Start
echo ===================================
echo.

REM Check if Docker is installed
docker --version >nul 2>&1
if %errorlevel% neq 0 (
    echo Error: Docker is not installed.
    echo Please install Docker Desktop from https://docs.docker.com/desktop/windows/install/
    pause
    exit /b 1
)

REM Check if Docker Compose is installed
docker-compose --version >nul 2>&1
if %errorlevel% neq 0 (
    echo Error: Docker Compose is not installed.
    echo Please install Docker Desktop which includes Docker Compose
    pause
    exit /b 1
)

echo Docker and Docker Compose are installed
echo.

REM Check if .env file exists
if not exist .env (
    echo .env file not found. Creating from .env.example...
    if exist .env.example (
        copy .env.example .env >nul
        echo .env file created. Please edit it with your credentials before continuing.
        echo.
        echo Required variables to configure:
        echo   - DB_PASSWORD ^(database password^)
        echo   - STRIPE_SECRET_KEY ^(your Stripe API key^)
        echo   - PAYMOB_API_KEY ^(your Paymob API key^)
        echo   - PAYMOB_CARD_INTEGRATION_ID
        echo   - PAYMOB_IFRAME_ID
        echo.
        pause
    ) else (
        echo Error: .env.example not found
        pause
        exit /b 1
    )
)

echo Environment file found
echo.

:menu
echo What would you like to do?
echo 1^) Start services ^(docker-compose up -d^)
echo 2^) Start services with logs ^(docker-compose up^)
echo 3^) Stop services ^(docker-compose down^)
echo 4^) Rebuild and start ^(docker-compose up --build -d^)
echo 5^) View logs ^(docker-compose logs -f^)
echo 6^) Check status ^(docker-compose ps^)
echo 7^) Exit
echo.
set /p choice="Enter your choice (1-7): "

if "%choice%"=="1" goto start_detached
if "%choice%"=="2" goto start_logs
if "%choice%"=="3" goto stop
if "%choice%"=="4" goto rebuild
if "%choice%"=="5" goto logs
if "%choice%"=="6" goto status
if "%choice%"=="7" goto end
echo Invalid choice
goto menu

:start_detached
echo.
echo Starting services in background...
docker-compose up -d
echo.
echo Services started!
echo.
echo Access points:
echo   - API: http://localhost:8080
echo   - Swagger UI: http://localhost:8080/swagger-ui.html
echo   - Health Check: http://localhost:8080/actuator/health
echo.
echo View logs: docker-compose logs -f
echo Stop services: docker-compose down
echo.
pause
goto menu

:start_logs
echo.
echo Starting services with logs...
echo Press Ctrl+C to stop
echo.
docker-compose up
goto menu

:stop
echo.
echo Stopping services...
docker-compose down
echo Services stopped
echo.
pause
goto menu

:rebuild
echo.
echo Rebuilding and starting services...
docker-compose up --build -d
echo.
echo Services rebuilt and started!
echo.
echo Access points:
echo   - API: http://localhost:8080
echo   - Swagger UI: http://localhost:8080/swagger-ui.html
echo.
pause
goto menu

:logs
echo.
echo Viewing logs (Press Ctrl+C to exit)...
docker-compose logs -f
goto menu

:status
echo.
echo Service Status:
docker-compose ps
echo.
pause
goto menu

:end
echo.
echo Goodbye!
exit /b 0



