# 🔑 Get FREE Test Credentials - Step by Step Guide

Complete guide to get **FREE test/sandbox** credentials for Paymob (Egypt) and Stripe (Other Countries)

---

## 🇪🇬 PAYMOB - Free Test Account

### Step 1: Sign Up for Paymob Test Account

1. **Visit Paymob Registration**:
   - Go to: https://accept.paymob.com/portal2/en/register
   - Or use test portal: https://accept-staging.paymob.com/portal2/en/register

2. **Fill Registration Form**:
   ```
   - Full Name: [Your Name]
   - Email: [Your Email]
   - Password: [Strong Password]
   - Company Name: [Test Company]
   - Phone Number: [Your Phone]
   ```

3. **Verify Email**:
   - Check your email inbox
   - Click the verification link

4. **Login**:
   - Go to: https://accept.paymob.com/portal2/en/login
   - Enter your credentials

---

### Step 2: Get Paymob API Key

1. **Navigate to Settings**:
   - Click on your profile (top right)
   - Go to: **Settings** → **Account Info**

2. **Copy API Key**:
   - Find: **API Key**
   - Click to reveal or copy
   - Save it: `ZXlKaGJHY2lPaUpJVXpVeE1pSXNJblI1Y0NJNklrcFhWQ0o5...` (example)

---

### Step 3: Get Integration ID

1. **Navigate to Payment Integrations**:
   - Go to: **Developers** → **Payment Integrations**

2. **Find Card Integration**:
   - Look for: **Card Payment** or **Online Card**
   - Copy the **Integration ID**
   - Example: `123456`

3. **If No Integration Exists**:
   - Click: **Create New Integration**
   - Select: **Online Card**
   - Save and copy the ID

---

### Step 4: Get iFrame ID

1. **Navigate to iFrames**:
   - Go to: **Developers** → **iFrame**

2. **Copy iFrame ID**:
   - Find your default iFrame
   - Copy the **iFrame ID**
   - Example: `654321`

3. **If No iFrame Exists**:
   - Click: **Create New iFrame**
   - Configure settings
   - Save and copy the ID

---

### Step 5: Get HMAC Secret

1. **Navigate to Security Settings**:
   - Go to: **Settings** → **Security**

2. **Find HMAC Secret**:
   - Look for: **HMAC Secret Key**
   - Copy it
   - Example: `9A1B2C3D4E5F6G7H8I9J0K1L2M3N4O5P`

---

## 💳 STRIPE - Free Test Account

### Step 1: Sign Up for Stripe Test Account

1. **Visit Stripe Registration**:
   - Go to: https://dashboard.stripe.com/register
   - Stripe automatically provides test mode for all accounts!

2. **Fill Registration Form**:
   ```
   - Email: [Your Email]
   - Full Name: [Your Name]
   - Country: [Your Country]
   - Password: [Strong Password]
   ```

3. **Verify Email**:
   - Check your email
   - Click verification link

4. **Login to Dashboard**:
   - Go to: https://dashboard.stripe.com/login
   - You'll see **Test Mode** toggle (top right)

---

### Step 2: Ensure Test Mode is Active

1. **Check Mode Toggle**:
   - Look at top-right corner
   - Should see: **Test mode** (with toggle switch)
   - Make sure it's ON (orange/active)

---

### Step 3: Get Test API Keys

1. **Navigate to API Keys**:
   - Go to: **Developers** → **API keys**
   - Or direct link: https://dashboard.stripe.com/test/apikeys

2. **Copy Secret Key**:
   - Find: **Secret key**
   - Click: **Reveal test key**
   - Copy: `sk_test_51Abc123...` (starts with `sk_test_`)
   - **NEVER use live keys (sk_live_)!**

3. **Copy Publishable Key** (Optional):
   - Find: **Publishable key**
   - Copy: `pk_test_51Abc123...`
   - (Not needed for backend, but good to have)

---

### Step 4: Get Webhook Secret (Optional)

