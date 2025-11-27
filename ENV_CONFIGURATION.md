# Environment Configuration Guide

## 🚨 Error: "Failed to get Paymob auth token"

This error occurs because the Paymob API credentials are not configured. Follow the steps below to fix this.

---

## 📝 Quick Fix

### Step 1: Create `.env` File

Create a file named `.env` in the project root directory (`D:\Cursor AI\PaymenyGetway\.env`) with the following content:

```env
# Database Configuration
DB_NAME=payment_gateway
DB_USERNAME=paymentuser
DB_PASSWORD=password
DB_ROOT_PASSWORD=rootpassword
DB_PORT=3307

# API Security
API_KEY=your-api-key-here

# Stripe Configuration (for non-Egypt countries)
STRIPE_SECRET_KEY=sk_test_your_stripe_secret_key_here
STRIPE_WEBHOOK_SECRET=whsec_your_stripe_webhook_secret_here

# Paymob Configuration (for Egypt)
PAYMOB_API_KEY=your_paymob_api_key_here
PAYMOB_CARD_INTEGRATION_ID=your_integration_id_here
PAYMOB_IFRAME_ID=your_iframe_id_here
PAYMOB_HMAC_SECRET=your_hmac_secret_here

# Spring Profile
SPRING_PROFILES_ACTIVE=default
```

---

## 🔑 Getting Real Credentials

### For Paymob (Egypt Payments)

1. **Sign up / Login**: https://accept.paymob.com/portal2/en/register
2. **Get API Key**:
   - Go to: Settings → Account Info → API Key
   - Copy your API Key
3. **Get Integration ID**:
   - Go to: Developers → Payment Integrations
   - Copy the Integration ID for "Card Payment"
4. **Get iFrame ID**:
   - Go to: Developers → iFrame
   - Copy your iFrame ID
5. **Get HMAC Secret**:
   - Go to: Settings → Security → HMAC Secret

### For Stripe (Other Countries)

1. **Sign up / Login**: https://dashboard.stripe.com/register
2. **Get Secret Key**:
   - Go to: Developers → API keys
   - Copy your "Secret key" (starts with `sk_test_`)
3. **Get Webhook Secret** (optional):
   - Go to: Developers → Webhooks → Add endpoint
   - Copy the signing secret (starts with `whsec_`)

---

## 🧪 For Testing Only (Mock Mode)

If you don't have real credentials yet and just want to test the API structure, you can use these **MOCK** values (payments won't actually process):

```env
# Database Configuration
DB_NAME=payment_gateway
DB_USERNAME=paymentuser
DB_PASSWORD=password
DB_ROOT_PASSWORD=rootpassword
DB_PORT=3307

# API Security
API_KEY=test-api-key-123

# Stripe Configuration
STRIPE_SECRET_KEY=sk_test_mock_key_for_testing_only
STRIPE_WEBHOOK_SECRET=whsec_mock_webhook_secret

# Paymob Configuration
PAYMOB_API_KEY=mock_paymob_api_key_for_testing
PAYMOB_CARD_INTEGRATION_ID=123456
PAYMOB_IFRAME_ID=654321
PAYMOB_HMAC_SECRET=mock_hmac_secret

# Spring Profile
SPRING_PROFILES_ACTIVE=default
```

⚠️ **Note**: With mock values, you'll still get errors when trying to process payments, but you can test the API endpoints structure.

---

## 🔄 After Creating .env File

1. **Stop the containers**:
   ```powershell
   docker-compose down
   ```

2. **Restart with new environment**:
   ```powershell
   docker-compose up -d
   ```

3. **Check logs**:
   ```powershell
   docker-compose logs -f payment-gateway
   ```

4. **Test the health endpoint**:
   ```powershell
   Invoke-RestMethod -Uri http://localhost:8080/actuator/health
   ```

---

## 🎯 Testing with Real Credentials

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

**Expected Result** (with real Paymob credentials):
```json
{
  "transactionId": 1,
  "redirectUrl": "https://accept.paymob.com/api/acceptance/iframes/654321?payment_token=...",
  "amount": 250.00,
  "currency": "EGP",
  "gateway": "PAYMOB",
  "status": "PENDING"
}
```

---

### Test US Payment (Stripe)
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

**Expected Result** (with real Stripe credentials):
```json
{
  "transactionId": 2,
  "redirectUrl": "https://checkout.stripe.com/pay/...",
  "amount": 9.99,
  "currency": "USD",
  "gateway": "STRIPE",
  "status": "PENDING"
}
```

---

## 🔒 Security Best Practices

1. **.env file is in .gitignore** - Never commit it to Git
2. **Use test keys for development** - Don't use production keys
3. **Keep credentials secret** - Don't share them publicly
4. **Rotate keys regularly** - Change them periodically
5. **Use different keys per environment** - Dev, staging, production

---

## 📂 File Location

The `.env` file should be created at:
```
D:\Cursor AI\PaymenyGetway\.env
```

Same level as `docker-compose.yml`

---

## ❓ Troubleshooting

### Error: "Failed to get Paymob auth token"
**Cause**: Paymob API key is invalid or not set  
**Solution**: Update `PAYMOB_API_KEY` in .env with real credentials

### Error: "Failed to create Stripe session"
**Cause**: Stripe secret key is invalid or not set  
**Solution**: Update `STRIPE_SECRET_KEY` in .env with real credentials

### Error: "Environment variable not found"
**Cause**: .env file not loaded  
**Solution**: 
1. Ensure .env file exists in project root
2. Restart Docker containers: `docker-compose down && docker-compose up -d`

---

## 📖 Additional Resources

- **Paymob Documentation**: https://docs.paymob.com/
- **Stripe Documentation**: https://stripe.com/docs/api
- **Project README**: See `README.md` for full setup guide
- **Postman Guide**: See `POSTMAN_GUIDE.md` for testing examples

---

## ✅ Summary

1. Create `.env` file in project root
2. Add your Paymob and Stripe credentials
3. Restart Docker containers
4. Test payments for both gateways

**With proper credentials, payments to Egypt will use Paymob, and all other countries will use Stripe!**

