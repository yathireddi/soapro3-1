import json
import uuid

collection = {
    "info": {
        "_postman_id": "7f8b9c12-3456-7890-abcd-ef1234567890",
        "name": "Student Course Enrollment & Payment Microservices (SOA - Comprehensive & Audited)",
        "description": "Complete automated Postman collection covering all endpoints across Eureka, API Gateway, Auth Service, Course Service, Enrollment Service, and Payment Service. Includes positive workflows, negative edge cases, dynamic parameter fingerprint validation, fail-closed security, ownership verification, and trust-boundary status mutation checks.",
        "schema": "https://schema.getpostman.com/json/collection/v2.1.0/collection.json"
    },
    "variable": [
        {"key": "baseUrl", "value": "http://localhost:8080", "type": "string"},
        {"key": "eurekaUrl", "value": "http://localhost:8761", "type": "string"},
        {"key": "enrollmentDirectUrl", "value": "http://localhost:8083", "type": "string"},
        {"key": "paymentDirectUrl", "value": "http://localhost:8084", "type": "string"},
        {"key": "studentToken", "value": "", "type": "string"},
        {"key": "studentBToken", "value": "", "type": "string"},
        {"key": "adminToken", "value": "", "type": "string"},
        {"key": "testCourseId", "value": "1", "type": "string"},
        {"key": "testCoursePrice", "value": "299.99", "type": "string"},
        {"key": "enrollmentId", "value": "1", "type": "string"},
        {"key": "paymentId", "value": "1", "type": "string"},
        {"key": "activeIdempotencyKey", "value": "test-key-init", "type": "string"}
    ],
    "item": [
        {
            "name": "01 - Authentication & Token Lifecycle",
            "item": [
                {
                    "name": "1. Register Student A (Alice)",
                    "event": [{
                        "listen": "test",
                        "script": {
                            "exec": [
                                "pm.test('Status code is 201 Created or 409 Conflict', function () {",
                                "    pm.expect(pm.response.code).to.be.oneOf([201, 409]);",
                                "});"
                            ],
                            "type": "text/javascript"
                        }
                    }],
                    "request": {
                        "method": "POST",
                        "header": [{"key": "Content-Type", "value": "application/json"}],
                        "body": {
                            "mode": "raw",
                            "raw": "{\n    \"username\": \"alice_student\",\n    \"password\": \"password123\",\n    \"fullName\": \"Alice Smith\",\n    \"email\": \"alice@example.com\",\n    \"role\": \"ROLE_STUDENT\"\n}"
                        },
                        "url": {"raw": "{{baseUrl}}/api/auth/register", "host": ["{{baseUrl}}"], "path": ["api", "auth", "register"]}
                    }
                },
                {
                    "name": "2. Login Student A (Alice) - Capture JWT",
                    "event": [{
                        "listen": "test",
                        "script": {
                            "exec": [
                                "pm.test('Status code is 200 OK', function () {",
                                "    pm.response.to.have.status(200);",
                                "});",
                                "pm.test('JWT token returned and saved to studentToken variable', function () {",
                                "    var jsonData = pm.response.json();",
                                "    pm.expect(jsonData.token).to.not.be.empty;",
                                "    pm.collectionVariables.set('studentToken', jsonData.token);",
                                "});"
                            ],
                            "type": "text/javascript"
                        }
                    }],
                    "request": {
                        "method": "POST",
                        "header": [{"key": "Content-Type", "value": "application/json"}],
                        "body": {
                            "mode": "raw",
                            "raw": "{\n    \"email\": \"alice@example.com\",\n    \"password\": \"password123\"\n}"
                        },
                        "url": {"raw": "{{baseUrl}}/api/auth/login", "host": ["{{baseUrl}}"], "path": ["api", "auth", "login"]}
                    }
                },
                {
                    "name": "3. Register Student B (Bob)",
                    "event": [{
                        "listen": "test",
                        "script": {
                            "exec": [
                                "pm.test('Status code is 201 Created or 409 Conflict', function () {",
                                "    pm.expect(pm.response.code).to.be.oneOf([201, 409]);",
                                "});"
                            ],
                            "type": "text/javascript"
                        }
                    }],
                    "request": {
                        "method": "POST",
                        "header": [{"key": "Content-Type", "value": "application/json"}],
                        "body": {
                            "mode": "raw",
                            "raw": "{\n    \"username\": \"bob_student\",\n    \"password\": \"password123\",\n    \"fullName\": \"Bob Johnson\",\n    \"email\": \"bob@example.com\",\n    \"role\": \"ROLE_STUDENT\"\n}"
                        },
                        "url": {"raw": "{{baseUrl}}/api/auth/register", "host": ["{{baseUrl}}"], "path": ["api", "auth", "register"]}
                    }
                },
                {
                    "name": "4. Login Student B (Bob) - Capture JWT",
                    "event": [{
                        "listen": "test",
                        "script": {
                            "exec": [
                                "pm.test('Status code is 200 OK', function () {",
                                "    pm.response.to.have.status(200);",
                                "});",
                                "pm.test('JWT token captured for studentBToken', function () {",
                                "    var jsonData = pm.response.json();",
                                "    pm.expect(jsonData.token).to.not.be.empty;",
                                "    pm.collectionVariables.set('studentBToken', jsonData.token);",
                                "});"
                            ],
                            "type": "text/javascript"
                        }
                    }],
                    "request": {
                        "method": "POST",
                        "header": [{"key": "Content-Type", "value": "application/json"}],
                        "body": {
                            "mode": "raw",
                            "raw": "{\n    \"email\": \"bob@example.com\",\n    \"password\": \"password123\"\n}"
                        },
                        "url": {"raw": "{{baseUrl}}/api/auth/login", "host": ["{{baseUrl}}"], "path": ["api", "auth", "login"]}
                    }
                },
                {
                    "name": "5. Register Administrator (Admin)",
                    "event": [{
                        "listen": "test",
                        "script": {
                            "exec": [
                                "pm.test('Status code is 201 Created or 409 Conflict', function () {",
                                "    pm.expect(pm.response.code).to.be.oneOf([201, 409]);",
                                "});"
                            ],
                            "type": "text/javascript"
                        }
                    }],
                    "request": {
                        "method": "POST",
                        "header": [{"key": "Content-Type", "value": "application/json"}],
                        "body": {
                            "mode": "raw",
                            "raw": "{\n    \"username\": \"admin_user\",\n    \"password\": \"password123\",\n    \"fullName\": \"System Admin\",\n    \"email\": \"admin@example.com\",\n    \"role\": \"ROLE_ADMIN\"\n}"
                        },
                        "url": {"raw": "{{baseUrl}}/api/auth/register", "host": ["{{baseUrl}}"], "path": ["api", "auth", "register"]}
                    }
                },
                {
                    "name": "6. Login Administrator (Admin) - Capture JWT",
                    "event": [{
                        "listen": "test",
                        "script": {
                            "exec": [
                                "pm.test('Status code is 200 OK', function () {",
                                "    pm.response.to.have.status(200);",
                                "});",
                                "pm.test('Admin JWT captured and role verified', function () {",
                                "    var jsonData = pm.response.json();",
                                "    pm.expect(jsonData.token).to.not.be.empty;",
                                "    pm.expect(jsonData.role).to.eql('ROLE_ADMIN');",
                                "    pm.collectionVariables.set('adminToken', jsonData.token);",
                                "});"
                            ],
                            "type": "text/javascript"
                        }
                    }],
                    "request": {
                        "method": "POST",
                        "header": [{"key": "Content-Type", "value": "application/json"}],
                        "body": {
                            "mode": "raw",
                            "raw": "{\n    \"email\": \"admin@example.com\",\n    \"password\": \"password123\"\n}"
                        },
                        "url": {"raw": "{{baseUrl}}/api/auth/login", "host": ["{{baseUrl}}"], "path": ["api", "auth", "login"]}
                    }
                },
                {
                    "name": "7. Validate JWT Token (Positive - Valid Token)",
                    "event": [{
                        "listen": "test",
                        "script": {
                            "exec": [
                                "pm.test('Status code is 200 OK', function () {",
                                "    pm.response.to.have.status(200);",
                                "});",
                                "pm.test('Token validity is confirmed true', function () {",
                                "    pm.expect(pm.response.text()).to.eql('true');",
                                "});"
                            ],
                            "type": "text/javascript"
                        }
                    }],
                    "request": {
                        "method": "GET",
                        "header": [],
                        "url": {"raw": "{{baseUrl}}/api/auth/validate?token={{studentToken}}", "host": ["{{baseUrl}}"], "path": ["api", "auth", "validate"], "query": [{"key": "token", "value": "{{studentToken}}"}]}
                    }
                },
                {
                    "name": "8. Validate JWT Token (Negative - Tampered Token)",
                    "event": [{
                        "listen": "test",
                        "script": {
                            "exec": [
                                "pm.test('Status code is 200 OK', function () {",
                                "    pm.response.to.have.status(200);",
                                "});",
                                "pm.test('Token validity is confirmed false for invalid token', function () {",
                                "    pm.expect(pm.response.text()).to.eql('false');",
                                "});"
                            ],
                            "type": "text/javascript"
                        }
                    }],
                    "request": {
                        "method": "GET",
                        "header": [],
                        "url": {"raw": "{{baseUrl}}/api/auth/validate?token=invalid.tampered.token", "host": ["{{baseUrl}}"], "path": ["api", "auth", "validate"], "query": [{"key": "token", "value": "invalid.tampered.token"}]}
                    }
                },
                {
                    "name": "9. [NEGATIVE] Login with Bad Password (Expect 401)",
                    "event": [{
                        "listen": "test",
                        "script": {
                            "exec": [
                                "pm.test('Status code is 401 Unauthorized', function () {",
                                "    pm.response.to.have.status(401);",
                                "});",
                                "pm.test('Message indicates invalid credentials', function () {",
                                "    var jsonData = pm.response.json();",
                                "    pm.expect(jsonData.message).to.include('Invalid email or password');",
                                "});"
                            ],
                            "type": "text/javascript"
                        }
                    }],
                    "request": {
                        "method": "POST",
                        "header": [{"key": "Content-Type", "value": "application/json"}],
                        "body": {
                            "mode": "raw",
                            "raw": "{\n    \"email\": \"alice@example.com\",\n    \"password\": \"wrong_password_attempt\"\n}"
                        },
                        "url": {"raw": "{{baseUrl}}/api/auth/login", "host": ["{{baseUrl}}"], "path": ["api", "auth", "login"]}
                    }
                }
            ]
        },
        {
            "name": "02 - Gateway & Port Direct Security",
            "item": [
                {
                    "name": "10. [NEGATIVE] Gateway Missing Authorization Header (Expect 401)",
                    "event": [{
                        "listen": "test",
                        "script": {
                            "exec": [
                                "pm.test('Status code is 401 Unauthorized', function () {",
                                "    pm.response.to.have.status(401);",
                                "});"
                            ],
                            "type": "text/javascript"
                        }
                    }],
                    "request": {
                        "method": "GET",
                        "header": [],
                        "url": {"raw": "{{baseUrl}}/api/courses", "host": ["{{baseUrl}}"], "path": ["api", "courses"]}
                    }
                },
                {
                    "name": "11. [NEGATIVE] Gateway Malformed Authorization Header (Expect 401)",
                    "event": [{
                        "listen": "test",
                        "script": {
                            "exec": [
                                "pm.test('Status code is 401 Unauthorized', function () {",
                                "    pm.response.to.have.status(401);",
                                "});"
                            ],
                            "type": "text/javascript"
                        }
                    }],
                    "request": {
                        "method": "GET",
                        "header": [{"key": "Authorization", "value": "Basic dXNlcjpwYXNz"}],
                        "url": {"raw": "{{baseUrl}}/api/courses", "host": ["{{baseUrl}}"], "path": ["api", "courses"]}
                    }
                },
                {
                    "name": "12. [NEGATIVE] Gateway Invalid JWT Signature (Expect 401)",
                    "event": [{
                        "listen": "test",
                        "script": {
                            "exec": [
                                "pm.test('Status code is 401 Unauthorized', function () {",
                                "    pm.response.to.have.status(401);",
                                "});"
                            ],
                            "type": "text/javascript"
                        }
                    }],
                    "request": {
                        "method": "GET",
                        "header": [{"key": "Authorization", "value": "Bearer eyJhbGciOiJIUzI1NiJ9.tampered.signature"}],
                        "url": {"raw": "{{baseUrl}}/api/courses", "host": ["{{baseUrl}}"], "path": ["api", "courses"]}
                    }
                },
                {
                    "name": "13. [NEGATIVE] Direct Port 8083 Without Identity (Expect 401)",
                    "event": [{
                        "listen": "test",
                        "script": {
                            "exec": [
                                "pm.test('Status code is 401 Unauthorized or 403 Forbidden', function () {",
                                "    pm.expect(pm.response.code).to.be.oneOf([401, 403]);",
                                "});"
                            ],
                            "type": "text/javascript"
                        }
                    }],
                    "request": {
                        "method": "POST",
                        "header": [{"key": "Content-Type", "value": "application/json"}],
                        "body": {"mode": "raw", "raw": "{\n    \"courseId\": 1\n}"},
                        "url": {"raw": "{{enrollmentDirectUrl}}/api/enrollments", "host": ["{{enrollmentDirectUrl}}"], "path": ["api", "enrollments"]}
                    }
                },
                {
                    "name": "14. [NEGATIVE] Direct Port 8083 Spoofed Headers Rejected (Expect 401)",
                    "event": [{
                        "listen": "test",
                        "script": {
                            "exec": [
                                "pm.test('Status code is 401 Unauthorized', function () {",
                                "    pm.response.to.have.status(401);",
                                "});"
                            ],
                            "type": "text/javascript"
                        }
                    }],
                    "request": {
                        "method": "GET",
                        "header": [
                            {"key": "X-User-Id", "value": "1"},
                            {"key": "X-User-Role", "value": "ROLE_ADMIN"}
                        ],
                        "url": {"raw": "{{enrollmentDirectUrl}}/api/enrollments/1", "host": ["{{enrollmentDirectUrl}}"], "path": ["api", "enrollments", "1"]}
                    }
                },
                {
                    "name": "15. Direct Port 8083 With Valid Bearer Token (Expect 200)",
                    "event": [{
                        "listen": "test",
                        "script": {
                            "exec": [
                                "pm.test('Status code is 200 OK', function () {",
                                "    pm.response.to.have.status(200);",
                                "});",
                                "pm.test('Enrollment record retrieved via direct port 8083 authentication', function () {",
                                "    var jsonData = pm.response.json();",
                                "    pm.expect(jsonData.id).to.eql(1);",
                                "});"
                            ],
                            "type": "text/javascript"
                        }
                    }],
                    "request": {
                        "method": "GET",
                        "header": [{"key": "Authorization", "value": "Bearer {{studentToken}}"}],
                        "url": {"raw": "{{enrollmentDirectUrl}}/api/enrollments/1", "host": ["{{enrollmentDirectUrl}}"], "path": ["api", "enrollments", "1"]}
                    }
                },
                {
                    "name": "16. [NEGATIVE] Direct Port 8084 Spoofed Headers Rejected (Expect 401)",
                    "event": [{
                        "listen": "test",
                        "script": {
                            "exec": [
                                "pm.test('Status code is 401 Unauthorized', function () {",
                                "    pm.response.to.have.status(401);",
                                "});"
                            ],
                            "type": "text/javascript"
                        }
                    }],
                    "request": {
                        "method": "GET",
                        "header": [{"key": "X-User-Id", "value": "1"}],
                        "url": {"raw": "{{paymentDirectUrl}}/api/payments/1", "host": ["{{paymentDirectUrl}}"], "path": ["api", "payments", "1"]}
                    }
                },
                {
                    "name": "17. Direct Port 8084 With Valid Bearer Token (Expect 200)",
                    "event": [{
                        "listen": "test",
                        "script": {
                            "exec": [
                                "pm.test('Status code is 200 OK', function () {",
                                "    pm.response.to.have.status(200);",
                                "});",
                                "pm.test('Payment record retrieved via direct port 8084 authentication', function () {",
                                "    var jsonData = pm.response.json();",
                                "    pm.expect(jsonData.id).to.eql(1);",
                                "});"
                            ],
                            "type": "text/javascript"
                        }
                    }],
                    "request": {
                        "method": "GET",
                        "header": [{"key": "Authorization", "value": "Bearer {{studentToken}}"}],
                        "url": {"raw": "{{paymentDirectUrl}}/api/payments/1", "host": ["{{paymentDirectUrl}}"], "path": ["api", "payments", "1"]}
                    }
                },
                {
                    "name": "18. Eureka Service Discovery Registry (Expect 200)",
                    "event": [{
                        "listen": "test",
                        "script": {
                            "exec": [
                                "pm.test('Status code is 200 OK', function () {",
                                "    pm.response.to.have.status(200);",
                                "});",
                                "pm.test('All microservices registered with Eureka', function () {",
                                "    var jsonData = pm.response.json();",
                                "    var apps = jsonData.applications.application.map(function(a){ return a.name; });",
                                "    pm.expect(apps).to.include.members(['AUTH-SERVICE', 'COURSE-SERVICE', 'ENROLLMENT-SERVICE', 'PAYMENT-SERVICE', 'API-GATEWAY']);",
                                "});"
                            ],
                            "type": "text/javascript"
                        }
                    }],
                    "request": {
                        "method": "GET",
                        "header": [{"key": "Accept", "value": "application/json"}],
                        "url": {"raw": "{{eurekaUrl}}/eureka/apps", "host": ["{{eurekaUrl}}"], "path": ["eureka", "apps"]}
                    }
                }
            ]
        },
        {
            "name": "03 - Course Management",
            "item": [
                {
                    "name": "19. Fetch All Courses (Authorized with Bearer JWT)",
                    "event": [{
                        "listen": "test",
                        "script": {
                            "exec": [
                                "pm.test('Status code is 200 OK', function () {",
                                "    pm.response.to.have.status(200);",
                                "});",
                                "pm.test('Course catalog returned', function () {",
                                "    var jsonData = pm.response.json();",
                                "    pm.expect(jsonData.length).to.be.above(0);",
                                "});"
                            ],
                            "type": "text/javascript"
                        }
                    }],
                    "request": {
                        "method": "GET",
                        "header": [{"key": "Authorization", "value": "Bearer {{studentToken}}"}],
                        "url": {"raw": "{{baseUrl}}/api/courses", "host": ["{{baseUrl}}"], "path": ["api", "courses"]}
                    }
                },
                {
                    "name": "20. Fetch Course by ID (CS101)",
                    "event": [{
                        "listen": "test",
                        "script": {
                            "exec": [
                                "pm.test('Status code is 200 OK', function () {",
                                "    pm.response.to.have.status(200);",
                                "});",
                                "pm.test('Course CS101 details verified', function () {",
                                "    var jsonData = pm.response.json();",
                                "    pm.expect(jsonData.courseCode).to.eql('CS101');",
                                "    pm.expect(jsonData.price).to.eql(299.99);",
                                "});"
                            ],
                            "type": "text/javascript"
                        }
                    }],
                    "request": {
                        "method": "GET",
                        "header": [{"key": "Authorization", "value": "Bearer {{studentToken}}"}],
                        "url": {"raw": "{{baseUrl}}/api/courses/1", "host": ["{{baseUrl}}"], "path": ["api", "courses", "1"]}
                    }
                },
                {
                    "name": "21. [NEGATIVE] Fetch Nonexistent Course (Expect 404)",
                    "event": [{
                        "listen": "test",
                        "script": {
                            "exec": [
                                "pm.test('Status code is 404 Not Found', function () {",
                                "    pm.response.to.have.status(404);",
                                "});"
                            ],
                            "type": "text/javascript"
                        }
                    }],
                    "request": {
                        "method": "GET",
                        "header": [{"key": "Authorization", "value": "Bearer {{studentToken}}"}],
                        "url": {"raw": "{{baseUrl}}/api/courses/9999", "host": ["{{baseUrl}}"], "path": ["api", "courses", "9999"]}
                    }
                },
                {
                    "name": "22. Admin Create New Dynamic Course",
                    "event": [
                        {
                            "listen": "prerequest",
                            "script": {
                                "exec": [
                                    "var uniqueCode = 'CS' + Math.floor(Math.random() * 9000 + 1000);",
                                    "pm.collectionVariables.set('dynamicCourseCode', uniqueCode);"
                                ],
                                "type": "text/javascript"
                            }
                        },
                        {
                            "listen": "test",
                            "script": {
                                "exec": [
                                    "pm.test('Status code is 201 Created', function () {",
                                    "    pm.response.to.have.status(201);",
                                    "});",
                                    "pm.test('New course created and ID saved for dynamic testing', function () {",
                                    "    var jsonData = pm.response.json();",
                                    "    pm.expect(jsonData.id).to.not.be.undefined;",
                                    "    pm.collectionVariables.set('testCourseId', jsonData.id);",
                                    "    pm.collectionVariables.set('testCoursePrice', jsonData.price);",
                                    "});"
                                ],
                                "type": "text/javascript"
                            }
                        }
                    ],
                    "request": {
                        "method": "POST",
                        "header": [
                            {"key": "Authorization", "value": "Bearer {{adminToken}}"},
                            {"key": "Content-Type", "value": "application/json"}
                        ],
                        "body": {
                            "mode": "raw",
                            "raw": "{\n    \"courseCode\": \"{{dynamicCourseCode}}\",\n    \"title\": \"Cloud Native Testing & Verification\",\n    \"instructor\": \"Dr. Dijkstra\",\n    \"totalSeats\": 50,\n    \"price\": 199.99\n}"
                        },
                        "url": {"raw": "{{baseUrl}}/api/courses", "host": ["{{baseUrl}}"], "path": ["api", "courses"]}
                    }
                }
            ]
        },
        {
            "name": "04 - Enrollment & Ownership Security",
            "item": [
                {
                    "name": "23. Enroll Student in Course (Dynamic Course ID)",
                    "event": [{
                        "listen": "test",
                        "script": {
                            "exec": [
                                "pm.test('Status code is 201 Created', function () {",
                                "    pm.response.to.have.status(201);",
                                "});",
                                "pm.test('Enrollment created with PENDING_PAYMENT status', function () {",
                                "    var jsonData = pm.response.json();",
                                "    pm.expect(jsonData.status).to.eql('PENDING_PAYMENT');",
                                "    pm.collectionVariables.set('enrollmentId', jsonData.id);",
                                "});"
                            ],
                            "type": "text/javascript"
                        }
                    }],
                    "request": {
                        "method": "POST",
                        "header": [
                            {"key": "Authorization", "value": "Bearer {{studentToken}}"},
                            {"key": "Content-Type", "value": "application/json"}
                        ],
                        "body": {"mode": "raw", "raw": "{\n    \"courseId\": {{testCourseId}}\n}"},
                        "url": {"raw": "{{baseUrl}}/api/enrollments", "host": ["{{baseUrl}}"], "path": ["api", "enrollments"]}
                    }
                },
                {
                    "name": "24. [NEGATIVE] Prevent Duplicate Enrollment (Expect 409 Conflict)",
                    "event": [{
                        "listen": "test",
                        "script": {
                            "exec": [
                                "pm.test('Status code is 409 Conflict', function () {",
                                "    pm.response.to.have.status(409);",
                                "});",
                                "pm.test('Message reports duplicate enrollment', function () {",
                                "    var jsonData = pm.response.json();",
                                "    pm.expect(jsonData.message).to.include('already enrolled');",
                                "});"
                            ],
                            "type": "text/javascript"
                        }
                    }],
                    "request": {
                        "method": "POST",
                        "header": [
                            {"key": "Authorization", "value": "Bearer {{studentToken}}"},
                            {"key": "Content-Type", "value": "application/json"}
                        ],
                        "body": {"mode": "raw", "raw": "{\n    \"courseId\": {{testCourseId}}\n}"},
                        "url": {"raw": "{{baseUrl}}/api/enrollments", "host": ["{{baseUrl}}"], "path": ["api", "enrollments"]}
                    }
                },
                {
                    "name": "25. [NEGATIVE] Access Enrollment with Unauthorized Student (Expect 403 Forbidden)",
                    "event": [{
                        "listen": "test",
                        "script": {
                            "exec": [
                                "pm.test('Status code is 403 Forbidden', function () {",
                                "    pm.response.to.have.status(403);",
                                "});",
                                "pm.test('Ownership protection prevents viewing other students enrollments', function () {",
                                "    var jsonData = pm.response.json();",
                                "    pm.expect(jsonData.message).to.include('Access denied. You can only view your own enrollments');",
                                "});"
                            ],
                            "type": "text/javascript"
                        }
                    }],
                    "request": {
                        "method": "GET",
                        "header": [{"key": "Authorization", "value": "Bearer {{studentBToken}}"}],
                        "url": {"raw": "{{baseUrl}}/api/enrollments/{{enrollmentId}}", "host": ["{{baseUrl}}"], "path": ["api", "enrollments", "{{enrollmentId}}"]}
                    }
                },
                {
                    "name": "26. Fetch Own Enrollment by ID (Student A Authorized)",
                    "event": [{
                        "listen": "test",
                        "script": {
                            "exec": [
                                "pm.test('Status code is 200 OK', function () {",
                                "    pm.response.to.have.status(200);",
                                "});",
                                "pm.test('Enrollment retrieved with student details', function () {",
                                "    var jsonData = pm.response.json();",
                                "    pm.expect(jsonData.id).to.eql(pm.collectionVariables.get('enrollmentId'));",
                                "});"
                            ],
                            "type": "text/javascript"
                        }
                    }],
                    "request": {
                        "method": "GET",
                        "header": [{"key": "Authorization", "value": "Bearer {{studentToken}}"}],
                        "url": {"raw": "{{baseUrl}}/api/enrollments/{{enrollmentId}}", "host": ["{{baseUrl}}"], "path": ["api", "enrollments", "{{enrollmentId}}"]}
                    }
                },
                {
                    "name": "27. Fetch My Enrollments (Student A Authorized)",
                    "event": [{
                        "listen": "test",
                        "script": {
                            "exec": [
                                "pm.test('Status code is 200 OK', function () {",
                                "    pm.response.to.have.status(200);",
                                "});",
                                "pm.test('Student enrollments list returned', function () {",
                                "    var jsonData = pm.response.json();",
                                "    pm.expect(jsonData).to.be.an('array');",
                                "    pm.expect(jsonData.length).to.be.above(0);",
                                "});"
                            ],
                            "type": "text/javascript"
                        }
                    }],
                    "request": {
                        "method": "GET",
                        "header": [{"key": "Authorization", "value": "Bearer {{studentToken}}"}],
                        "url": {"raw": "{{baseUrl}}/api/enrollments/my", "host": ["{{baseUrl}}"], "path": ["api", "enrollments", "my"]}
                    }
                },
                {
                    "name": "28. Admin Access Any Student Enrollment (Admin Override 200)",
                    "event": [{
                        "listen": "test",
                        "script": {
                            "exec": [
                                "pm.test('Status code is 200 OK', function () {",
                                "    pm.response.to.have.status(200);",
                                "});",
                                "pm.test('Admin successfully viewed student enrollment', function () {",
                                "    var jsonData = pm.response.json();",
                                "    pm.expect(jsonData.id).to.eql(pm.collectionVariables.get('enrollmentId'));",
                                "});"
                            ],
                            "type": "text/javascript"
                        }
                    }],
                    "request": {
                        "method": "GET",
                        "header": [{"key": "Authorization", "value": "Bearer {{adminToken}}"}],
                        "url": {"raw": "{{baseUrl}}/api/enrollments/{{enrollmentId}}", "host": ["{{baseUrl}}"], "path": ["api", "enrollments", "{{enrollmentId}}"]}
                    }
                },
                {
                    "name": "29. [NEGATIVE] Student Direct Status Update (Expect 403 Forbidden)",
                    "event": [{
                        "listen": "test",
                        "script": {
                            "exec": [
                                "pm.test('Status code is 403 Forbidden', function () {",
                                "    pm.response.to.have.status(403);",
                                "});",
                                "pm.test('Message restricts status updates to internal workflows or admin', function () {",
                                "    var jsonData = pm.response.json();",
                                "    pm.expect(jsonData.message).to.include('restricted to internal payment workflows');",
                                "});"
                            ],
                            "type": "text/javascript"
                        }
                    }],
                    "request": {
                        "method": "PUT",
                        "header": [{"key": "Authorization", "value": "Bearer {{studentToken}}"}],
                        "url": {"raw": "{{baseUrl}}/api/enrollments/{{enrollmentId}}/status?status=COMPLETED", "host": ["{{baseUrl}}"], "path": ["api", "enrollments", "{{enrollmentId}}", "status"], "query": [{"key": "status", "value": "COMPLETED"}]}
                    }
                },
                {
                    "name": "30. [NEGATIVE] Forged X-Internal-Call Header via Gateway (Expect 403 Forbidden)",
                    "event": [{
                        "listen": "test",
                        "script": {
                            "exec": [
                                "pm.test('Status code is 403 Forbidden', function () {",
                                "    pm.response.to.have.status(403);",
                                "});",
                                "pm.test('Gateway strips forged internal call header', function () {",
                                "    var jsonData = pm.response.json();",
                                "    pm.expect(jsonData.message).to.include('restricted to internal payment workflows');",
                                "});"
                            ],
                            "type": "text/javascript"
                        }
                    }],
                    "request": {
                        "method": "PUT",
                        "header": [
                            {"key": "Authorization", "value": "Bearer {{studentToken}}"},
                            {"key": "X-Internal-Call", "value": "payment-service"}
                        ],
                        "url": {"raw": "{{baseUrl}}/api/enrollments/{{enrollmentId}}/status?status=COMPLETED", "host": ["{{baseUrl}}"], "path": ["api", "enrollments", "{{enrollmentId}}", "status"], "query": [{"key": "status", "value": "COMPLETED"}]}
                    }
                },
                {
                    "name": "31. [NEGATIVE] Forged X-Internal-Call Directly to Port 8083 (Expect 403 Forbidden)",
                    "event": [{
                        "listen": "test",
                        "script": {
                            "exec": [
                                "pm.test('Status code is 403 Forbidden', function () {",
                                "    pm.response.to.have.status(403);",
                                "});"
                            ],
                            "type": "text/javascript"
                        }
                    }],
                    "request": {
                        "method": "PUT",
                        "header": [
                            {"key": "Authorization", "value": "Bearer {{studentToken}}"},
                            {"key": "X-Internal-Call", "value": "payment-service"}
                        ],
                        "url": {"raw": "{{enrollmentDirectUrl}}/api/enrollments/{{enrollmentId}}/status?status=COMPLETED", "host": ["{{enrollmentDirectUrl}}"], "path": ["api", "enrollments", "{{enrollmentId}}", "status"], "query": [{"key": "status", "value": "COMPLETED"}]}
                    }
                }
            ]
        },
        {
            "name": "05 - Payment, Fee Validation & Idempotency",
            "item": [
                {
                    "name": "32. [NEGATIVE] Student B Attempting to Pay for Student A (Expect 403 Forbidden)",
                    "event": [{
                        "listen": "test",
                        "script": {
                            "exec": [
                                "pm.test('Status code is 403 Forbidden', function () {",
                                "    pm.response.to.have.status(403);",
                                "});",
                                "pm.test('Ownership check rejects cross-student payment', function () {",
                                "    var jsonData = pm.response.json();",
                                "    pm.expect(jsonData.message).to.include('Access denied. You can only pay for your own enrollment');",
                                "});"
                            ],
                            "type": "text/javascript"
                        }
                    }],
                    "request": {
                        "method": "POST",
                        "header": [
                            {"key": "Authorization", "value": "Bearer {{studentBToken}}"},
                            {"key": "Content-Type", "value": "application/json"}
                        ],
                        "body": {
                            "mode": "raw",
                            "raw": "{\n    \"enrollmentId\": {{enrollmentId}},\n    \"amount\": {{testCoursePrice}},\n    \"paymentMethod\": \"CREDIT_CARD\",\n    \"idempotencyKey\": \"bob-hack-alice-enrollment-key\"\n}"
                        },
                        "url": {"raw": "{{baseUrl}}/api/payments", "host": ["{{baseUrl}}"], "path": ["api", "payments"]}
                    }
                },
                {
                    "name": "33. [NEGATIVE] Missing Mandatory Idempotency Key (Expect 400 Bad Request)",
                    "event": [{
                        "listen": "test",
                        "script": {
                            "exec": [
                                "pm.test('Status code is 400 Bad Request', function () {",
                                "    pm.response.to.have.status(400);",
                                "});",
                                "pm.test('Error message requires idempotency key', function () {",
                                "    var jsonData = pm.response.json();",
                                "    pm.expect(jsonData.message).to.include('Idempotency key is required');",
                                "});"
                            ],
                            "type": "text/javascript"
                        }
                    }],
                    "request": {
                        "method": "POST",
                        "header": [
                            {"key": "Authorization", "value": "Bearer {{studentToken}}"},
                            {"key": "Content-Type", "value": "application/json"}
                        ],
                        "body": {
                            "mode": "raw",
                            "raw": "{\n    \"enrollmentId\": {{enrollmentId}},\n    \"amount\": {{testCoursePrice}},\n    \"paymentMethod\": \"CREDIT_CARD\",\n    \"idempotencyKey\": \"\"\n}"
                        },
                        "url": {"raw": "{{baseUrl}}/api/payments", "host": ["{{baseUrl}}"], "path": ["api", "payments"]}
                    }
                },
                {
                    "name": "34. [NEGATIVE] Payment Fee Mismatch (Expect 400 Bad Request)",
                    "event": [{
                        "listen": "test",
                        "script": {
                            "exec": [
                                "pm.test('Status code is 400 Bad Request', function () {",
                                "    pm.response.to.have.status(400);",
                                "});",
                                "pm.test('Error message indicates fee mismatch', function () {",
                                "    var jsonData = pm.response.json();",
                                "    pm.expect(jsonData.message).to.include('Payment amount mismatch');",
                                "});"
                            ],
                            "type": "text/javascript"
                        }
                    }],
                    "request": {
                        "method": "POST",
                        "header": [
                            {"key": "Authorization", "value": "Bearer {{studentToken}}"},
                            {"key": "Content-Type", "value": "application/json"}
                        ],
                        "body": {
                            "mode": "raw",
                            "raw": "{\n    \"enrollmentId\": {{enrollmentId}},\n    \"amount\": 10.00,\n    \"paymentMethod\": \"CREDIT_CARD\",\n    \"idempotencyKey\": \"fee-mismatch-key-test\"\n}"
                        },
                        "url": {"raw": "{{baseUrl}}/api/payments", "host": ["{{baseUrl}}"], "path": ["api", "payments"]}
                    }
                },
                {
                    "name": "35. [NEGATIVE] Payment for Nonexistent Enrollment (Expect 400 Bad Request)",
                    "event": [{
                        "listen": "test",
                        "script": {
                            "exec": [
                                "pm.test('Status code is 400 Bad Request', function () {",
                                "    pm.response.to.have.status(400);",
                                "});",
                                "pm.test('Error message indicates enrollment not found', function () {",
                                "    var jsonData = pm.response.json();",
                                "    pm.expect(jsonData.message).to.include('not found');",
                                "});"
                            ],
                            "type": "text/javascript"
                        }
                    }],
                    "request": {
                        "method": "POST",
                        "header": [
                            {"key": "Authorization", "value": "Bearer {{studentToken}}"},
                            {"key": "Content-Type", "value": "application/json"}
                        ],
                        "body": {
                            "mode": "raw",
                            "raw": "{\n    \"enrollmentId\": 99999,\n    \"amount\": 199.99,\n    \"paymentMethod\": \"CREDIT_CARD\",\n    \"idempotencyKey\": \"nonexistent-enrollment-key\"\n}"
                        },
                        "url": {"raw": "{{baseUrl}}/api/payments", "host": ["{{baseUrl}}"], "path": ["api", "payments"]}
                    }
                },
                {
                    "name": "36. Process Successful Payment with Idempotency Key",
                    "event": [
                        {
                            "listen": "prerequest",
                            "script": {
                                "exec": [
                                    "var uniqueKey = 'pay-key-' + Date.now();",
                                    "pm.collectionVariables.set('activeIdempotencyKey', uniqueKey);"
                                ],
                                "type": "text/javascript"
                            }
                        },
                        {
                            "listen": "test",
                            "script": {
                                "exec": [
                                    "pm.test('Status code is 201 Created', function () {",
                                    "    pm.response.to.have.status(201);",
                                    "});",
                                    "pm.test('Payment successful and transaction ID generated', function () {",
                                    "    var jsonData = pm.response.json();",
                                    "    pm.expect(jsonData.status).to.eql('SUCCESS');",
                                    "    pm.expect(jsonData.transactionId).to.startWith('TXN-');",
                                    "    pm.collectionVariables.set('paymentId', jsonData.id);",
                                    "});"
                                ],
                                "type": "text/javascript"
                            }
                        }
                    ],
                    "request": {
                        "method": "POST",
                        "header": [
                            {"key": "Authorization", "value": "Bearer {{studentToken}}"},
                            {"key": "Content-Type", "value": "application/json"}
                        ],
                        "body": {
                            "mode": "raw",
                            "raw": "{\n    \"enrollmentId\": {{enrollmentId}},\n    \"amount\": {{testCoursePrice}},\n    \"paymentMethod\": \"CREDIT_CARD\",\n    \"idempotencyKey\": \"{{activeIdempotencyKey}}\"\n}"
                        },
                        "url": {"raw": "{{baseUrl}}/api/payments", "host": ["{{baseUrl}}"], "path": ["api", "payments"]}
                    }
                },
                {
                    "name": "37. [IDEMPOTENCY] Re-submit Payment with Same Idempotency Key",
                    "event": [{
                        "listen": "test",
                        "script": {
                            "exec": [
                                "pm.test('Status code is 200 OK or 201 Created', function () {",
                                "    pm.expect(pm.response.code).to.be.oneOf([200, 201]);",
                                "});",
                                "pm.test('Idempotent response returned without duplicate charge', function () {",
                                "    var jsonData = pm.response.json();",
                                "    pm.expect(jsonData.status).to.eql('SUCCESS');",
                                "    pm.expect(jsonData.message).to.include('duplicate submission');",
                                "});"
                            ],
                            "type": "text/javascript"
                        }
                    }],
                    "request": {
                        "method": "POST",
                        "header": [
                            {"key": "Authorization", "value": "Bearer {{studentToken}}"},
                            {"key": "Content-Type", "value": "application/json"}
                        ],
                        "body": {
                            "mode": "raw",
                            "raw": "{\n    \"enrollmentId\": {{enrollmentId}},\n    \"amount\": {{testCoursePrice}},\n    \"paymentMethod\": \"CREDIT_CARD\",\n    \"idempotencyKey\": \"{{activeIdempotencyKey}}\"\n}"
                        },
                        "url": {"raw": "{{baseUrl}}/api/payments", "host": ["{{baseUrl}}"], "path": ["api", "payments"]}
                    }
                },
                {
                    "name": "38. [NEGATIVE] Student B Submitting Student A's Idempotency Key (Expect 403 Forbidden)",
                    "event": [{
                        "listen": "test",
                        "script": {
                            "exec": [
                                "pm.test('Status code is 403 Forbidden', function () {",
                                "    pm.response.to.have.status(403);",
                                "});"
                            ],
                            "type": "text/javascript"
                        }
                    }],
                    "request": {
                        "method": "POST",
                        "header": [
                            {"key": "Authorization", "value": "Bearer {{studentBToken}}"},
                            {"key": "Content-Type", "value": "application/json"}
                        ],
                        "body": {
                            "mode": "raw",
                            "raw": "{\n    \"enrollmentId\": {{enrollmentId}},\n    \"amount\": {{testCoursePrice}},\n    \"paymentMethod\": \"CREDIT_CARD\",\n    \"idempotencyKey\": \"{{activeIdempotencyKey}}\"\n}"
                        },
                        "url": {"raw": "{{baseUrl}}/api/payments", "host": ["{{baseUrl}}"], "path": ["api", "payments"]}
                    }
                },
                {
                    "name": "39. [NEGATIVE] Idempotency Key Reuse with Different Amount (Expect 400 Bad Request)",
                    "event": [{
                        "listen": "test",
                        "script": {
                            "exec": [
                                "pm.test('Status code is 400 Bad Request', function () {",
                                "    pm.response.to.have.status(400);",
                                "});",
                                "pm.test('Message indicates parameter mismatch violation', function () {",
                                "    var jsonData = pm.response.json();",
                                "    pm.expect(jsonData.message).to.include('Idempotency key reuse violation');",
                                "});"
                            ],
                            "type": "text/javascript"
                        }
                    }],
                    "request": {
                        "method": "POST",
                        "header": [
                            {"key": "Authorization", "value": "Bearer {{studentToken}}"},
                            {"key": "Content-Type", "value": "application/json"}
                        ],
                        "body": {
                            "mode": "raw",
                            "raw": "{\n    \"enrollmentId\": {{enrollmentId}},\n    \"amount\": 99.99,\n    \"paymentMethod\": \"CREDIT_CARD\",\n    \"idempotencyKey\": \"{{activeIdempotencyKey}}\"\n}"
                        },
                        "url": {"raw": "{{baseUrl}}/api/payments", "host": ["{{baseUrl}}"], "path": ["api", "payments"]}
                    }
                },
                {
                    "name": "40. [NEGATIVE] Reject Duplicate Payment on Already Completed Enrollment (Expect 409 Conflict)",
                    "event": [{
                        "listen": "test",
                        "script": {
                            "exec": [
                                "pm.test('Status code is 409 Conflict', function () {",
                                "    pm.response.to.have.status(409);",
                                "});",
                                "pm.test('Duplicate payment rejected', function () {",
                                "    var jsonData = pm.response.json();",
                                "    pm.expect(jsonData.message).to.include('already paid');",
                                "});"
                            ],
                            "type": "text/javascript"
                        }
                    }],
                    "request": {
                        "method": "POST",
                        "header": [
                            {"key": "Authorization", "value": "Bearer {{studentToken}}"},
                            {"key": "Content-Type", "value": "application/json"}
                        ],
                        "body": {
                            "mode": "raw",
                            "raw": "{\n    \"enrollmentId\": {{enrollmentId}},\n    \"amount\": {{testCoursePrice}},\n    \"paymentMethod\": \"CREDIT_CARD\",\n    \"idempotencyKey\": \"diff-key-already-completed\"\n}"
                        },
                        "url": {"raw": "{{baseUrl}}/api/payments", "host": ["{{baseUrl}}"], "path": ["api", "payments"]}
                    }
                },
                {
                    "name": "41. Fetch Payment by ID (Owner Alice Authorized)",
                    "event": [{
                        "listen": "test",
                        "script": {
                            "exec": [
                                "pm.test('Status code is 200 OK', function () {",
                                "    pm.response.to.have.status(200);",
                                "});",
                                "pm.test('Payment receipt retrieved successfully', function () {",
                                "    var jsonData = pm.response.json();",
                                "    pm.expect(jsonData.id).to.eql(pm.collectionVariables.get('paymentId'));",
                                "    pm.expect(jsonData.status).to.eql('SUCCESS');",
                                "});"
                            ],
                            "type": "text/javascript"
                        }
                    }],
                    "request": {
                        "method": "GET",
                        "header": [{"key": "Authorization", "value": "Bearer {{studentToken}}"}],
                        "url": {"raw": "{{baseUrl}}/api/payments/{{paymentId}}", "host": ["{{baseUrl}}"], "path": ["api", "payments", "{{paymentId}}"]}
                    }
                },
                {
                    "name": "42. [NEGATIVE] Fetch Payment by ID (Unauthorized Student B Expect 403)",
                    "event": [{
                        "listen": "test",
                        "script": {
                            "exec": [
                                "pm.test('Status code is 403 Forbidden', function () {",
                                "    pm.response.to.have.status(403);",
                                "});",
                                "pm.test('Payment ownership protection restricts viewing', function () {",
                                "    var jsonData = pm.response.json();",
                                "    pm.expect(jsonData.message).to.include('Access denied. You can only view your own payment records');",
                                "});"
                            ],
                            "type": "text/javascript"
                        }
                    }],
                    "request": {
                        "method": "GET",
                        "header": [{"key": "Authorization", "value": "Bearer {{studentBToken}}"}],
                        "url": {"raw": "{{baseUrl}}/api/payments/{{paymentId}}", "host": ["{{baseUrl}}"], "path": ["api", "payments", "{{paymentId}}"]}
                    }
                },
                {
                    "name": "43. Admin Fetch Any Payment by ID (Admin Authorized 200)",
                    "event": [{
                        "listen": "test",
                        "script": {
                            "exec": [
                                "pm.test('Status code is 200 OK', function () {",
                                "    pm.response.to.have.status(200);",
                                "});",
                                "pm.test('Admin successfully inspected student payment receipt', function () {",
                                "    var jsonData = pm.response.json();",
                                "    pm.expect(jsonData.id).to.eql(pm.collectionVariables.get('paymentId'));",
                                "});"
                            ],
                            "type": "text/javascript"
                        }
                    }],
                    "request": {
                        "method": "GET",
                        "header": [{"key": "Authorization", "value": "Bearer {{adminToken}}"}],
                        "url": {"raw": "{{baseUrl}}/api/payments/{{paymentId}}", "host": ["{{baseUrl}}"], "path": ["api", "payments", "{{paymentId}}"]}
                    }
                },
                {
                    "name": "44. Verify Enrollment Status Updated to COMPLETED",
                    "event": [{
                        "listen": "test",
                        "script": {
                            "exec": [
                                "pm.test('Status code is 200 OK', function () {",
                                "    pm.response.to.have.status(200);",
                                "});",
                                "pm.test('Downstream enrollment status reflects COMPLETED', function () {",
                                "    var jsonData = pm.response.json();",
                                "    pm.expect(jsonData.status).to.eql('COMPLETED');",
                                "});"
                            ],
                            "type": "text/javascript"
                        }
                    }],
                    "request": {
                        "method": "GET",
                        "header": [{"key": "Authorization", "value": "Bearer {{studentToken}}"}],
                        "url": {"raw": "{{baseUrl}}/api/enrollments/{{enrollmentId}}", "host": ["{{baseUrl}}"], "path": ["api", "enrollments", "{{enrollmentId}}"]}
                    }
                }
            ]
        }
    ]
}

with open("Student_Course_Enrollment_Microservices.postman_collection.json", "w", encoding="utf-8") as f:
    json.dump(collection, f, indent=4)

print("Generated updated Postman collection with 44 requests across 5 folders successfully.")

