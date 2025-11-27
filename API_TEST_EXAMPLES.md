# API Testing Examples

Quick reference for testing the Payment Gateway API endpoints.

## Base URL
```
http://localhost:8080
```

---

## 🌍 Gateway Routing Logic

The system **automatically routes** payments to the appropriate gateway based on the country ISO code:

- 🇪🇬 **Egypt (EG)** → **Paymob** (with localized EGP pricing)
- 🌎 **All Other Countries** → **Stripe** (USD pricing)

You only need to provide the 2-letter ISO code, and the system handles the rest!

---

## 📋 Postman Examples

### 1️⃣ Initiate Payment - Egypt (Paymob Gateway)

**Endpoint:** `POST /api/payments/initiate`

**Postman Setup:**
- Method: `POST`
- URL: `http://localhost:8080/api/payments/initiate`
- Headers:
  - `Content-Type: application/json`
- Body (raw JSON):

```json
{
  "userId": 3,
  "productId": 1,
  "countryIsoCode": "EG"
}
```

**Expected Response:**
```json
{
  "transactionId": 1,
  "redirectUrl": "https://accept.paymob.com/api/acceptance/iframes/123456?payment_token=xyz...",
  "amount": 250.00,
  "currency": "EGP",
  "gateway": "PAYMOB",
  "status": "PENDING"
}
```

**What Happens:**
- User: Ahmed Hassan (Egypt)
- Product: Premium Subscription - Monthly
- Gateway: **Paymob** (automatically selected because ISO code is "EG")
- Price: **250.00 EGP** (localized for Egypt)
- User is redirected to Paymob's payment page

---

### 2️⃣ Initiate Payment - United States (Stripe Gateway)

**Endpoint:** `POST /api/payments/initiate`

**Postman Setup:**
- Method: `POST`
- URL: `http://localhost:8080/api/payments/initiate`
- Headers:
  - `Content-Type: application/json`
- Body (raw JSON):

```json
{
  "userId": 1,
  "productId": 1,
  "countryIsoCode": "US"
}
```

**Expected Response:**
```json
{
  "transactionId": 2,
  "redirectUrl": "https://checkout.stripe.com/pay/cs_test_abc123...",
  "amount": 9.99,
  "currency": "USD",
  "gateway": "STRIPE",
  "status": "PENDING"
}
```

**What Happens:**
- User: John Doe (United States)
- Product: Premium Subscription - Monthly
- Gateway: **Stripe** (automatically selected because ISO code is "US")
- Price: **9.99 USD** (default pricing)
- User is redirected to Stripe's checkout page

---

### 3️⃣ Initiate Payment - United Kingdom (Stripe Gateway)

**Endpoint:** `POST /api/payments/initiate`

**Postman Setup:**
- Method: `POST`
- URL: `http://localhost:8080/api/payments/initiate`
- Headers:
  - `Content-Type: application/json`
- Body (raw JSON):

```json
{
  "userId": 2,
  "productId": 2,
  "countryIsoCode": "GB"
}
```

**Expected Response:**
```json
{
  "transactionId": 3,
  "redirectUrl": "https://checkout.stripe.com/pay/cs_test_def456...",
  "amount": 99.99,
  "currency": "USD",
  "gateway": "STRIPE",
  "status": "PENDING"
}
```

**What Happens:**
- User: Jane Smith (United Kingdom)
- Product: Premium Subscription - Yearly
- Gateway: **Stripe** (automatically selected because ISO code is "GB")
- Price: **99.99 USD**
- User is redirected to Stripe's checkout page

---

### 4️⃣ Initiate Payment - Egypt Pro Plan (Paymob)

**Endpoint:** `POST /api/payments/initiate`

**Postman Setup:**
- Method: `POST`
- URL: `http://localhost:8080/api/payments/initiate`
- Headers:
  - `Content-Type: application/json`
- Body (raw JSON):

```json
{
  "userId": 5,
  "productId": 3,
  "countryIsoCode": "EG"
}
```

**Expected Response:**
```json
{
  "transactionId": 4,
  "redirectUrl": "https://accept.paymob.com/api/acceptance/iframes/789012?payment_token=abc...",
  "amount": 750.00,
  "currency": "EGP",
  "gateway": "PAYMOB",
  "status": "PENDING"
}
```

**What Happens:**
- User: Mohamed Ali (Egypt)
- Product: Pro Plan - Monthly
- Gateway: **Paymob** (automatically selected for Egypt)
- Price: **750.00 EGP** (localized pricing)

---

### 5️⃣ Get Transaction Status

**Endpoint:** `GET /api/payments/transaction/{transactionId}`

