# 📮 Postman Testing Guide

Complete guide for testing the Payment Gateway API with Postman

---

## 🚀 Quick Start - Import Collection

### Method 1: Import JSON File (Recommended)

1. Open Postman
2. Click **Import** button (top left)
3. Click **Upload Files**
4. Select `Payment_Gateway_API.postman_collection.json`
5. Click **Import**
6. ✅ Done! All requests are ready to use

### Method 2: Import via Link

1. Open Postman
2. Click **Import**
3. Select **Link** tab
4. Paste the raw GitHub URL of `Payment_Gateway_API.postman_collection.json`
5. Click **Continue** → **Import**

---

## 🌍 Understanding Gateway Routing

### Automatic Routing Based on Country ISO Code

The system **automatically** routes payments to the correct gateway:

| Country ISO Code | Gateway | Currency | Example |
|------------------|---------|----------|---------|
| 🇪🇬 **EG** | **Paymob** | **EGP** | Egypt users get localized pricing |
| 🇺🇸 **US** | **Stripe** | **USD** | United States |
| 🇬🇧 **GB** | **Stripe** | **USD** | United Kingdom |
| 🇨🇦 **CA** | **Stripe** | **USD** | Canada |
| 🇩🇪 **DE** | **Stripe** | **USD** | Germany |
| 🇫🇷 **FR** | **Stripe** | **USD** | France |
| 🇦🇺 **AU** | **Stripe** | **USD** | Australia |

**Rule:** Only Egypt (EG) uses Paymob. All other countries use Stripe.

---

## 📝 Key Request Examples

### 1️⃣ Egypt Payment (Paymob) - MUST USE THIS FORMAT

```json
{
  "userId": 3,
  "productId": 1,
  "countryIsoCode": "EG"
}
```

**What you'll get:**
- ✅ Gateway: PAYMOB
- ✅ Currency: EGP
- ✅ Amount: 250.00 (localized Egyptian pricing)
- ✅ Redirect URL: Paymob payment page

---

### 2️⃣ USA Payment (Stripe) - MUST USE THIS FORMAT

```json
{
  "userId": 1,
  "productId": 1,
  "countryIsoCode": "US"
}
```

**What you'll get:**
- ✅ Gateway: STRIPE
- ✅ Currency: USD
- ✅ Amount: 9.99 (standard USD pricing)
- ✅ Redirect URL: Stripe checkout page

---

### 3️⃣ UK Payment (Stripe)

```json
{
  "userId": 2,
  "productId": 2,
  "countryIsoCode": "GB"
}
```

**What you'll get:**
- ✅ Gateway: STRIPE
- ✅ Currency: USD
- ✅ Amount: 99.99 (yearly plan)

---

## 🎯 Testing Different Scenarios

### Test Paymob Gateway (Egypt Only)
Use any Egypt user with country code `"EG"`:

```json
{
  "userId": 3,  // Ahmed Hassan
  "productId": 1,
  "countryIsoCode": "EG"
}
```

```json
{
  "userId": 5,  // Mohamed Ali
  "productId": 3,
  "countryIsoCode": "EG"
}
```

---

### Test Stripe Gateway (Any Other Country)
Use any non-Egypt country code:

**US Example:**
```json
{
  "userId": 1,
  "productId": 1,
  "countryIsoCode": "US"
}
```

**UK Example:**
```json
{
  "userId": 2,
  "productId": 2,
  "countryIsoCode": "GB"
}
```

**Canada Example:**
```json
{
  "userId": 4,
  "productId": 3,
  "countryIsoCode": "CA"
}
```

---

## 🔑 Important Rules

### ✅ DO's:
- ✅ Use **2-letter uppercase** ISO codes: `"EG"`, `"US"`, `"GB"`
- ✅ Use `countryIsoCode` field (NOT `countryId`)
- ✅ Test both Paymob (EG) and Stripe (other countries)
- ✅ Check the response to see which gateway was selected

### ❌ DON'Ts:
- ❌ Don't use lowercase: `"eg"`, `"us"` (will fail validation)
- ❌ Don't use old `countryId` field (deprecated)
- ❌ Don't use invalid ISO codes: `"XX"`, `"ABC"`
- ❌ Don't specify gateway manually (it's automatic)

---

## 📦 Postman Collection Structure

The imported collection includes these folders:

### 1. Payment Operations
- ✅ Initiate Payment - Egypt (Paymob)
- ✅ Initiate Payment - USA (Stripe)
- ✅ Initiate Payment - UK (Stripe)
- ✅ Initiate Payment - Canada (Stripe)
- ✅ Initiate Payment - Egypt Pro Plan (Paymob)

### 2. Transaction Status
- ✅ Get Transaction Status
- ✅ Get User Transactions
- ✅ Get US User Transactions

### 3. Error Scenarios
- ❌ Invalid Country ISO Code
- ❌ Invalid ISO Code Format (lowercase)
- ❌ Missing Country ISO Code
- ❌ Invalid User ID
- ❌ Invalid Product ID

### 4. Health & Status
- ✅ Health Check

---

## 🧪 Step-by-Step Testing Guide

### Step 1: Start the Application
```bash
# Windows
start.bat

# Linux/Mac
./start.sh
```

Wait for the application to start (port 8080)

---

