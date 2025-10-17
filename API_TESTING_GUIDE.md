# ChatterCart API Testing Guide

## Prerequisites
1. **Set JWT Secret Environment Variable**
   ```powershell
   $env:JWT_SECRET_B64="dGVzdC1zZWNyZXQta2V5LWZvci1qd3QtdG9rZW4tc2lnbmluZy1hbmQtdmFsaWRhdGlvbi1tdXN0LWJlLXNlY3VyZQ=="
   ```
2. **Start the Application**
   ```powershell
   mvn spring-boot:run
   ```
   Wait for: `Started ChatterCartApplication in ... seconds`

## Method 1: VS Code REST Client (Recommended)
1. Install the **REST Client** extension.
2. Open `test_api.http`.
3. Click **Send Request** above each request in sequence.

### Testing Flow
1. **Register** – copy `accessToken` and `refreshToken`.
2. **Login** – confirm the same credentials work.
3. **Create Store** – replace `YOUR_ACCESS_TOKEN_HERE` with the token from login.
4. **List Stores** – capture the returned store `id`.
5. **Create Product** – replace `STORE_ID` with the captured id.
6. **List Products** – verify the product exists.
7. **Refresh Token** – ensure token rotation works.

## Method 2: PowerShell Commands

### 1. Register User
```powershell
$registerBody = @{
    fullName = "Test User"
    email = "testuser@example.com"
    password = "testpass123"
    birthdate = "1990-01-01"
    role = "SELLER"
    gender = "MALE"
} | ConvertTo-Json

$registerResponse = Invoke-RestMethod -Uri "http://localhost:8080/Auth/Register" -Method POST -ContentType "application/json" -Body $registerBody
$accessToken = $registerResponse.accessToken
Write-Host "Access Token: $accessToken"
```

### 2. Create Store
```powershell
$storeBody = @{
    name = "My Test Store"
    category = "ELECTRONICS"
    address = "123 Test Street"
    contactEmail = "store@example.com"
    phone = "+1234567890"
    description = "Test store"
} | ConvertTo-Json

$storeResponse = Invoke-RestMethod -Uri "http://localhost:8080/api/store/create" -Method POST -ContentType "application/json" -Body $storeBody -Headers @{Authorization="Bearer $accessToken"}
$storeId = $storeResponse.id
Write-Host "Store ID: $storeId"
```

### 3. List Stores
```powershell
$stores = Invoke-RestMethod -Uri "http://localhost:8080/api/store/Stores" -Method GET -Headers @{Authorization="Bearer $accessToken"}
$stores | ConvertTo-Json
```

## Method 3: Postman
1. Create a collection named **ChatterCart APIs**.
2. Add environment variable `baseUrl = http://localhost:8080`.
3. Add environment variable `accessToken` (fill after login).

### Sample Requests
**POST {{baseUrl}}/Auth/Register**
```json
{
    "fullName": "Test User",
    "email": "testuser@example.com",
    "password": "testpass123",
    "birthdate": "1990-01-01",
    "role": "SELLER",
    "gender": "MALE"
}
```

**POST {{baseUrl}}/api/store/create**  
Headers: `Authorization: Bearer {{accessToken}}`
```json
{
    "name": "My Store",
    "category": "ELECTRONICS",
    "address": "123 Test St",
    "contactEmail": "store@example.com",
    "phone": "+1234567890",
    "description": "Test store"
}
```

## Method 4: cURL Commands

### Register
```bash
curl -X POST http://localhost:8080/Auth/Register \
  -H "Content-Type: application/json" \
  -d '{
    "fullName": "Test User",
    "email": "testuser@example.com",
    "password": "testpass123",
    "birthdate": "1990-01-01",
    "role": "SELLER",
    "gender": "MALE"
  }'
```

### Login
```bash
curl -X POST http://localhost:8080/Auth/Login \
  -H "Content-Type: application/json" \
  -d '{
    "email": "testuser@example.com",
    "password": "testpass123"
  }'
```

### Create Store
```bash
curl -X POST http://localhost:8080/api/store/create \
  -H "Content-Type: application/json" \
  -H "Authorization: Bearer YOUR_ACCESS_TOKEN" \
  -d '{
    "name": "My Store",
    "category": "ELECTRONICS",
    "address": "123 Test St",
    "contactEmail": "store@example.com",
    "phone": "+1234567890",
    "description": "Test store"
  }'
```

## Troubleshooting
1. **Port 8080 in use** – terminate the process using `taskkill /F /PID <PID>`.
2. **JWT secret missing** – ensure `JWT_SECRET_B64` is set before starting the app.
3. **401 Unauthorized** – verify the Authorization header is populated.
4. **Token expired** – request a new pair via the refresh endpoint.

## Expected Responses

**Register / Refresh**
```json
{
  "user": {
    "id": 1,
    "fullName": "Test User",
    "email": "testuser@example.com",
    "role": "SELLER",
    "gender": "MALE"
  },
  "accessToken": "eyJ...",
  "refreshToken": "eyJ..."
}
```

**Store**
```json
{
  "id": 1,
  "name": "My Store",
  "category": "ELECTRONICS",
  "address": "123 Test St",
  "contactEmail": "store@example.com",
  "phone": "+1234567890",
  "description": "Test store",
  "ownerName": "Test User",
  "createdAt": "2025-10-07T..."
}
```
