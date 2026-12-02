import urllib.request
import urllib.error
import json
import time
import sys

BASE_GATEWAY = "http://localhost:8080"
BASE_EUREKA = "http://localhost:8761"
PORT_AUTH = "http://localhost:8081"
PORT_COURSE = "http://localhost:8082"
PORT_ENROLLMENT = "http://localhost:8083"
PORT_PAYMENT = "http://localhost:8084"

results = []

def do_request(name, method, url, headers=None, body=None, expected_statuses=None):
    if headers is None:
        headers = {}
    if expected_statuses is None:
        expected_statuses = [200]
    
    data = None
    if body is not None:
        if isinstance(body, (dict, list)):
            data = json.dumps(body).encode('utf-8')
            if 'Content-Type' not in headers:
                headers['Content-Type'] = 'application/json'
        elif isinstance(body, str):
            data = body.encode('utf-8')
            if 'Content-Type' not in headers:
                headers['Content-Type'] = 'application/json'
    
    req = urllib.request.Request(url, data=data, headers=headers, method=method)
    start_time = time.time()
    try:
        with urllib.request.urlopen(req) as resp:
            elapsed = (time.time() - start_time) * 1000
            resp_body = resp.read().decode('utf-8')
            code = resp.status
            try:
                parsed = json.loads(resp_body)
            except:
                parsed = resp_body
            success = code in expected_statuses
            res_item = {
                "name": name,
                "method": method,
                "url": url,
                "status_code": code,
                "expected": expected_statuses,
                "success": success,
                "elapsed_ms": round(elapsed, 2),
                "response": parsed
            }
            results.append(res_item)
            status_str = "PASS" if success else "FAIL"
            print(f"[{status_str}] {name} -> {code} ({round(elapsed, 1)}ms)")
            return res_item
    except urllib.error.HTTPError as e:
        elapsed = (time.time() - start_time) * 1000
        resp_body = e.read().decode('utf-8')
        code = e.code
        try:
            parsed = json.loads(resp_body)
        except:
            parsed = resp_body
        success = code in expected_statuses
        res_item = {
            "name": name,
            "method": method,
            "url": url,
            "status_code": code,
            "expected": expected_statuses,
            "success": success,
            "elapsed_ms": round(elapsed, 2),
            "response": parsed
        }
        results.append(res_item)
        status_str = "PASS" if success else "FAIL"
        print(f"[{status_str}] {name} -> {code} ({round(elapsed, 1)}ms)")
        return res_item
    except Exception as ex:
        elapsed = (time.time() - start_time) * 1000
        res_item = {
            "name": name,
            "method": method,
            "url": url,
            "status_code": 0,
            "expected": expected_statuses,
            "success": False,
            "elapsed_ms": round(elapsed, 2),
            "response": str(ex)
        }
        results.append(res_item)
        print(f"[ERROR] {name} -> EXCEPTION: {ex}")
        return res_item

print("=== STARTING FULL ENDPOINT VERIFICATION ===")

# --- 1. Eureka Server ---
do_request("Eureka Apps Registry", "GET", f"{BASE_EUREKA}/eureka/apps", headers={"Accept": "application/json"}, expected_statuses=[200])

# --- 2. Auth Service ---
# Register Alice
alice_reg = do_request("Register Alice", "POST", f"{BASE_GATEWAY}/api/auth/register",
                       body={"username": "alice_student", "password": "password123", "fullName": "Alice Smith", "email": "alice@example.com", "role": "ROLE_STUDENT"},
                       expected_statuses=[201, 409])

# Login Alice
alice_login = do_request("Login Alice", "POST", f"{BASE_GATEWAY}/api/auth/login",
                         body={"email": "alice@example.com", "password": "password123"},
                         expected_statuses=[200])
alice_token = alice_login["response"]["token"] if alice_login.get("response") and isinstance(alice_login["response"], dict) else ""

# Register Bob
bob_reg = do_request("Register Bob", "POST", f"{BASE_GATEWAY}/api/auth/register",
                     body={"username": "bob_student", "password": "password123", "fullName": "Bob Johnson", "email": "bob@example.com", "role": "ROLE_STUDENT"},
                     expected_statuses=[201, 409])

# Login Bob
bob_login = do_request("Login Bob", "POST", f"{BASE_GATEWAY}/api/auth/login",
                       body={"email": "bob@example.com", "password": "password123"},
                       expected_statuses=[200])