**Postman Setup:**
- Method: `GET`
- URL: `http://localhost:8080/api/payments/transaction/1`

**Expected Response:**
```json
{
  "id": 1,
  "userId": 3,
  "userName": "Ahmed Hassan",
  "productId": 1,
  "productName": "Premium Subscription - Monthly",
  "amount": 250.00,
  "currency": "EGP",
  "status": "PENDING",
  "gateway": "PAYMOB",
  "gatewayTransactionId": "paymob_txn_123456",
  "createdAt": "2025-11-27T10:30:00",
  "updatedAt": "2025-11-27T10:30:00"
}
```

---

### 6️⃣ Get User Transactions

**Endpoint:** `GET /api/payments/user/{userId}/transactions`

**Postman Setup:**
- Method: `GET`
- URL: `http://localhost:8080/api/payments/user/3/transactions`

**Expected Response:**
```json
[
  {
    "id": 1,
    "userId": 3,
    "userName": "Ahmed Hassan",
    "productId": 1,
    "productName": "Premium Subscription - Monthly",
    "amount": 250.00,
    "currency": "EGP",
    "status": "PENDING",
    "gateway": "PAYMOB",
    "gatewayTransactionId": "paymob_txn_123456",
    "createdAt": "2025-11-27T10:30:00",
    "updatedAt": "2025-11-27T10:30:00"
  }
]
```

---

## 🧪 Test Scenarios

### ✅ Scenario 1: Egypt User Pays with Paymob
```json
{
  "userId": 3,
  "productId": 1,
  "countryIsoCode": "EG"
}
```
**Expected Result:**
- Gateway: **PAYMOB**
- Amount: **250.00 EGP**
- Currency: **EGP**

---

### ✅ Scenario 2: US User Pays with Stripe
```json
{
  "userId": 1,
  "productId": 1,
  "countryIsoCode": "US"
}
```
**Expected Result:**
- Gateway: **STRIPE**
- Amount: **9.99 USD**
- Currency: **USD**

---

### ✅ Scenario 3: UK User Pays Yearly Plan with Stripe
```json
{
  "userId": 2,
  "productId": 2,
  "countryIsoCode": "GB"
}
```
**Expected Result:**
- Gateway: **STRIPE**
- Amount: **99.99 USD**
- Currency: **USD**

---

### ✅ Scenario 4: Canada User Pays with Stripe
```json
{
  "userId": 4,
  "productId": 3,
  "countryIsoCode": "CA"
}
```
**Expected Result:**
- Gateway: **STRIPE**
- Amount: **29.99 USD**
- Currency: **USD**

---

### ✅ Scenario 5: Egypt User Pays Enterprise Plan with Paymob
```json
{
  "userId": 5,
  "productId": 4,
  "countryIsoCode": "EG"
}
```
**Expected Result:**
- Gateway: **PAYMOB**
- Amount: **2500.00 EGP**
- Currency: **EGP**

---

## ❌ Error Scenarios

### Error 1: Invalid Country ISO Code
```json
{
  "userId": 1,
  "productId": 1,
  "countryIsoCode": "XX"
}
```
**Expected Response:** 404 Not Found
```json
{
  "status": 404,
  "error": "Not Found",
  "message": "Country not found with ISO code: XX",
  "timestamp": "2025-11-27T10:30:00",
  "path": "/api/payments/initiate"
}
```

---

### Error 2: Invalid ISO Code Format (lowercase)
```json
{
  "userId": 1,
  "productId": 1,
  "countryIsoCode": "eg"
}
```
**Expected Response:** 400 Bad Request
```json
{
  "status": 400,
  "error": "Bad Request",
  "message": "Validation failed",
  "details": [
    "countryIsoCode: Country ISO code must be 2 uppercase letters (e.g., EG, US)"
  ],
  "timestamp": "2025-11-27T10:30:00",
  "path": "/api/payments/initiate"
}
```

---

### Error 3: Missing Country ISO Code
```json
{
  "userId": 1,
  "productId": 1
}
```
**Expected Response:** 400 Bad Request
```json
{
  "status": 400,
  "error": "Bad Request",
  "message": "Validation failed",
  "details": [
    "countryIsoCode: Country ISO code is required"
  ],
  "timestamp": "2025-11-27T10:30:00",
  "path": "/api/payments/initiate"
}
```

---

### Error 4: Invalid User
```json
{
  "userId": 999,
  "productId": 1,
  "countryIsoCode": "US"
}
```
**Expected Response:** 404 Not Found
```json
{
  "status": 404,
  "error": "Not Found",
  "message": "User not found with ID: 999",
  "timestamp": "2025-11-27T10:30:00",
  "path": "/api/payments/initiate"
}
```

---

