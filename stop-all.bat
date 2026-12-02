@echo off
echo =========================================================================
echo  Stopping Student Course Enrollment & Payment Microservices
echo =========================================================================

echo Finding and terminating processes on ports 8761, 8080, 8081, 8082, 8083, 8084...
powershell -NoProfile -ExecutionPolicy Bypass -Command "Get-NetTCPConnection -LocalPort 8761, 8080, 8081, 8082, 8083, 8084 -ErrorAction SilentlyContinue | Select-Object -ExpandProperty OwningProcess -Unique | ForEach-Object { Stop-Process -Id $_ -Force -ErrorAction SilentlyContinue; Write-Host 'Stopped PID' $_ }"

echo Microservices stopped successfully.
pause
