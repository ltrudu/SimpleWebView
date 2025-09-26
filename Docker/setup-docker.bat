@echo off
echo Setting up SimpleWebView Docker container...

REM Check if Docker is running
docker --version >nul 2>&1
if %ERRORLEVEL% neq 0 (
    echo ERROR: Docker is not installed or not running!
    echo Please install Docker Desktop and make sure it's running.
    pause
    exit /b 1
)

echo Docker detected successfully.

REM Read port from .env file
set PORT=4000
for /f "tokens=2 delims==" %%a in ('findstr SERVER_PORT .env 2^>nul') do set PORT=%%a

echo Using port: %PORT%

REM Stop and remove existing container if it exists
echo Stopping existing container if running...
docker stop SimpleWebView >nul 2>&1
docker rm SimpleWebView >nul 2>&1

REM Remove existing image if it exists to force rebuild
echo Removing existing image to force rebuild...
docker rmi simple_webview_test >nul 2>&1

REM Build the Docker image
echo Building Docker image...
docker build -t simple_webview_test .

if %ERRORLEVEL% neq 0 (
    echo ERROR: Failed to build Docker image!
    pause
    exit /b 1
)

REM Run the container
echo Starting container...
docker run -d --name SimpleWebView -p %PORT%:%PORT% -e PORT=%PORT% -v "%CD%\WebSite:/usr/local/apache2/htdocs" --restart unless-stopped simple_webview_test

REM Wait a moment for container to start
timeout /t 3 /nobreak >nul

REM Check if container is running
docker ps --filter "name=SimpleWebView" --filter "status=running" | findstr SimpleWebView >nul
if %ERRORLEVEL% neq 0 (
    echo WARNING: Container may not be running properly!
    echo Checking logs:
    docker logs SimpleWebView
    echo.
)

if %ERRORLEVEL% equ 0 (
    echo.
    echo ===================================
    echo   Setup completed successfully!
    echo ===================================
    echo.
    echo Your website is now running at:
    echo   http://localhost:%PORT%
    echo.
    echo Container name: SimpleWebView
    echo.
    echo Useful commands:
    echo   Stop container:    docker stop SimpleWebView
    echo   Start container:   docker start SimpleWebView
    echo   Remove container:  docker rm SimpleWebView
    echo   View logs:         docker logs SimpleWebView
    echo   Update content:    run update-docker.bat
    echo.
) else (
    echo ERROR: Failed to start the container!
    echo Check the error messages above.
)

pause