1. **Navigate to Webhooks**:
   - Go to: **Developers** → **Webhooks**
   - Click: **Add endpoint**

2. **Configure Webhook**:
   ```
   Endpoint URL: http://your-domain.com/api/payments/callback/stripe
   Description: Payment Gateway Webhook
   Events to send: Select all checkout events
   ```

3. **Get Signing Secret**:
   - After creating, click on the webhook
   - Find: **Signing secret**
   - Copy: `whsec_abc123...`

---

## 📝 Update Your .env File

Once you have all credentials, open PowerShell and run:

```powershell
notepad .env
```

Replace the mock values with your REAL test credentials:

```env
# Database Configuration (keep as is)
DB_NAME=payment_gateway
DB_USERNAME=paymentuser
DB_PASSWORD=password
DB_ROOT_PASSWORD=rootpassword
DB_PORT=3307

# API Security (keep as is)
API_KEY=test-api-key-123

# === STRIPE CONFIGURATION (Replace these) ===
STRIPE_SECRET_KEY=sk_test_YOUR_REAL_STRIPE_SECRET_KEY_HERE
STRIPE_WEBHOOK_SECRET=whsec_YOUR_REAL_WEBHOOK_SECRET_HERE

# === PAYMOB CONFIGURATION (Replace these) ===
PAYMOB_API_KEY=YOUR_REAL_PAYMOB_API_KEY_HERE
PAYMOB_CARD_INTEGRATION_ID=YOUR_REAL_INTEGRATION_ID
PAYMOB_IFRAME_ID=YOUR_REAL_IFRAME_ID
PAYMOB_HMAC_SECRET=YOUR_REAL_HMAC_SECRET

# Spring Profile (keep as is)
SPRING_PROFILES_ACTIVE=default
```

---

## 🔄 Restart Application

After updating `.env`, restart Docker:

```powershell
# Stop containers
docker-compose down

# Start with new credentials
docker-compose up -d

# Wait for startup
Start-Sleep -Seconds 25

# Check health
Invoke-RestMethod -Uri http://localhost:8080/actuator/health
```

---

## 🧪 Test Real Payments

### Test Egypt Payment (Paymob)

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

**Expected Response (with real credentials):**
```json
{
  "transactionId": 1,
  "redirectUrl": "https://accept.paymob.com/api/acceptance/iframes/654321?payment_token=real_token_here",
  "amount": 250.00,
  "currency": "EGP",
  "gateway": "PAYMOB",
  "status": "PENDING"
}
```

**You can click the redirectUrl to see the actual Paymob payment page!**

---

### Test USA Payment (Stripe)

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

**Expected Response (with real credentials):**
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

**You can click the redirectUrl to see the actual Stripe checkout page!**

---

## 🧪 Stripe Test Card Numbers

When testing Stripe checkout, use these test cards:

### Successful Payment
```
Card Number: 4242 4242 4242 4242
Expiry: Any future date (e.g., 12/25)
CVC: Any 3 digits (e.g., 123)
ZIP: Any 5 digits (e.g., 12345)
```

### Failed Payment
```
Card Number: 4000 0000 0000 0002
Expiry: Any future date
CVC: Any 3 digits
```

### Requires Authentication (3D Secure)
```
Card Number: 4000 0027 6000 3184
Expiry: Any future date
CVC: Any 3 digits
```

More test cards: https://stripe.com/docs/testing#cards

---

## 🧪 Paymob Test Card Numbers

For Paymob test environment:

### Successful Payment
```
Card Number: 4987 6543 2100 0001
Expiry: 12/25
CVC: 123
```

### Failed Payment
```
Card Number: 4987 6543 2100 0002
Expiry: 12/25
CVC: 123
```

---

## ✅ Verification Checklist

After setting up credentials:

