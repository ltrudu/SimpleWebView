@echo off
setlocal enabledelayedexpansion

REM Check if running standalone or called from another script
if "%1"=="silent" (
    set "SILENT_MODE=1"
) else (
    echo Updating IP address in testpage.html...
)

REM Get local IP using basic Windows commands
for /f "tokens=2 delims=:" %%a in ('ipconfig ^| findstr "IPv4" ^| findstr "192.168"') do (
    for /f "tokens=*" %%b in ("%%a") do set LOCAL_IP=%%b
)

REM Fallback to other private ranges if 192.168 not found
if "%LOCAL_IP%"=="" (
    for /f "tokens=2 delims=:" %%a in ('ipconfig ^| findstr "IPv4" ^| findstr "10\."') do (
        for /f "tokens=*" %%b in ("%%a") do set LOCAL_IP=%%b
    )
)

if "%LOCAL_IP%"=="" (
    echo ERROR: Could not detect local IP address!
    echo Please ensure you are connected to a physical network ^(Ethernet or Wi-Fi^).
    echo Virtual adapters and VPN tunnels are filtered out.
    echo If you are using a VPN, please disconnect it temporarily.
    if not defined SILENT_MODE pause
    exit /b 1
)

if not defined SILENT_MODE (
    echo Detected IP address: %LOCAL_IP%
)

REM Read the current testpage.html content
set "HTML_FILE=WebSite\testpage.html"

if not exist "%HTML_FILE%" (
    echo ERROR: File %HTML_FILE% not found!
    if not defined SILENT_MODE pause
    exit /b 1
)

REM Create a temporary PowerShell script for replacement
set "PS_SCRIPT=%TEMP%\update-ip-script.ps1"

(
echo $ip = '%LOCAL_IP%'
echo $content = Get-Content '%CD%\%HTML_FILE%' -Raw -Encoding UTF8
echo.
echo # Replace IP in applinks/?URL=http://[IP]:port/
echo $content = $content -replace '^(applinks/\?URL=http://^)^([0-9]{1,3}\.[0-9]{1,3}\.[0-9]{1,3}\.[0-9]{1,3}^)^(:[0-9]+^)?', "`${1}$ip`${3}"
echo.
echo # Process line by line to handle CALLBACK_APP_URL replacement
echo $lines = $content -split "`r?`n"
echo $newLines = foreach ^($line in $lines^) {
echo     if ^($line -match 'CALLBACK_APP_URL=http://' -and $line -notmatch 'www\.immersivewebview\.com'^) {
echo         $line -replace '^(CALLBACK_APP_URL=http://^)^([0-9]{1,3}\.[0-9]{1,3}\.[0-9]{1,3}\.[0-9]{1,3}^)^(:[0-9]+^)?', "`${1}$ip`${3}"
echo     } else {
echo         $line
echo     }
echo }
echo $content = $newLines -join "`r`n"
echo.
echo # Save the updated content
echo Set-Content '%CD%\%HTML_FILE%' -Value $content -Encoding UTF8 -NoNewline
) > "%PS_SCRIPT%"

REM Execute the PowerShell script
powershell -NoProfile -ExecutionPolicy Bypass -File "%PS_SCRIPT%"

REM Clean up the temporary script
del "%PS_SCRIPT%" >nul 2>&1

REM Add cache-busting comment to force browser refresh
echo. >> "%HTML_FILE%"
echo ^<!-- Cache bust: %date% %time% --^> >> "%HTML_FILE%"

REM Update the Docker container with new content
if not defined SILENT_MODE (
    echo.
    echo Updating Docker container...
)

REM Check if Docker container is running before updating
docker ps --filter "name=ImmersiveWebView" --filter "status=running" | findstr ImmersiveWebView >nul
if !errorlevel! equ 0 (
    REM Container is running, update it
    docker cp "%HTML_FILE%" ImmersiveWebView:/usr/local/apache2/htdocs/testpage.html >nul 2>&1
    if not defined SILENT_MODE (
        echo Docker container updated successfully.
    )
) else (
    if not defined SILENT_MODE (
        echo Docker container not running - skipping Docker update.
        echo Files updated locally. Run setup-docker.bat to start the container.
    )
)

if not defined SILENT_MODE (
    echo.
    echo ===================================
    echo   IP Address Updated Successfully!
    echo ===================================
    echo.
    echo Updated IP address to: %LOCAL_IP%
    echo File: %HTML_FILE%
    echo.
    echo The test page is now ready to use with your local network.
    echo.
    echo IMPORTANT: Clear your browser cache or use Ctrl+Shift+R to force refresh.
    echo.
    pause
) else (
    echo Updated test page IP to: %LOCAL_IP%
)