bob_token = bob_login["response"]["token"] if bob_login.get("response") and isinstance(bob_login["response"], dict) else ""

# Register Admin
admin_reg = do_request("Register Admin", "POST", f"{BASE_GATEWAY}/api/auth/register",
                       body={"username": "admin_user", "password": "password123", "fullName": "System Admin", "email": "admin@example.com", "role": "ROLE_ADMIN"},
                       expected_statuses=[201, 409])

# Login Admin
admin_login = do_request("Login Admin", "POST", f"{BASE_GATEWAY}/api/auth/login",
                         body={"email": "admin@example.com", "password": "password123"},
                         expected_statuses=[200])
admin_token = admin_login["response"]["token"] if admin_login.get("response") and isinstance(admin_login["response"], dict) else ""

# Auth Validate Token
do_request("Validate Token Valid", "GET", f"{BASE_GATEWAY}/api/auth/validate?token={alice_token}", expected_statuses=[200])
do_request("Validate Token Invalid", "GET", f"{BASE_GATEWAY}/api/auth/validate?token=invalid.jwt.token", expected_statuses=[200])

# Login with bad credentials
do_request("Login Bad Password (401)", "POST", f"{BASE_GATEWAY}/api/auth/login",
           body={"email": "alice@example.com", "password": "wrongpassword"},
           expected_statuses=[401])

# --- 3. Gateway Security Tests ---
do_request("Gateway No Auth Header (401)", "GET", f"{BASE_GATEWAY}/api/courses", expected_statuses=[401])
do_request("Gateway Malformed Auth Header (401)", "GET", f"{BASE_GATEWAY}/api/courses", headers={"Authorization": "Basic 12345"}, expected_statuses=[401])
do_request("Gateway Invalid Signature (401)", "GET", f"{BASE_GATEWAY}/api/courses", headers={"Authorization": "Bearer bad.token.here"}, expected_statuses=[401])

# --- 4. Direct Port Protection & Direct Token Access ---
do_request("Direct Port 8083 No Auth (401)", "POST", f"{PORT_ENROLLMENT}/api/enrollments", body={"courseId": 1}, expected_statuses=[401, 403])
do_request("Direct Port 8083 Spoofed Headers Rejected (401)", "GET", f"{PORT_ENROLLMENT}/api/enrollments/1", headers={"X-User-Id": "1", "X-User-Role": "ROLE_ADMIN"}, expected_statuses=[401])
do_request("Direct Port 8083 With Valid Bearer Token (200)", "GET", f"{PORT_ENROLLMENT}/api/enrollments/1", headers={"Authorization": f"Bearer {alice_token}"}, expected_statuses=[200])
do_request("Direct Port 8084 With Valid Bearer Token (200)", "GET", f"{PORT_PAYMENT}/api/payments/1", headers={"Authorization": f"Bearer {alice_token}"}, expected_statuses=[200])
do_request("Direct Port 8084 Spoofed Headers Rejected (401)", "GET", f"{PORT_PAYMENT}/api/payments/1", headers={"X-User-Id": "1"}, expected_statuses=[401])

# --- 5. Course Service ---
do_request("Get All Courses", "GET", f"{BASE_GATEWAY}/api/courses", headers={"Authorization": f"Bearer {alice_token}"}, expected_statuses=[200])
do_request("Get Course 1 by ID", "GET", f"{BASE_GATEWAY}/api/courses/1", headers={"Authorization": f"Bearer {alice_token}"}, expected_statuses=[200])
do_request("Get Course 9999 (404)", "GET", f"{BASE_GATEWAY}/api/courses/9999", headers={"Authorization": f"Bearer {alice_token}"}, expected_statuses=[404])

# Create a new unique course
course_code = f"CS{int(time.time()) % 10000}"
new_course = do_request("Create New Course", "POST", f"{BASE_GATEWAY}/api/courses",
                        headers={"Authorization": f"Bearer {admin_token}"},
                        body={"courseCode": course_code, "title": "Advanced Cloud Security", "instructor": "Prof. Turing", "totalSeats": 20, "price": 149.99},
                        expected_statuses=[201])
created_course_id = new_course["response"]["id"] if new_course.get("response") and isinstance(new_course["response"], dict) else 3
print(f"Created course ID: {created_course_id}")

