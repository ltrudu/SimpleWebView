@echo off
echo Setting up ImmersiveWebView Docker container...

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

REM Update IP address in testpage.html
call update-ip.bat silent

REM Stop and remove existing container if it exists
echo Stopping existing container if running...
docker stop ImmersiveWebView >nul 2>&1
docker rm ImmersiveWebView >nul 2>&1

REM Remove existing image if it exists to force rebuild
echo Removing existing image to force rebuild...
docker rmi immersive_webview_test >nul 2>&1

REM Build the Docker image
echo Building Docker image...
docker build -t immersive_webview_test .

if %ERRORLEVEL% neq 0 (
    echo ERROR: Failed to build Docker image!
    pause
    exit /b 1
)

REM Run the container
echo Starting container...
docker run -d --name ImmersiveWebView -p %PORT%:%PORT% -e PORT=%PORT% -v "%CD%\WebSite:/usr/local/apache2/htdocs" --restart unless-stopped immersive_webview_test

REM Wait a moment for container to start
timeout /t 3 /nobreak >nul

REM Check if container is running
docker ps --filter "name=ImmersiveWebView" --filter "status=running" | findstr ImmersiveWebView >nul
if %ERRORLEVEL% neq 0 (
    echo WARNING: Container may not be running properly!
    echo Checking logs:
    docker logs ImmersiveWebView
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
    echo Container name: ImmersiveWebView
    echo.
    echo Useful commands:
    echo   Stop container:    docker stop ImmersiveWebView
    echo   Start container:   docker start ImmersiveWebView
    echo   Remove container:  docker rm ImmersiveWebView
    echo   View logs:         docker logs ImmersiveWebView
    echo   Update content:    run update-docker.bat
    echo.
) else (
    echo ERROR: Failed to start the container!
    echo Check the error messages above.
)

pause