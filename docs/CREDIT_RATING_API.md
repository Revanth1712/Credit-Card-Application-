# CreditFlow — Credit Rating Service API

**Owner:** Member 3 | **Version:** 1.0 | **Currency:** INR (₹)

## 1. Service overview

The Credit Rating Service retrieves an existing customer score or calculates and persists a new score using the configured business rules.

| Configuration | Value |
|---|---|
| Service | `credit-rating-service` |
| Local base URL | `http://localhost:8082/api/v1` |
| Proposed gateway base URL | `http://localhost:8080/api/v1` |
| Database | `credit_rating_db` |
| Content type | `application/json` |

## 2. Endpoint summary

| Method | Path | Consumer |
|---|---|---|
| GET | `/api/v1/credit-scores/{customerId}` | Frontend through gateway |
| POST | `/api/v1/internal/credit-scores/calculate` | Backend services / local testing |
| GET | `/actuator/health` | Developers / monitoring |

## 3. Retrieve credit score

**GET** `http://localhost:8082/api/v1/credit-scores/CUS1001`

Path parameter: `customerId` (string), the customer identifier supplied by the Application Service. No request body.

**200 OK — example response**

```json
{
  "customerId": "CUS1001",
  "creditScore": 500,
  "scoreSource": "EXISTING",
  "updatedAt": "2026-12-31T11:17:40.489446"
}
```

Returns 404 if no score is stored. During asynchronous processing, this may mean the score is not ready; use the Application Service status endpoint to distinguish pending applications from unknown customers once integrated.

## 4. Calculate credit score (internal)

**POST** `http://localhost:8082/api/v1/internal/credit-scores/calculate`

Header: `Content-Type: application/json`

```json
{
  "customerId": "CUS1001",
  "annualSalary": 250000,
  "existingCardCount": 1
}
```

| Field | Type | Required | Validation |
|---|---|---|---|
| `customerId` | string | Yes | Nonblank, maximum 100 characters |
| `annualSalary` | number | Yes | Nonnegative INR amount, up to 13 integer and 2 fractional digits |
| `existingCardCount` | integer | Yes | Nonnegative |

**200 OK — example for a new customer**

```json
{
  "customerId": "CUS1001",
  "creditScore": 500,
  "scoreSource": "CALCULATED",
  "updatedAt": "2026-12-31T11:17:40.489446"
}
```

If the customer already has a score, the service returns the stored score with `scoreSource: "EXISTING"` rather than recalculating it. Use fresh customer IDs for new-score tests. The frontend should not call this internal endpoint directly.

## 5. Response schema

| Field | Type | Description |
|---|---|---|
| `customerId` | string | Customer identifier |
| `creditScore` | integer | Stored or calculated score |
| `scoreSource` | string | `EXISTING` or `CALCULATED` |
| `updatedAt` | string | Local ISO-8601 date/time of stored record; no timezone offset guaranteed |

## 6. Business rules

Rules are evaluated in this order; the first applicable rule wins.

| Priority | Condition | Score |
|---|---|---|
| 1 | Existing score found | Stored score |
| 2 | Two or more existing cards | 300 |
| 3 | Annual salary above ₹2,00,000 | 500 |
| 4 | Annual salary ₹50,000–₹2,00,000 inclusive | 150 |
| 5 | Annual salary below ₹50,000 | 50 |

Amounts are INR, retaining the original numerical thresholds rather than converting USD amounts. Rule precedence and thresholds require team/trainer confirmation. These are hackathon-specific rules, not real-world credit bureau scoring.

Card eligibility is owned by Member 4. Proposed mapping: 500 → Platinum (₹40,000), 300 → Gold (₹20,000), 150 → Visa (₹10,000), 50 → additional documents required. Confirm with Member 4; do not treat the score response as final approval.

## 7. Error handling

| HTTP status | Meaning |
|---|---|
| 200 | Successful retrieval or calculation |
| 400 | Invalid fields or malformed request body |
| 404 | Credit score not found |
| 500 | Unexpected service error |

Example validation error (400):

```json
{
  "timestamp": "2026-12-31T11:20:00",
  "status": 400,
  "message": "Validation failed",
  "errors": {
    "annualSalary": "Salary cannot be negative"
  }
}
```

Example not found (404):

```json
{
  "timestamp": "2026-12-31T11:20:00",
  "status": 404,
  "message": "Credit score not found",
  "errors": {}
}
```

Timestamps are illustrative. Validation messages can vary by violated constraint.

## 8. React / Axios integration

Install Axios if it is not already installed: `npm install axios`.

Example for Vite (JavaScript):

```javascript
import axios from 'axios';

const api = axios.create({
  baseURL: import.meta.env.VITE_API_BASE_URL || 'http://localhost:8080/api/v1',
});

export async function getCreditScore(customerId) {
  const { data } = await api.get(
    `/credit-scores/${encodeURIComponent(customerId)}`
  );
  return data;
}
```

Set `VITE_API_BASE_URL=http://localhost:8080/api/v1` in the frontend `.env` once the gateway is ready. For local service testing use `http://localhost:8082/api/v1`; direct browser calls may require CORS configuration or a Vite proxy. Authentication must follow the team's agreed gateway contract. Display loading, not-found/pending and error states separately. Format INR values with `Intl.NumberFormat('en-IN', { style: 'currency', currency: 'INR' })`.

## 9. Health check

**GET** `http://localhost:8082/actuator/health`

Example response:

```json
{"groups":["liveness","readiness"],"status":"UP"}
```

Kafka health is currently disabled, so `UP` does not confirm Kafka connectivity.

## 10. Kafka integration (planned, not yet implemented)

| Direction | Topic | Participant |
|---|---|---|
| Consume | `application-submitted` | Member 2 → Member 3 |
| Publish | `credit-score-calculated` | Member 3 → Member 4 |

Proposed consumer group: `credit-rating-service`. Event payloads, correlation/application IDs, retry behavior and duplicate handling must be agreed before integration. The frontend does not connect directly to Kafka.

## 11. Test cases

Use distinct, unused customer IDs for calculation tests.

| Annual salary (INR) | Cards | Expected score |
|---:|---:|---:|
| 250000 | 1 | 500 |
| 300000 | 2 | 300 |
| 100000 | 0 | 150 |
| 40000 | 0 | 50 |
| 200000 | 0 | 150 |
| 50000 | 0 | 150 |
| 200000.01 | 0 | 500 |
| 49999.99 | 0 | 50 |

Also test repeat customer requests, invalid inputs and unknown customer IDs.

## 12. Integration status and security

- Local calculation and persistence verified for five sample records; remaining API and automated tests are not yet confirmed.
- Gateway routing, authentication, customer-level authorization, concurrent request handling and Kafka integration are pending.
- Do not expose the calculation endpoint publicly. The `/internal` path is not an authentication mechanism.
- Use synthetic customer data for development. Never log or commit credentials or sensitive customer information.
- This contract is based on the current Java implementation shared during development; reconcile changes with the common team API contract before deployment.