- [ ] Signed up for Paymob test account
- [ ] Got Paymob API Key
- [ ] Got Paymob Integration ID
- [ ] Got Paymob iFrame ID
- [ ] Got Paymob HMAC Secret
- [ ] Signed up for Stripe test account
- [ ] Confirmed Stripe is in TEST mode
- [ ] Got Stripe Test Secret Key (starts with sk_test_)
- [ ] Updated .env file with all credentials
- [ ] Restarted Docker containers
- [ ] Tested Egypt payment (Paymob)
- [ ] Tested USA payment (Stripe)
- [ ] Received real redirect URLs
- [ ] Clicked redirect URLs and saw payment pages

---

## 🔒 Important Security Notes

### ✅ DO:
- ✅ Use TEST/SANDBOX credentials for development
- ✅ Keep .env file in .gitignore
- ✅ Test with test card numbers provided
- ✅ Use different credentials for production

### ❌ DON'T:
- ❌ Never commit .env file to Git
- ❌ Never use production/live API keys for testing
- ❌ Never share your API keys publicly
- ❌ Never use real card numbers for testing

---

## 📖 Official Documentation

### Paymob:
- **Documentation**: https://docs.paymob.com/
- **API Reference**: https://docs.paymob.com/docs/api-overview
- **Test Cards**: https://docs.paymob.com/docs/test-cards

### Stripe:
- **Documentation**: https://stripe.com/docs
- **API Reference**: https://stripe.com/docs/api
- **Test Cards**: https://stripe.com/docs/testing
- **Dashboard**: https://dashboard.stripe.com/test/dashboard

---

## ❓ Troubleshooting

### Issue: Can't find Paymob API Key
**Solution**: Go to Settings → Account Info, scroll down to find API Key section

### Issue: Paymob returns authentication error
**Solution**: Double-check API key is copied completely (they're very long)

### Issue: Stripe key starts with sk_live_
**Solution**: You're using LIVE keys! Switch to TEST mode in dashboard

### Issue: Still getting 502 errors
**Solution**: 
1. Verify credentials are correct
2. Make sure no spaces before/after keys in .env
3. Restart containers: `docker-compose down && docker-compose up -d`
4. Check logs: `docker-compose logs payment-gateway`

---

## 🎯 Quick Setup Script

Run this after updating .env:

```powershell
# Stop old containers
docker-compose down

# Start with new configuration
docker-compose up -d

# Wait for startup
Write-Host "Waiting for application to start..." -ForegroundColor Yellow
Start-Sleep -Seconds 30

# Test health
Write-Host "`nChecking application health..." -ForegroundColor Yellow
Invoke-RestMethod -Uri http://localhost:8080/actuator/health

# Test Egypt payment
Write-Host "`nTesting Egypt Payment (Paymob)..." -ForegroundColor Green
$egyptBody = @{ userId = 3; productId = 1; countryIsoCode = "EG" } | ConvertTo-Json
Invoke-RestMethod -Uri "http://localhost:8080/api/payments/initiate" -Method Post -ContentType "application/json" -Body $egyptBody

# Test US payment
Write-Host "`nTesting USA Payment (Stripe)..." -ForegroundColor Green
$usBody = @{ userId = 1; productId = 1; countryIsoCode = "US" } | ConvertTo-Json
Invoke-RestMethod -Uri "http://localhost:8080/api/payments/initiate" -Method Post -ContentType "application/json" -Body $usBody

Write-Host "`n✅ All tests completed!" -ForegroundColor Green
```

---

## 🎉 Summary

1. **Sign up** for both Paymob and Stripe (FREE test accounts)
2. **Get credentials** from each dashboard
3. **Update .env** file with real test credentials
4. **Restart** Docker containers
5. **Test** both Egypt (Paymob) and USA (Stripe) payments
6. **Click** redirect URLs to see actual payment pages
7. **Use test cards** to complete test payments

**Both services are FREE for testing - no credit card required!**

---

## 📞 Need Help?

- **Paymob Support**: https://accept.paymob.com/portal2/en/support
- **Stripe Support**: https://support.stripe.com/
- **Project Documentation**: See `README.md`

**Happy Testing! 🚀**

