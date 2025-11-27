# Quick Start Guide - Payment Gateway

This guide will help you quickly set up and test the payment gateway.

## Choose Your Setup Method

### 🐳 Option 1: Docker (Recommended - Easiest!)

**Prerequisites:**
- Docker 20.10+
- Docker Compose 2.0+

**Steps:**

1. **Clone & Configure**
```bash
git clone <repository-url>
cd payment-gateway
cp .env.example .env
# Edit .env with your credentials
```

2. **Start Everything**
```bash
# Linux/Mac
./start.sh

# Windows
start.bat

# Or manually
docker-compose up -d
```

3. **Verify**
```bash
# Check health
curl http://localhost:8080/actuator/health

# View logs
docker-compose logs -f payment-gateway
```

✅ **Done!** Skip to Step 4 (Test the Payment Flow)

---

### 💻 Option 2: Manual Setup

**Prerequisites:**
- PostgreSQL running on localhost:5432
- Java 17 installed
- Maven installed

## Step 1: Setup Database

```sql
-- Create database
CREATE DATABASE payment_gateway;
```

## Step 2: Configure Environment

Create a `.env` file in the project root (or set environment variables):

```bash
# Minimum required configuration for testing
DB_HOST=localhost
DB_PORT=5432
DB_NAME=payment_gateway
DB_USERNAME=postgres
DB_PASSWORD=your_password

# For testing, use test/sandbox keys
STRIPE_SECRET_KEY=sk_test_your_test_key_here
PAYMOB_API_KEY=your_test_key_here
PAYMOB_CARD_INTEGRATION_ID=your_test_integration_id
PAYMOB_IFRAME_ID=your_test_iframe_id

API_KEY=test-api-key-12345
```

## Step 3: Run the Application

```bash
# Build and run
mvn clean spring-boot:run
```

The application will:
- Start on port 8080
- Automatically create database tables
- Insert sample data (countries, products, users)

## Step 4: Test the Payment Flow

### View API Documentation

Open your browser and go to:
```
http://localhost:8080/swagger-ui.html
```

### Test Payment Initiation (US User - Stripe)

Using cURL:

```bash
curl -X POST http://localhost:8080/api/payments/initiate \
  -H "Content-Type: application/json" \
  -d '{
    "userId": 1,
    "productId": 1,
    "countryId": 1
  }'
```

Expected response:
```json
{
  "transactionId": 1,
  "redirectUrl": "https://checkout.stripe.com/pay/...",
  "amount": 9.99,
  "currency": "USD",
  "gateway": "STRIPE",
  "status": "PENDING"
}
```

### Test Payment Initiation (Egypt User - Paymob)

```bash
curl -X POST http://localhost:8080/api/payments/initiate \
  -H "Content-Type: application/json" \
  -d '{
    "userId": 3,
    "productId": 1,
    "countryId": 4
  }'
```

Expected response:
```json
{
  "transactionId": 2,
  "redirectUrl": "https://accept.paymob.com/api/acceptance/iframes/...",
  "amount": 250.00,
  "currency": "EGP",
  "gateway": "PAYMOB",
  "status": "PENDING"
}
```

### Check Transaction Status

```bash
curl http://localhost:8080/api/payments/transaction/1
```

### Get All User Transactions

```bash
curl http://localhost:8080/api/payments/user/1/transactions
```

## Sample Data

After the application starts, you'll have:

### Countries
- US (ID: 1) - Stripe
- UK (ID: 2) - Stripe
- Canada (ID: 3) - Stripe
- Egypt (ID: 4) - Paymob
- Germany (ID: 5) - Stripe
- France (ID: 6) - Stripe
- Australia (ID: 7) - Stripe

### Products
1. Premium Subscription - Monthly ($9.99 USD / 250 EGP)
2. Premium Subscription - Yearly ($99.99 USD / 2400 EGP)
3. Pro Plan - Monthly ($29.99 USD / 750 EGP)
4. Enterprise Plan - Monthly ($99.99 USD / 2500 EGP)
5. Basic Plan - Monthly ($4.99 USD / 125 EGP)

### Users
1. John Doe (US)
2. Jane Smith (UK)
3. Ahmed Hassan (Egypt)
4. Emily Johnson (Canada)
5. Mohamed Ali (Egypt)