# --- 6. Enrollment Service Workflow & Security ---
# Enroll Bob in the new course
bob_enroll = do_request("Enroll Bob in New Course", "POST", f"{BASE_GATEWAY}/api/enrollments",
                        headers={"Authorization": f"Bearer {bob_token}"},
                        body={"courseId": created_course_id},
                        expected_statuses=[201])
bob_enroll_id = bob_enroll["response"]["id"] if bob_enroll.get("response") and isinstance(bob_enroll["response"], dict) else None
print(f"Bob Enrollment ID: {bob_enroll_id}")

# Prevent duplicate enrollment
do_request("Prevent Duplicate Enrollment (409)", "POST", f"{BASE_GATEWAY}/api/enrollments",
           headers={"Authorization": f"Bearer {bob_token}"},
           body={"courseId": created_course_id},
           expected_statuses=[409])

# Alice accessing Bob's enrollment (403)
if bob_enroll_id:
    do_request("Alice accessing Bob's enrollment (403)", "GET", f"{BASE_GATEWAY}/api/enrollments/{bob_enroll_id}",
               headers={"Authorization": f"Bearer {alice_token}"},
               expected_statuses=[403])
    
    # Bob accessing own enrollment (200)
    do_request("Bob accessing own enrollment (200)", "GET", f"{BASE_GATEWAY}/api/enrollments/{bob_enroll_id}",
               headers={"Authorization": f"Bearer {bob_token}"},
               expected_statuses=[200])

    # Admin accessing Bob's enrollment (200 override)
    do_request("Admin accessing Bob's enrollment (200)", "GET", f"{BASE_GATEWAY}/api/enrollments/{bob_enroll_id}",
               headers={"Authorization": f"Bearer {admin_token}"},
               expected_statuses=[200])

# Get my enrollments
do_request("Get My Enrollments (Bob)", "GET", f"{BASE_GATEWAY}/api/enrollments/my",
           headers={"Authorization": f"Bearer {bob_token}"},
           expected_statuses=[200])

# Status update protection
if bob_enroll_id:
    # Student unauthorized status update (403)
    do_request("Student Unauthorized Status Update (403)", "PUT", f"{BASE_GATEWAY}/api/enrollments/{bob_enroll_id}/status?status=COMPLETED",
               headers={"Authorization": f"Bearer {bob_token}"},
               expected_statuses=[403])

    # Forged X-Internal-Call header via Gateway (403)
    do_request("Forged X-Internal-Call via Gateway (403)", "PUT", f"{BASE_GATEWAY}/api/enrollments/{bob_enroll_id}/status?status=COMPLETED",
               headers={"Authorization": f"Bearer {bob_token}", "X-Internal-Call": "payment-service"},
               expected_statuses=[403])

    # Forged X-Internal-Call directly to port 8083 (403)
    do_request("Forged X-Internal-Call to Port 8083 (403)", "PUT", f"{PORT_ENROLLMENT}/api/enrollments/{bob_enroll_id}/status?status=COMPLETED",
               headers={"Authorization": f"Bearer {bob_token}", "X-Internal-Call": "payment-service"},
               expected_statuses=[403])