### Step 2: Import Postman Collection
Follow the [Quick Start](#-quick-start---import-collection) section above

---

### Step 3: Test Egypt Payment (Paymob)

1. Open **Payment Operations** folder
2. Click **Initiate Payment - Egypt (Paymob)**
3. Click **Send**
4. Verify response:
   ```json
   {
     "transactionId": 1,
     "redirectUrl": "https://accept.paymob.com/...",
     "amount": 250.00,
     "currency": "EGP",
     "gateway": "PAYMOB",
     "status": "PENDING"
   }
   ```

✅ **Success Indicators:**
- Gateway = PAYMOB
- Currency = EGP
- Amount is in Egyptian Pounds (e.g., 250.00)

---

### Step 4: Test US Payment (Stripe)

1. Open **Payment Operations** folder
2. Click **Initiate Payment - USA (Stripe)**
3. Click **Send**
4. Verify response:
   ```json
   {
     "transactionId": 2,
     "redirectUrl": "https://checkout.stripe.com/...",
     "amount": 9.99,
     "currency": "USD",
     "gateway": "STRIPE",
     "status": "PENDING"
   }
   ```

✅ **Success Indicators:**
- Gateway = STRIPE
- Currency = USD
- Amount is in US Dollars (e.g., 9.99)

---

### Step 5: Test Transaction Status

1. Copy the `transactionId` from previous response
2. Open **Transaction Status** folder
3. Click **Get Transaction Status**
4. Replace `1` in URL with your transaction ID
5. Click **Send**

---

### Step 6: Test Error Scenarios

1. Open **Error Scenarios** folder
2. Try each request to see proper error handling
3. Verify you get appropriate error messages

---

## 🎨 Customizing Requests

### Change User
```json
{
  "userId": 1,  // Change this (1-5)
  "productId": 1,
  "countryIsoCode": "US"
}
```

### Change Product
```json
{
  "userId": 1,
  "productId": 2,  // Change this (1-5)
  "countryIsoCode": "US"
}
```

### Change Country (and Gateway)
```json
{
  "userId": 1,
  "productId": 1,
  "countryIsoCode": "GB"  // Change this: EG (Paymob) or US/GB/CA/etc (Stripe)
}
```

---

## 📊 Available Test Data

### Users
| ID | Name | Country |
|----|------|---------|
| 1 | John Doe | US |
| 2 | Jane Smith | GB |
| 3 | Ahmed Hassan | EG |
| 4 | Emily Johnson | CA |
| 5 | Mohamed Ali | EG |

### Products
| ID | Product | USD Price | EGP Price |
|----|---------|-----------|-----------|
| 1 | Premium Monthly | 9.99 | 250.00 |
| 2 | Premium Yearly | 99.99 | 2400.00 |
| 3 | Pro Monthly | 29.99 | 750.00 |
| 4 | Enterprise Monthly | 99.99 | 2500.00 |
| 5 | Basic Monthly | 4.99 | 125.00 |

### Countries
| ISO Code | Country | Gateway |
|----------|---------|---------|
| EG | Egypt | PAYMOB |
| US | United States | STRIPE |
| GB | United Kingdom | STRIPE |
| CA | Canada | STRIPE |
| DE | Germany | STRIPE |
| FR | France | STRIPE |
| AU | Australia | STRIPE |

---

## 💡 Pro Tips

### Tip 1: Use Variables
Set up environment variables in Postman:
- `base_url`: `http://localhost:8080`
- `transaction_id`: Store from response
- `user_id`: Store for testing

### Tip 2: Save Responses
Click **Save Response** after each request to compare results later

### Tip 3: Use Tests Tab
Add to the **Tests** tab to auto-verify responses:
```javascript
pm.test("Status code is 200", function () {
    pm.response.to.have.status(200);
});

pm.test("Gateway is Paymob for Egypt", function () {
    var jsonData = pm.response.json();
    pm.expect(jsonData.gateway).to.eql("PAYMOB");
    pm.expect(jsonData.currency).to.eql("EGP");
});
```

### Tip 4: Collection Runner
Use Collection Runner to run all tests sequentially:
1. Click on collection name
2. Click **Run**
3. Select requests to run
4. Click **Run Payment Gateway API**

---

## 🔍 Troubleshooting

### Error: Connection refused
**Solution:** Make sure the application is running on port 8080
```bash
# Check if running
curl http://localhost:8080/actuator/health
```

### Error: 404 Not Found (Country)
**Solution:** Check your ISO code is valid and uppercase
```json
❌ "countryIsoCode": "eg"  // Wrong - lowercase
✅ "countryIsoCode": "EG"  // Correct - uppercase
```

### Error: 400 Bad Request (Validation)
**Solution:** Check all required fields are present
```json
✅ Required fields:
- userId (number)
- productId (number)
- countryIsoCode (2-letter uppercase string)
```

### Wrong Gateway Selected
**Solution:** Verify country ISO code
```json
"countryIsoCode": "EG"  → PAYMOB ✅
"countryIsoCode": "US"  → STRIPE ✅
"countryIsoCode": "GB"  → STRIPE ✅
```

---

## 🌐 Alternative: Swagger UI

If you prefer a web interface:

```
http://localhost:8080/swagger-ui.html
```

Swagger UI provides:
- Interactive API documentation
- Try endpoints directly in browser
- See all schemas and validation rules
- No import needed

---

## 📞 Need Help?

- Check `API_TEST_EXAMPLES.md` for detailed cURL examples
- Visit Swagger UI for interactive testing
- Review `README.md` for setup instructions

---

## ✅ Quick Verification Checklist

Before testing, ensure:
- [ ] Application is running (port 8080)
- [ ] Postman collection imported
- [ ] Database is seeded with test data
- [ ] You understand the routing: EG → Paymob, Others → Stripe

**Happy Testing! 🚀**

