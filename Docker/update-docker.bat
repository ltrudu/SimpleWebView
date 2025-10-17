@echo off
echo Updating ImmersiveWebView Test website content...

REM Check if Docker is running
docker --version >nul 2>&1
if %ERRORLEVEL% neq 0 (
    echo ERROR: Docker is not installed or not running!
    echo Please install Docker Desktop and make sure it's running.
    pause
    exit /b 1
)

REM Check if container exists and is running
docker ps --filter "name=ImmersiveWebView" --filter "status=running" | findstr ImmersiveWebView >nul
if %ERRORLEVEL% neq 0 (
    echo ERROR: Container 'ImmersiveWebView' is not running!
    echo Please run setup-docker.bat first to start the container.
    pause
    exit /b 1
)

echo Container is running. Updating website content...

REM Copy updated files from WebSite folder to running container
docker cp WebSite/. ImmersiveWebView:/usr/local/apache2/htdocs/

if %ERRORLEVEL% equ 0 (
    echo.
    echo ===================================
    echo   Content updated successfully!
    echo ===================================
    echo.
    echo Your updated website is available at:
    for /f "tokens=2 delims==" %%a in ('findstr SERVER_PORT .env') do set PORT=%%a
    if not defined PORT set PORT=4000
    echo   http://localhost:%PORT%
    echo.
    echo The changes are now live in the running container.
    echo No restart required - refresh your browser to see updates.
    echo.
) else (
    echo ERROR: Failed to update website content!
    echo Check the error messages above.
)

pause