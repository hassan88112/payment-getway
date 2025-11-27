# Payment Gateway Backend

A robust multi-country payment gateway backend built with Spring Boot 3, supporting both Stripe and Paymob payment processors. This system automatically routes payments to the appropriate gateway based on the user's country.

## Features

- **Multi-Gateway Support**: Integrates with Stripe and Paymob
- **Automatic Gateway Routing**: Intelligently routes payments based on country
- **Country-Specific Pricing**: Supports different pricing and currencies per country
- **Transaction Management**: Complete transaction lifecycle tracking
- **RESTful API**: Well-documented REST endpoints
- **Database Migrations**: Automated schema management with Flyway
- **Exception Handling**: Comprehensive error handling and validation
- **API Documentation**: Interactive Swagger/OpenAPI documentation

## Tech Stack

- **Java 17**
- **Spring Boot 3.2.0**
- **Spring Data JPA**
- **PostgreSQL**
- **Flyway** (Database migrations)
- **Stripe Java SDK**
- **Lombok**
- **Springdoc OpenAPI** (API documentation)

## Prerequisites

Before you begin, ensure you have the following installed:

- Java 17 or higher
- Maven 3.6+
- PostgreSQL 12+
- Stripe account (for testing: [https://stripe.com](https://stripe.com))
- Paymob account (for testing: [https://paymob.com](https://paymob.com))

## Setup Instructions

You can run the application either with **Docker** (recommended) or **manually**.

### Option 1: Docker Setup (Recommended) 🐳

The easiest way to get started:

#### 1. Prerequisites
- Docker 20.10+
- Docker Compose 2.0+

#### 2. Configure Environment

```bash
cp .env.example .env
```

Edit `.env` with your credentials (see `.env.example` for all options).

#### 3. Start Everything

```bash
docker-compose up -d
```

This will:
- Start PostgreSQL database
- Build and start the application
- Run database migrations automatically
- Expose the app on port 8080

#### 4. Verify

```bash
# Check services
docker-compose ps

# Check health
curl http://localhost:8080/actuator/health

# View logs
docker-compose logs -f payment-gateway
```

#### 5. Stop

```bash
docker-compose down
```

**For detailed Docker instructions, see [DOCKER.md](DOCKER.md)**

---

### Option 2: Manual Setup

#### 1. Clone the Repository

```bash
git clone <repository-url>
cd payment-gateway
```

#### 2. Database Setup

Create a PostgreSQL database:

```sql
CREATE DATABASE payment_gateway;
```

#### 3. Environment Configuration

Copy the example environment file and configure your settings:

```bash
cp .env.example .env
```

Edit the `.env` file with your credentials:

```env
# Database Configuration
DB_HOST=localhost
DB_PORT=5432
DB_NAME=payment_gateway
DB_USERNAME=postgres
DB_PASSWORD=your_password

# API Security
API_KEY=your_secure_api_key

# Stripe Configuration
STRIPE_SECRET_KEY=sk_test_your_stripe_secret_key
STRIPE_WEBHOOK_SECRET=whsec_your_webhook_secret

# Paymob Configuration
PAYMOB_API_KEY=your_paymob_api_key
PAYMOB_CARD_INTEGRATION_ID=your_integration_id
PAYMOB_IFRAME_ID=your_iframe_id
PAYMOB_HMAC_SECRET=your_hmac_secret
```

#### 4. Build the Project

```bash
mvn clean install
```

#### 5. Run the Application

```bash
mvn spring-boot:run
```

The application will start on `http://localhost:8080`

#### 6. Database Migrations

Flyway will automatically run migrations on startup. The following will be created:

- All required tables (country, users, products, product_prices, transactions)
- Sample data (countries, products, users, pricing)

## API Documentation

Once the application is running, access the interactive API documentation at:

```
http://localhost:8080/swagger-ui.html
```

## API Endpoints

### Payment Endpoints

#### Initiate Payment

Create a new payment transaction and get redirect URL.

**Endpoint:** `POST /api/payments/initiate`

**Request Body:**
```json
{
  "userId": 1,
  "productId": 1,
  "countryId": 1
}
```

**Response:**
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

#### Get Transaction Status

Retrieve the current status of a transaction.

**Endpoint:** `GET /api/payments/transaction/{transactionId}`

**Response:**
```json
{
  "id": 1,
  "userId": 1,
  "userName": "John Doe",
  "productId": 1,
  "productName": "Premium Subscription - Monthly",
  "amount": 9.99,
  "currency": "USD",
  "status": "SUCCESS",
  "gateway": "STRIPE",
  "gatewayTransactionId": "pi_xxxxxxxxxxxxx",
  "createdAt": "2025-11-23T10:30:00",
  "updatedAt": "2025-11-23T10:31:00"
}
```

#### Get User Transactions

Retrieve all transactions for a specific user.

**Endpoint:** `GET /api/payments/user/{userId}/transactions`

**Response:**
```json
[
  {
    "id": 1,
    "userId": 1,
    "userName": "John Doe",
    "productId": 1,
    "productName": "Premium Subscription - Monthly",
    "amount": 9.99,
    "currency": "USD",
    "status": "SUCCESS",
    "gateway": "STRIPE",
    "gatewayTransactionId": "pi_xxxxxxxxxxxxx",
    "createdAt": "2025-11-23T10:30:00",
    "updatedAt": "2025-11-23T10:31:00"
  }
]
```

### Webhook Endpoints

#### Stripe Webhook
**Endpoint:** `POST /api/payments/callback/stripe`

#### Paymob Webhook
**Endpoint:** `POST /api/payments/callback/paymob`

## Payment Flow

### 1. Payment Initiation

```
User Request → Validate User/Product/Country → Calculate Price → 
Select Gateway → Create Transaction → Initialize Payment → 
Return Redirect URL
```

### 2. Gateway Routing

- **Egypt (EG)** → Paymob
- **All other countries** → Stripe

### 3. Pricing Logic

1. Check if country-specific pricing exists in `product_prices` table
2. If found, use country-specific price and currency
3. Otherwise, use product's base price (defaults to USD)

## Database Schema

### Tables

1. **country** - Stores countries and their assigned payment gateways
2. **users** - User information with country association
3. **products** - Products with base pricing
4. **product_prices** - Country-specific pricing overrides
5. **transactions** - Payment transaction records

### Sample Data

The database is pre-seeded with:

- 7 countries (US, UK, CA, EG, DE, FR, AU)
- 5 products with various pricing tiers
- Country-specific pricing for Egypt in EGP
- 5 sample users

## Testing

### Using cURL

**Initiate a payment:**

```bash
curl -X POST http://localhost:8080/api/payments/initiate \
  -H "Content-Type: application/json" \
  -d '{
    "userId": 1,
    "productId": 1,
    "countryId": 1
  }'
```

**Check transaction status:**

```bash
curl http://localhost:8080/api/payments/transaction/1
```

### Using Postman

1. Import the API endpoints from Swagger UI
2. Set up environment variables for base URL
3. Test each endpoint with sample data

## Configuration

### Application Properties

Key configuration properties are located in `src/main/resources/application.properties`:

- Database connection settings
- JPA/Hibernate configuration
- Flyway migration settings
- Logging configuration
- Actuator endpoints
- API documentation settings

### Gateway Configuration

Gateway-specific settings are managed in:

- `GatewayConfig.java` - Loads environment variables
- `application.properties` - Defines gateway URLs and settings

## Security

### Environment Variables

All sensitive information (API keys, secrets) must be stored in environment variables:

- Never commit `.env` files to version control
- Use `.env.example` as a template
- `.env` is already included in `.gitignore`

### API Authentication

Currently implements basic API key authentication. For production:

- Implement OAuth 2.0 or JWT authentication
- Use Spring Security for comprehensive security
- Enable HTTPS/TLS
- Implement rate limiting

### Webhook Verification

For production deployment:

- **Stripe**: Verify webhook signatures using `STRIPE_WEBHOOK_SECRET`
- **Paymob**: Verify HMAC signatures using `PAYMOB_HMAC_SECRET`

## Monitoring

### Health Checks

**Endpoint:** `GET /actuator/health`

### Metrics

**Endpoint:** `GET /actuator/metrics`

### Logging

Logs are configured with different levels:

- Application logs: `DEBUG` level
- SQL logs: `DEBUG` level
- Spring logs: `INFO` level

## Error Handling

The application implements comprehensive error handling:

- **400 Bad Request**: Validation errors
- **404 Not Found**: Resource not found
- **500 Internal Server Error**: Unexpected errors
- **502 Bad Gateway**: Payment gateway errors

All errors return a standardized JSON response:

```json
{
  "status": 404,
  "error": "Not Found",
  "message": "User not found with ID: 999",
  "timestamp": "2025-11-23T10:30:00",
  "path": "/api/payments/initiate"
}
```

## Troubleshooting

### Common Issues

1. **Database Connection Failed**
   - Verify PostgreSQL is running
   - Check database credentials in `.env`
   - Ensure database exists

2. **Flyway Migration Errors**
   - Check if tables already exist
   - Clear database and restart application
   - Verify migration files are in correct directory

3. **Payment Gateway Errors**
   - Verify API keys are correct
   - Check gateway account is active
   - Review gateway API documentation for changes

4. **Build Failures**
   - Ensure Java 17 is installed
   - Clear Maven cache: `mvn clean`
   - Update dependencies: `mvn clean install -U`

## Development

### Project Structure

```
src/main/java/com/payment/gateway/
├── config/          # Configuration classes
├── controller/      # REST controllers
├── dto/             # Data transfer objects
├── exception/       # Exception classes and handlers
├── gateway/         # Payment gateway implementations
├── model/           # JPA entities
├── repository/      # Spring Data repositories
└── service/         # Business logic services
```

### Adding a New Payment Gateway

1. Implement the `PaymentGateway` interface
2. Add configuration properties in `application.properties`
3. Update `GatewayFactory` to include the new gateway
4. Add gateway type to `PaymentGatewayType` enum
5. Update country mappings in database

## Production Considerations

Before deploying to production:

1. **Security**
   - Enable Spring Security
   - Implement proper authentication/authorization
   - Use strong API keys and rotate regularly
   - Enable HTTPS

2. **Database**
   - Use connection pooling
   - Implement proper backup strategy
   - Monitor database performance
   - Set up read replicas if needed

3. **Monitoring**
   - Set up application monitoring (e.g., Prometheus, Grafana)
   - Configure log aggregation (e.g., ELK stack)
   - Set up alerts for failures
   - Monitor payment success rates

4. **Performance**
   - Implement caching for frequently accessed data
   - Add database indexes for query optimization
   - Consider async processing for webhooks
   - Implement retry logic with exponential backoff

5. **Testing**
   - Write comprehensive unit tests
   - Implement integration tests
   - Test with actual payment gateways in sandbox mode
   - Load test the application

## License

[Specify your license here]

## Docker Deployment

The project includes complete Docker support:

- **Dockerfile** - Multi-stage optimized build
- **docker-compose.yml** - Production-ready configuration
- **docker-compose.dev.yml** - Development with hot reload
- **DOCKER.md** - Complete Docker documentation

### Quick Docker Commands

```bash
# Start services
docker-compose up -d

# View logs
docker-compose logs -f

# Stop services
docker-compose down

# Rebuild
docker-compose up --build

# Access database
docker-compose exec postgres psql -U postgres -d payment_gateway
```

See [DOCKER.md](DOCKER.md) for complete Docker documentation.

## Support

For issues, questions, or contributions, please [open an issue](link-to-issues) or contact the development team.
