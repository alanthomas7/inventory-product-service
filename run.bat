@echo off
REM Inventory Product Service - Helper Script

:menu
cls
echo ========================================
echo Inventory Product Service - Helper
echo ========================================
echo.
echo 1. Build Project
echo 2. Run Tests
echo 3. Start Service
echo 4. Build and Run
echo 5. Package JAR
echo 6. Clean Project
echo 7. View Swagger UI
echo 8. Exit
echo.
set /p choice=Enter your choice (1-8): 

if "%choice%"=="1" goto build
if "%choice%"=="2" goto test
if "%choice%"=="3" goto run
if "%choice%"=="4" goto buildrun
if "%choice%"=="5" goto package
if "%choice%"=="6" goto clean
if "%choice%"=="7" goto swagger
if "%choice%"=="8" goto end

echo Invalid choice. Please try again.
pause
goto menu

:build
echo.
echo Building project...
call mvn clean install
pause
goto menu

:test
echo.
echo Running tests...
call mvn test
pause
goto menu

:run
echo.
echo Starting service on port 8082...
echo Press Ctrl+C to stop
call mvn spring-boot:run
pause
goto menu

:buildrun
echo.
echo Building and starting service...
call mvn clean install
if %errorlevel% equ 0 (
    echo Build successful! Starting service...
    call mvn spring-boot:run
) else (
    echo Build failed!
)
pause
goto menu

:package
echo.
echo Packaging JAR...
call mvn package
pause
goto menu

:clean
echo.
echo Cleaning project...
call mvn clean
pause
goto menu

:swagger
echo.
echo Opening Swagger UI in browser...
start http://localhost:8082/swagger-ui.html
echo.
echo If service is not running, choose option 3 or 4 first.
pause
goto menu

:end
echo.
echo Goodbye!
exit
