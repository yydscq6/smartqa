@echo off
echo ===================================
echo SmartQA Development Environment
echo ===================================
echo.

echo [1/4] Starting Redis...
start /B D:\develop\redis\redis-server.exe
timeout /t 2 /nobreak > nul

echo [2/4] Starting Backend (Spring Boot)...
cd /d D:\develop\projects\smartqa
start "SmartQA Backend" cmd /k "set JAVA_HOME=D:\develop\jdk-21 && D:\develop\maven\bin\mvn.cmd spring-boot:run"
timeout /t 5 /nobreak > nul

echo [3/4] Starting Frontend (Vue3)...
cd /d D:\develop\projects\smartqa\frontend
start "SmartQA Frontend" cmd /k "npm run dev"
timeout /t 3 /nobreak > nul

echo [4/4] Opening browser...
start http://localhost:5173

echo.
echo ===================================
echo All services started!
echo ===================================
echo.
echo Backend:  http://localhost:8080/api
echo Frontend: http://localhost:5173
echo.
echo Press any key to exit...
pause > nul