## Payment Flow Explanation

### 1. User initiates payment
```
POST /api/payments/initiate
```

### 2. System flow:
1. Validates user, product, and country
2. Calculates price (country-specific or base price)
3. Selects gateway based on country
4. Creates transaction record
5. Calls gateway API to initialize payment
6. Returns redirect URL to frontend

### 3. User redirected to gateway
The returned `redirectUrl` should be used to redirect the user to the payment gateway's checkout page.

### 4. User completes payment
User enters payment details on the gateway's page.

### 5. Gateway sends callback (webhook)
Gateway calls your webhook endpoint to confirm payment status:
- Stripe: `POST /api/payments/callback/stripe`
- Paymob: `POST /api/payments/callback/paymob`

### 6. Check transaction status
Frontend can poll or check transaction status:
```
GET /api/payments/transaction/{id}
```

## Testing Different Scenarios

### Test 1: US User Pays for Premium Monthly
```json
{
  "userId": 1,
  "productId": 1,
  "countryId": 1
}
```
Expected: Stripe gateway, $9.99 USD

### Test 2: Egypt User Pays for Premium Monthly
```json
{
  "userId": 3,
  "productId": 1,
  "countryId": 4
}
```
Expected: Paymob gateway, 250 EGP (localized price)

### Test 3: UK User Pays for Enterprise Plan
```json
{
  "userId": 2,
  "productId": 4,
  "countryId": 2
}
```
Expected: Stripe gateway, $99.99 USD

### Test 4: Invalid User
```json
{
  "userId": 999,
  "productId": 1,
  "countryId": 1
}
```
Expected: 404 Not Found error

## Troubleshooting

### Database Connection Error
```
Error: Connection refused
```
**Solution**: Make sure PostgreSQL is running and credentials are correct in `.env`

### Flyway Migration Error
```
Error: Schema validation failed
```
**Solution**: Drop and recreate the database:
```sql
DROP DATABASE payment_gateway;
CREATE DATABASE payment_gateway;
```

### Payment Gateway Error
```
Error: Failed to initialize Stripe/Paymob payment
```
**Solution**: 
1. Check if API keys are correct
2. Ensure you're using test/sandbox keys for development
3. Check gateway account is active
4. Review application logs for detailed error

### Application Won't Start
```
Error: Port 8080 already in use
```
**Solution**: 
1. Stop other applications using port 8080
2. Or change port in `application.properties`:
```properties
server.port=8081
```

## Health Check

To verify the application is running:

```bash
curl http://localhost:8080/actuator/health
```

Expected response:
```json
{
  "status": "UP"
}
```

## Next Steps

1. ✅ Test basic payment initiation
2. ✅ Verify different gateways (Stripe vs Paymob)
3. ✅ Test country-specific pricing
4. ⏳ Implement webhook handlers for payment confirmation
5. ⏳ Add frontend integration
6. ⏳ Test with actual Stripe test cards
7. ⏳ Test with actual Paymob sandbox

## Useful Links

- **Swagger UI**: http://localhost:8080/swagger-ui.html
- **API Docs**: http://localhost:8080/api-docs
- **Health Check**: http://localhost:8080/actuator/health
- **Metrics**: http://localhost:8080/actuator/metrics

## Docker Commands

If you're using Docker:

```bash
# Start services
docker-compose up -d

# Stop services
docker-compose down

# View logs
docker-compose logs -f

# Rebuild
docker-compose up --build

# Access database
docker-compose exec postgres psql -U postgres -d payment_gateway

# Check service status
docker-compose ps
```

See [DOCKER.md](DOCKER.md) for complete Docker documentation.

## Development Tips

### View SQL Queries
The application logs all SQL queries in DEBUG mode. Check console output to see:
- Database queries being executed
- Transaction creation
- Price calculations
- Gateway calls

### Testing with Stripe Test Cards
Use these test cards in Stripe checkout:
- **Success**: 4242 4242 4242 4242
- **Decline**: 4000 0000 0000 0002
- **Requires Authentication**: 4000 0025 0000 3155

### Monitoring
- All payment operations are logged with timestamps
- Transaction status changes are logged
- Gateway API calls are logged with request/response details

## Need Help?

Check the full [README.md](README.md) for comprehensive documentation.



