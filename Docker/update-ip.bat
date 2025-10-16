@echo off
setlocal enabledelayedexpansion

REM Check if running standalone or called from another script
if "%1"=="silent" (
    set "SILENT_MODE=1"
) else (
    echo Updating IP address in testpage.html...
)

REM Get the local IP address (Ethernet first, then Wi-Fi)
set "LOCAL_IP="

REM Try to get Ethernet IP first
for /f "tokens=2 delims=:" %%a in ('ipconfig ^| findstr /c:"IPv4 Address" ^| findstr /v "169.254"') do (
    set "IP_TEMP=%%a"
    set "IP_TEMP=!IP_TEMP:~1!"
    if not defined LOCAL_IP (
        set "LOCAL_IP=!IP_TEMP!"
    )
)

REM If no Ethernet IP found, try Wi-Fi
if not defined LOCAL_IP (
    for /f "tokens=2 delims=:" %%a in ('ipconfig ^| findstr /c:"IPv4 Address"') do (
        set "IP_TEMP=%%a"
        set "IP_TEMP=!IP_TEMP:~1!"
        if not defined LOCAL_IP (
            set "LOCAL_IP=!IP_TEMP!"
        )
    )
)

if not defined LOCAL_IP (
    echo ERROR: Could not detect local IP address!
    echo Please ensure you are connected to a network.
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
    pause
    exit /b 1
)

REM Create a temporary file for the updated content
set "TEMP_FILE=%HTML_FILE%.tmp"

REM Process the file line by line and replace IP addresses
(
    for /f "delims=" %%i in ('type "%HTML_FILE%"') do (
        set "LINE=%%i"

        REM Replace IP in CALLBACK_APP_URL query parameter (intent://www.immersivewebview.com/applinks/?URL=http://[IP]:port/...)
        echo !LINE! | findstr /c:"applinks/?URL=http://" >nul
        if !errorlevel! equ 0 (
            REM Use PowerShell for regex replacement
            for /f "delims=" %%r in ('powershell -command "$line = '!LINE!'; $line -replace '(applinks/\?URL=http://)([0-9]{1,3}\.[0-9]{1,3}\.[0-9]{1,3}\.[0-9]{1,3})(:[0-9]+)?', '${1}%LOCAL_IP%${3}'; Write-Output $line"') do (
                set "LINE=%%r"
            )
        )

        REM Replace IP in CALLBACK_APP_URL parameter (CALLBACK_APP_URL=http://[IP]:port/...)
        echo !LINE! | findstr /c:"CALLBACK_APP_URL=http://" >nul
        if !errorlevel! equ 0 (
            REM Use PowerShell for regex replacement
            for /f "delims=" %%r in ('powershell -command "$line = '!LINE!'; $line -replace '(CALLBACK_APP_URL=http://)([0-9]{1,3}\.[0-9]{1,3}\.[0-9]{1,3}\.[0-9]{1,3})(:[0-9]+)?', '${1}%LOCAL_IP%${3}'; Write-Output $line"') do (
                set "LINE=%%r"
            )
        )

        echo !LINE!
    )
) > "%TEMP_FILE%"

REM Replace the original file with the updated one
move /y "%TEMP_FILE%" "%HTML_FILE%" >nul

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
    pause
) else (
    echo Updated test page IP to: %LOCAL_IP%
)
