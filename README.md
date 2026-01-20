💳 Payment Gateway System (End-to-End)

This project is a mini payment gateway system built to demonstrate real-world backend architecture, including payments, refunds, webhooks, background workers, dashboard, and checkout UI, all running using Docker Compose.

Mentors can verify API flow, async workers, database state, and UI integration.
🏗️ Architecture Overview
payment-gateway/
│
├── backend/              # Spring Boot API + Worker
│   ├── controllers/
│   ├── services/
│   ├── jobs/             # Background jobs (payment, refund, webhook)
│   ├── repositories/
│   └── models/
│
├── checkout-page/        # Checkout UI (Port 3001)
│
├── dashboard/            # Merchant Dashboard (Port 3005)
│
├── docker-compose.yml
└── README.md
⚙️ Tech Stack

Backend: Java, Spring Boot

Database: PostgreSQL

Cache / Queue: Redis

Worker: Spring Scheduled Jobs

Frontend: HTML + JS (Checkout & Dashboard)

Containerization: Docker & Docker Compose

🚀 How to Run the Project
1️⃣ Build & Start All Services
docker compose build --no-cache
docker compose up -d
2️⃣ Verify Containers
docker ps
You should see:

gateway_api → API (8000)

gateway_worker → Background jobs

pg_gateway → PostgreSQL

redis_gateway → Redis

gateway_checkout → Checkout UI (3001)

gateway_dashboard → Dashboard UI (3005)
🌐 Application URLs
| Service       | URL                                            |
| ------------- | ---------------------------------------------- |
| API           | [http://localhost:8000](http://localhost:8000) |
| Checkout Page | [http://localhost:3001](http://localhost:3001) |
| Dashboard     | [http://localhost:3005](http://localhost:3005) |
🔐 Test Merchant Credentials (Pre-Seeded)
API Key    : key_test_abc123
API Secret : secret_test_xyz789
Used in Postman / API calls / Dashboard.
🔁 Payment Flow (End-to-End)
Step 1: Create Payment
POST /api/v1/payments
Headers:
X-Api-Key
X-Api-Secret
body:{
  "order_id": "order_123",
  "amount": 500,
  "method": "upi"
}
Step 2: Worker Processes Payment

ProcessPaymentJob runs in background

Simulates delay

Marks payment as:

success or

failed

Triggers webhook event

Step 3: Verify Payment in DB
SELECT id, amount, status FROM payments ORDER BY created_at DESC;
pay_ead87cca54534d8b | 500 | success
💸 Refund Flow
Create Refund
POST /api/v1/refunds
Headers:
X-Api-Key
X-Api-Secret

{
  "payment_id": "pay_xxx",
  "amount": 500
}


➡️ Status: pending

Worker Handles Refund

ProcessRefundJob

Validates payment

Marks refund as processed

Sends webhook

🔔 Webhook System
1️⃣ List Webhooks
GET /api/v1/webhooks
Headers:
X-Api-Key
X-Api-Secret


Response:

{
  "data": [
    {
      "id": "test-webhook-1",
      "event": "payment.success",
      "status": "pending"
    }
  ],
  "total": 1
}

2️⃣ Retry Webhook
POST /api/v1/webhooks/{webhook_id}/retry
Headers:
X-Api-Key
X-Api-Secret


Response:

{
  "id": "test-webhook-1",
  "status": "pending",
  "message": "Webhook retry scheduled"
}

🧵 Background Worker Jobs
Job	Purpose
ProcessPaymentJob	Async payment processing
ProcessRefundJob	Refund processing
DeliverWebhookJob	Sends webhook
WebhookRetryJob	Retry failed webhooks
DashboardMetricsJob	Prints stats

Worker logs:

docker logs gateway_worker

📊 Merchant Dashboard (UI)

🔗 http://localhost:3005

Shows:

API Key & Secret

Total Transactions

Total Amount

Success Rate

Refresh button (real DB data)

No login required (test dashboard).

🧾 Checkout Page

🔗 http://localhost:3001

Features:

Pay ₹499

Calls backend APIs

Shows Payment Successful

Updates database

Triggers worker + webhook

🧪 Database Verification (For Mentor)
docker exec -it pg_gateway psql -U gateway_user -d payment_gateway


Check tables:

SELECT * FROM payments;
SELECT * FROM refunds;
SELECT * FROM webhook_logs;

✅ What This Project Demonstrates

✔ REST API design
✔ API authentication (API key & secret)
✔ Async background processing
✔ Webhook architecture with retry
✔ Dockerized microservices
✔ Database + worker consistency
✔ End-to-end payment simulation