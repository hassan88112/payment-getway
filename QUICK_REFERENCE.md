# ⚡ Quick Reference Card

## 🎯 Payment Request Format

### Egypt Payment (Paymob)
```json
{
  "userId": 3,
  "productId": 1,
  "countryIsoCode": "EG"
}
```
→ **Paymob**, **250.00 EGP**

---

### US Payment (Stripe)
```json
{
  "userId": 1,
  "productId": 1,
  "countryIsoCode": "US"
}
```
→ **Stripe**, **9.99 USD**

---

## 🌍 Gateway Routing

| ISO Code | Gateway | Currency |
|----------|---------|----------|
| **EG** | Paymob | EGP |
| **US** | Stripe | USD |
| **GB** | Stripe | USD |
| **CA** | Stripe | USD |
| Others | Stripe | USD |

---

## 📡 API Endpoint

```
POST http://localhost:8080/api/payments/initiate
```

---

## ✅ Valid ISO Codes

```
EG  US  GB  CA  DE  FR  AU
```
(Must be UPPERCASE)

---

## ❌ Common Errors

```json
❌ "countryIsoCode": "eg"       // lowercase
❌ "countryIsoCode": "USA"      // 3 letters
❌ "countryId": 1               // old format
❌ Missing countryIsoCode       // required field

✅ "countryIsoCode": "EG"       // CORRECT
✅ "countryIsoCode": "US"       // CORRECT
```

---

## 🚀 Postman Quick Start

1. Import: `Payment_Gateway_API.postman_collection.json`
2. Run: "Initiate Payment - Egypt (Paymob)"
3. Run: "Initiate Payment - USA (Stripe)"

---

## 📖 Documentation

- **Full API Examples**: `API_TEST_EXAMPLES.md`
- **Postman Guide**: `POSTMAN_GUIDE.md`
- **Changes**: `CHANGES_SUMMARY.md`
- **Swagger UI**: `http://localhost:8080/swagger-ui.html`

---

## 🎯 Test Data

### Users
- **1** - John Doe (US)
- **2** - Jane Smith (GB)
- **3** - Ahmed Hassan (EG) ← Use for Paymob
- **4** - Emily Johnson (CA)
- **5** - Mohamed Ali (EG) ← Use for Paymob

### Products
- **1** - Premium Monthly (9.99 USD / 250 EGP)
- **2** - Premium Yearly (99.99 USD / 2400 EGP)
- **3** - Pro Monthly (29.99 USD / 750 EGP)
- **4** - Enterprise (99.99 USD / 2500 EGP)
- **5** - Basic (4.99 USD / 125 EGP)

---

## 💡 Remember

1. Only **EG** uses **Paymob**
2. Everything else uses **Stripe**
3. ISO codes must be **UPPERCASE**
4. Use `countryIsoCode` (NOT `countryId`)

---

**That's it! Happy testing! 🚀**