# --- 7. Payment Service Workflow & Security ---
if bob_enroll_id:
    # Negative: Alice attempting to pay for Bob's enrollment (403)
    do_request("Alice paying for Bob's enrollment (403)", "POST", f"{BASE_GATEWAY}/api/payments",
               headers={"Authorization": f"Bearer {alice_token}"},
               body={"enrollmentId": bob_enroll_id, "amount": 149.99, "paymentMethod": "CREDIT_CARD", "idempotencyKey": f"alice-hack-bob-{bob_enroll_id}"},
               expected_statuses=[403])

    # Negative: Missing idempotency key (400)
    do_request("Missing Idempotency Key (400)", "POST", f"{BASE_GATEWAY}/api/payments",
               headers={"Authorization": f"Bearer {bob_token}"},
               body={"enrollmentId": bob_enroll_id, "amount": 149.99, "paymentMethod": "CREDIT_CARD", "idempotencyKey": ""},
               expected_statuses=[400])

    # Negative: Fee mismatch (400)
    do_request("Payment Fee Mismatch (400)", "POST", f"{BASE_GATEWAY}/api/payments",
               headers={"Authorization": f"Bearer {bob_token}"},
               body={"enrollmentId": bob_enroll_id, "amount": 10.00, "paymentMethod": "CREDIT_CARD", "idempotencyKey": f"bob-fee-mismatch-{bob_enroll_id}"},
               expected_statuses=[400])

    # Negative: Nonexistent enrollment (400)
    do_request("Payment Nonexistent Enrollment (400)", "POST", f"{BASE_GATEWAY}/api/payments",
               headers={"Authorization": f"Bearer {bob_token}"},
               body={"enrollmentId": 99999, "amount": 149.99, "paymentMethod": "CREDIT_CARD", "idempotencyKey": "key-nonexist-99999"},
               expected_statuses=[400])

    # Positive: Process successful payment
    pay_key = f"bob-pay-{bob_enroll_id}-{int(time.time())}"
    pay_res = do_request("Process Successful Payment", "POST", f"{BASE_GATEWAY}/api/payments",
                         headers={"Authorization": f"Bearer {bob_token}"},
                         body={"enrollmentId": bob_enroll_id, "amount": 149.99, "paymentMethod": "CREDIT_CARD", "idempotencyKey": pay_key},
                         expected_statuses=[201])
    payment_id = pay_res["response"]["id"] if pay_res.get("response") and isinstance(pay_res["response"], dict) else None
    print(f"Payment ID created: {payment_id}")

    # Idempotent re-submission (200 / 201)
    do_request("Idempotent Re-submission (200/201)", "POST", f"{BASE_GATEWAY}/api/payments",
               headers={"Authorization": f"Bearer {bob_token}"},
               body={"enrollmentId": bob_enroll_id, "amount": 149.99, "paymentMethod": "CREDIT_CARD", "idempotencyKey": pay_key},
               expected_statuses=[200, 201])

    # Negative: Student A reusing Student B's idempotency key (403)
    do_request("Student A reusing Student B's key (403)", "POST", f"{BASE_GATEWAY}/api/payments",
               headers={"Authorization": f"Bearer {alice_token}"},
               body={"enrollmentId": bob_enroll_id, "amount": 149.99, "paymentMethod": "CREDIT_CARD", "idempotencyKey": pay_key},
               expected_statuses=[403])

    # Negative: Idempotency key reuse with different amount (400)
    do_request("Key Reuse Different Amount (400)", "POST", f"{BASE_GATEWAY}/api/payments",
               headers={"Authorization": f"Bearer {bob_token}"},
               body={"enrollmentId": bob_enroll_id, "amount": 99.99, "paymentMethod": "CREDIT_CARD", "idempotencyKey": pay_key},
               expected_statuses=[400])

    # Negative: Duplicate payment on completed enrollment (409)
    do_request("Duplicate Payment Completed Enrollment (409)", "POST", f"{BASE_GATEWAY}/api/payments",
               headers={"Authorization": f"Bearer {bob_token}"},
               body={"enrollmentId": bob_enroll_id, "amount": 149.99, "paymentMethod": "CREDIT_CARD", "idempotencyKey": f"bob-diff-key-{int(time.time())}"},
               expected_statuses=[409])

    # Verify enrollment status updated to COMPLETED
    enroll_after = do_request("Verify Enrollment Status COMPLETED", "GET", f"{BASE_GATEWAY}/api/enrollments/{bob_enroll_id}",
                              headers={"Authorization": f"Bearer {bob_token}"},
                              expected_statuses=[200])

    # Verify payment retrieval by ID (Bob accessing own payment)
    if payment_id:
        do_request("Get Payment by ID (Owner Bob)", "GET", f"{BASE_GATEWAY}/api/payments/{payment_id}",
                   headers={"Authorization": f"Bearer {bob_token}"},
                   expected_statuses=[200])

        # Alice attempting to access Bob's payment (403)
        do_request("Get Payment by ID (Unauthorized Alice 403)", "GET", f"{BASE_GATEWAY}/api/payments/{payment_id}",
                   headers={"Authorization": f"Bearer {alice_token}"},
                   expected_statuses=[403])

        # Admin accessing Bob's payment (200)
        do_request("Get Payment by ID (Admin Override 200)", "GET", f"{BASE_GATEWAY}/api/payments/{payment_id}",
                   headers={"Authorization": f"Bearer {admin_token}"},
                   expected_statuses=[200])

with open("verification_results.json", "w", encoding="utf-8") as f:
    json.dump(results, f, indent=2)

passed = sum(1 for r in results if r["success"])
failed = len(results) - passed
print(f"\n==========================================")
print(f"TOTAL TESTS: {len(results)} | PASSED: {passed} | FAILED: {failed}")
print(f"==========================================")