## 🔄 cURL Examples

### Egypt Payment (Paymob):
```bash
curl -X POST http://localhost:8080/api/payments/initiate \
  -H "Content-Type: application/json" \
  -d '{
    "userId": 3,
    "productId": 1,
    "countryIsoCode": "EG"
  }'
```

### US Payment (Stripe):
```bash
curl -X POST http://localhost:8080/api/payments/initiate \
  -H "Content-Type: application/json" \
  -d '{
    "userId": 1,
    "productId": 1,
    "countryIsoCode": "US"
  }'
```

### Get Transaction Status:
```bash
curl http://localhost:8080/api/payments/transaction/1
```

### Get User Transactions:
```bash
curl http://localhost:8080/api/payments/user/3/transactions
```

---

## 💻 PowerShell Examples (Windows)

### Egypt Payment (Paymob):
```powershell
$body = @{
    userId = 3
    productId = 1
    countryIsoCode = "EG"
} | ConvertTo-Json

Invoke-RestMethod -Uri "http://localhost:8080/api/payments/initiate" `
  -Method Post `
  -ContentType "application/json" `
  -Body $body
```

### US Payment (Stripe):
```powershell
$body = @{
    userId = 1
    productId = 1
    countryIsoCode = "US"
} | ConvertTo-Json

Invoke-RestMethod -Uri "http://localhost:8080/api/payments/initiate" `
  -Method Post `
  -ContentType "application/json" `
  -Body $body
```

---

## 📊 Reference Data

### Countries & Gateway Routing
| ISO Code | Country Name | Gateway | Currency |
|----------|--------------|---------|----------|
| EG | Egypt | **PAYMOB** | EGP |
| US | United States | **STRIPE** | USD |
| GB | United Kingdom | **STRIPE** | USD |
| CA | Canada | **STRIPE** | USD |
| DE | Germany | **STRIPE** | USD |
| FR | France | **STRIPE** | USD |
| AU | Australia | **STRIPE** | USD |

### Products & Pricing
| ID | Product Name | USD Price | EGP Price |
|----|-------------|-----------|-----------|
| 1 | Premium Subscription - Monthly | 9.99 | 250.00 |
| 2 | Premium Subscription - Yearly | 99.99 | 2400.00 |
| 3 | Pro Plan - Monthly | 29.99 | 750.00 |
| 4 | Enterprise Plan - Monthly | 99.99 | 2500.00 |
| 5 | Basic Plan - Monthly | 4.99 | 125.00 |

### Test Users
| ID | Name | Email | Country (ISO) |
|----|------|-------|---------------|
| 1 | John Doe | john.doe@example.com | US |
| 2 | Jane Smith | jane.smith@example.com | GB |
| 3 | Ahmed Hassan | ahmed.hassan@example.com | EG |
| 4 | Emily Johnson | emily.johnson@example.com | CA |
| 5 | Mohamed Ali | mohamed.ali@example.com | EG |

---

## 🎯 Postman Collection Import

You can import all examples into Postman:

1. **Open Postman**
2. Click **Import**
3. Select **Raw Text**
4. Paste any cURL command from above
5. Click **Continue** → **Import**

Or create a new collection manually with all the examples above.

---

## 📖 Interactive API Documentation

For a better testing experience with visual interface:

```
http://localhost:8080/swagger-ui.html
```

**Swagger UI Features:**
- ✅ Try APIs directly in browser
- ✅ See all request/response schemas
- ✅ View validation rules
- ✅ Test all endpoints interactively
- ✅ Automatic request validation

---

## 🔑 Key Differences: Egypt (Paymob) vs Other Countries (Stripe)

### Payment Request - Egypt 🇪🇬
```json
{
  "userId": 3,
  "productId": 1,
  "countryIsoCode": "EG"
}
```
**Result:** Paymob, 250.00 EGP

### Payment Request - USA 🇺🇸
```json
{
  "userId": 1,
  "productId": 1,
  "countryIsoCode": "US"
}
```
**Result:** Stripe, 9.99 USD

### Payment Request - UK 🇬🇧
```json
{
  "userId": 2,
  "productId": 1,
  "countryIsoCode": "GB"
}
```
**Result:** Stripe, 9.99 USD

---

## ✨ Quick Test Summary

**To test Paymob (Egypt):**
- Use `"countryIsoCode": "EG"`
- Expect: PAYMOB gateway, EGP currency, localized pricing

**To test Stripe (Any other country):**
- Use any other ISO code: `"US"`, `"GB"`, `"CA"`, `"DE"`, etc.
- Expect: STRIPE gateway, USD currency, standard pricing

**The system automatically routes based on ISO code - no manual gateway selection needed!**
