🚀 Payment Gateway Simulation Project

A full-stack payment gateway simulation system built using Spring Boot, PostgreSQL, Docker, Nginx, and HTML/JavaScript frontend.
This project demonstrates order creation, checkout flow, payment processing, dashboard analytics, and transaction tracking.

📌 Features
✅ Backend (Spring Boot API)

Create Orders

Public Order Fetch (Checkout page)

Create Payments (Authenticated + Public)

Payment Status Tracking

Dashboard Statistics API

PostgreSQL Database Integration

Dockerized Services

✅ Frontend (HTML + JS)

Login Page

Dashboard Page

Transactions Page

Checkout Page

Real-time API integration

✅ Infrastructure

Docker Compose

PostgreSQL database

Nginx frontend server

REST API

🗂️ Project Structure
payment-gateway/
├── docker-compose.yml
├── .env.example
├── README.md
├── backend/
│   ├── Dockerfile
│   ├── pom.xml
│   └── src/main/java/com/gateway/
│       ├── PaymentGatewayApplication.java
│       ├── controllers/
│       │   ├── HealthController.java
│       │   ├── OrderController.java
│       │   ├── PaymentController.java
│       │   └── DashboardController.java
│       ├── models/
│       │   ├── Merchant.java
│       │   ├── Order.java
│       │   └── Payment.java
│       ├── repositories/
│       ├── services/
│       └── resources/
│           └── application.properties
├── frontend/
│   ├── Dockerfile
│   ├── index.html        → Login + Dashboard
│   ├── transactions.html → Transactions table
│   ├── checkout.html     → Checkout & Payment page
│   └── index1.html       → Main navigation page

⚙️ Environment Configuration

Create a file named .env using this template:
DATABASE_URL=postgresql://gateway_user:gateway_pass@postgres:5432/payment_gateway
PORT=8000

# Test merchant credentials
TEST_MERCHANT_EMAIL=test@example.com
TEST_API_KEY=key_test_abc123
TEST_API_SECRET=secret_test_xyz789

# Payment simulation
UPI_SUCCESS_RATE=0.90
CARD_SUCCESS_RATE=0.95
PROCESSING_DELAY_MIN=5000
PROCESSING_DELAY_MAX=10000

TEST_MODE=false
TEST_PAYMENT_SUCCESS=true
TEST_PROCESSING_DELAY=1000
WEBHOOK_RETRY_INTERVALS_TEST=false

▶️ How to Run the Project
🔹 Step 1: Start Docker

From project root folder:

docker-compose up --build


Wait until all containers start successfully.

Check running containers:

docker ps

🔹 Step 2: Verify Backend API

Open browser or Postman:

http://localhost:8000/api/v1/dashboard/stats


Headers:

X-Api-Key: key_test_abc123
X-Api-Secret: secret_test_xyz789

🔹 Step 3: Open Frontend Pages
🏠 Dashboard
http://localhost:3000


(or open frontend/index.html)

📋 Transactions Page
frontend/transactions.html

💳 Checkout Page
frontend/checkout.html?order_id=YOUR_ORDER_ID

🧪 API Endpoints
🔹 Create Order
POST /api/v1/orders


Example Body:

{
  "amount": 50000,
  "currency": "INR"
}

🔹 Public Order Fetch
GET /api/v1/orders/{order_id}/public

🔹 Create Payment (Public)
POST /api/v1/payments/public


Example Body:

{
  "order_id": "order_xxxxx",
  "amount": 50000,
  "currency": "INR",
  "method": "card"
}

🔹 Dashboard Stats
GET /api/v1/dashboard/stats


Headers Required:

X-Api-Key
X-Api-Secret

🧭 Demo Flow (For Mentor)

Start Docker containers

Create Order using Postman

Copy order_id

Open Checkout Page using order_id

Complete payment

Open Transactions Page

Refresh Dashboard to see stats update

🛠️ Technologies Used

Java 17

Spring Boot 3.x

PostgreSQL

Docker & Docker Compose

Nginx

HTML, CSS, JavaScript

REST API

👨‍💻 Developer

Name: Akhila Paraselli
Project: Payment Gateway Simulation
Purpose: Learning Full Stack Development, API Integration, Dockerization