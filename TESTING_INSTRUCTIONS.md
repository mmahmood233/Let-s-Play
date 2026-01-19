# Testing Instructions for Auditors

## Quick Start

### 1. Prerequisites
- Java 17+ installed
- Maven installed
- MongoDB running (Docker or local installation)
- Postman (optional, for GUI testing)

### 2. Start the Application

```bash
# Navigate to project directory
cd /path/to/Let-s-Play

# Ensure MongoDB is running
docker ps | grep mongodb
# If not running: docker start mongodb
# Or: docker run -d -p 27017:27017 --name mongodb mongo:latest

# Start the application
mvn spring-boot:run

# Wait for: "Started LetsPlayApplication"
```

### 3. Import Postman Collection

1. Open Postman
2. Click "Import" button
3. Select `LetsPlay_API_Tests.postman_collection.json`
4. Collection will appear in left sidebar
5. Run tests in order (they build on each other)

### 4. Or Use cURL Commands

All test cases are documented in `AUDIT_TESTS.md` with complete cURL commands.

---

## Test Execution Order

### Phase 1: Authentication (Required First)
1. Register User → Saves `user_token` and `user_id`
2. Register Admin → Saves `admin_token` and `admin_id`
3. Test Login
4. Test Invalid Login

### Phase 2: User CRUD Operations
5. Get All Users (with admin token)
6. Get All Users (with user token - should fail)
7. Get User By ID
8. Update Own Profile
9. Try Update Other Profile (should fail)
10. Delete User (admin only)

### Phase 3: Product CRUD Operations
11. Get All Products (no auth - public)
12. Create Product (with auth)
13. Try Create Product (no auth - should fail)
14. Get Product By ID (no auth - public)
15. Update Own Product
16. Delete Product

### Phase 4: Exception Handling
17. Get Non-Existing User (404)
18. Register Duplicate Email (409)
19. Invalid Email Format (400)
20. Missing Required Fields (400)
21. Invalid Product Price (400)

---

## Expected Test Results

| Test | Expected Status | Expected Behavior |
|------|----------------|-------------------|
| Register User | 201 | Returns token, no password in response |
| Register Admin | 201 | Returns token with ADMIN role |
| Login Valid | 200 | Returns token |
| Login Invalid | 401 | Error message |
| Get All Users (Admin) | 200 | Returns array of users |
| Get All Users (User) | 403 | Forbidden error |
| Get User By ID | 200 | Returns user, no password |
| Update Own Profile | 200 | Returns updated user |
| Update Other Profile | 403 | Forbidden error |
| Delete User (Admin) | 204 | No content |
| Get Products (Public) | 200 | Works without auth |
| Create Product | 201 | Returns product with owner info |
| Create Product (No Auth) | 401/403 | Denied |
| Get Product By ID | 200 | Works without auth |
| Update Own Product | 200 | Returns updated product |
| Delete Product | 204 | No content |
| Non-Existing Resource | 404 | Not found error |
| Duplicate Email | 409 | Conflict error |
| Invalid Email | 400 | Validation errors |
| Missing Fields | 400 | Validation errors |
| Invalid Price | 400 | Validation error |

---

## Verification Checklist

### ✅ Functional Requirements

- [ ] Application starts without errors
- [ ] All User CRUD operations work correctly
- [ ] All Product CRUD operations work correctly
- [ ] Authentication (register/login) works
- [ ] JWT tokens are generated and validated
- [ ] Role-based authorization works (Admin vs User)
- [ ] Public endpoints accessible without auth
- [ ] Protected endpoints require authentication
- [ ] Exception handling returns proper HTTP codes
- [ ] No 5XX errors (all errors handled)

### ✅ Security Requirements

- [ ] Passwords hashed in database (check MongoDB)
- [ ] Passwords never returned in API responses
- [ ] Input validation prevents invalid data
- [ ] Email validation works
- [ ] Size constraints enforced
- [ ] MongoDB injection attempts fail
- [ ] Unauthorized access denied (403)
- [ ] Invalid tokens rejected (401)

### ✅ Code Quality

- [ ] `@Document` annotation on entities
- [ ] `@Id` annotation on ID fields
- [ ] `@RestController` on controllers
- [ ] `@GetMapping`, `@PostMapping`, etc. used correctly
- [ ] `@PreAuthorize` for role-based access
- [ ] `@EnableWebSecurity` and `@EnableMethodSecurity` present
- [ ] Validation annotations on DTOs
- [ ] Constructor injection used (not @Autowired fields)
- [ ] Clean code principles followed

---

## Common Issues & Solutions

### Issue: Port 8080 already in use
```bash
lsof -ti:8080 | xargs kill -9
```

### Issue: MongoDB connection refused
```bash
# Check if MongoDB is running
docker ps | grep mongodb

# If not running
docker start mongodb

# Or start new container
docker run -d -p 27017:27017 --name mongodb mongo:latest
```

### Issue: Token expired
- Tokens expire after 24 hours
- Re-run authentication tests to get new tokens

### Issue: Tests fail due to missing data
- Run tests in order (authentication first)
- Some tests depend on data from previous tests

---

## Manual Testing with cURL

If you prefer command-line testing, use the examples in `AUDIT_TESTS.md`.

Example workflow:
```bash
# 1. Register and save token
RESPONSE=$(curl -X POST http://localhost:8080/api/auth/register \
  -H "Content-Type: application/json" \
  -d '{"name":"Test","email":"test@test.com","password":"password123","role":"USER"}')

# 2. Extract token (using jq)
TOKEN=$(echo $RESPONSE | jq -r '.token')

# 3. Use token for authenticated requests
curl http://localhost:8080/api/users \
  -H "Authorization: Bearer $TOKEN"
```

---

## Database Verification

### Check MongoDB Data
```bash
# Connect to MongoDB
docker exec -it mongodb mongosh

# In MongoDB shell
use letsplay

# View users (passwords should be hashed)
db.users.find().pretty()

# View products
db.products.find().pretty()

# Exit
exit
```

### Verify Password Hashing
- Passwords should start with `$2a$` or `$2b$` (BCrypt)
- Passwords should NOT be plain text
- Each password should be different even if same input (salt)

---

## Test Report Template

```
# Let's Play API - Test Report

## Test Environment
- Date: [DATE]
- Tester: [NAME]
- Application Version: 1.0.0
- MongoDB Version: [VERSION]

## Functional Tests
- [ ] Authentication: PASS/FAIL
- [ ] User CRUD: PASS/FAIL
- [ ] Product CRUD: PASS/FAIL
- [ ] Authorization: PASS/FAIL
- [ ] Exception Handling: PASS/FAIL
- [ ] Public Endpoints: PASS/FAIL

## Security Tests
- [ ] Password Hashing: PASS/FAIL
- [ ] Input Validation: PASS/FAIL
- [ ] Sensitive Data Protection: PASS/FAIL
- [ ] MongoDB Injection Prevention: PASS/FAIL

## Code Quality
- [ ] Annotations: PASS/FAIL
- [ ] Dependency Injection: PASS/FAIL
- [ ] Clean Code Principles: PASS/FAIL

## Issues Found
[List any issues]

## Overall Result
PASS / FAIL

## Notes
[Additional observations]
```

---

## Support

For questions or issues:
1. Check `AUDIT_TESTS.md` for detailed test cases
2. Check `SETUP.md` for setup instructions
3. Check `QUICK_START.md` for quick reference
4. Review application logs for error details
