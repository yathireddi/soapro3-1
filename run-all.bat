@echo off
echo =========================================================================
echo  Starting Student Course Enrollment & Payment Microservices Architecture
echo =========================================================================

echo Starting Eureka Discovery Server (Port 8761)...
start "Eureka Server [8761]" cmd /k "cd /d %~dp0eureka-server && if exist target\eureka-server-1.0.0.jar (java -jar target\eureka-server-1.0.0.jar) else (mvn spring-boot:run)"
timeout /t 10 /nobreak

echo Starting Auth Service (Port 8081)...
start "Auth Service [8081]" cmd /k "cd /d %~dp0auth-service && if exist target\auth-service-1.0.0.jar (java -jar target\auth-service-1.0.0.jar) else (mvn spring-boot:run)"

echo Starting Course Service (Port 8082)...
start "Course Service [8082]" cmd /k "cd /d %~dp0course-service && if exist target\course-service-1.0.0.jar (java -jar target\course-service-1.0.0.jar) else (mvn spring-boot:run)"

echo Starting Enrollment Service (Port 8083)...
start "Enrollment Service [8083]" cmd /k "cd /d %~dp0enrollment-service && if exist target\enrollment-service-1.0.0.jar (java -jar target\enrollment-service-1.0.0.jar) else (mvn spring-boot:run)"

echo Starting Payment Service (Port 8084)...
start "Payment Service [8084]" cmd /k "cd /d %~dp0payment-service && if exist target\payment-service-1.0.0.jar (java -jar target\payment-service-1.0.0.jar) else (mvn spring-boot:run)"
timeout /t 10 /nobreak

echo Starting API Gateway (Port 8080)...
start "API Gateway [8080]" cmd /k "cd /d %~dp0api-gateway && if exist target\api-gateway-1.0.0.jar (java -jar target\api-gateway-1.0.0.jar) else (mvn spring-boot:run)"

echo =========================================================================
echo All microservices launched in separate console windows!
echo - Eureka Registry: http://localhost:8761
echo - API Gateway:     http://localhost:8080
echo =========================================================================
