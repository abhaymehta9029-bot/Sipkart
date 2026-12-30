<<<<<<< HEAD
# SipKart — Smart Liquor Ordering & Delivery Management System

SipKart is a centralized, multi-vendor liquor ordering and single-partner multi-shop delivery management platform built with **React + Vite + Tailwind CSS**, **Java 21 + Spring Boot 3.5**, and **PostgreSQL 18 (Flyway)**.

> **Mandatory Legal Compliance Guard**
> Real-world alcohol sales, live payments, and live deliveries remain **strictly disabled** (`sipkart.platform.simulation-mode=true`, `sipkart.platform.real-commerce-enabled=false`, and `state_service_rules.real_commerce_permitted=FALSE`) until state, district, shop, product, permit, and delivery permissions have been legally verified.

---

## Project Structure

```text
sipkart/
├── backend/                     # Spring Boot 3.5 modular monolith (Java 21)
│   ├── pom.xml
│   └── src/
│       ├── main/java/com/sipkart/
│       │   ├── config/          # Security, CORS, properties, simulation seeder
│       │   ├── security/        # JWT service, filter, UserPrincipal, handlers
│       │   ├── common/          # Enums, ApiResponse envelope, GlobalExceptionHandler
│       │   ├── compliance/      # ComplianceGuard & /api/system/status
│       │   ├── auth/            # Register, Login, Mobile OTP, AuditLog
│       │   ├── customer/        # CustomerProfile & age eligibility APIs
│       │   ├── shop/            # Shop Owner portal bootstrap
│       │   ├── delivery/        # DeliveryPartner profile & overview
│       │   └── admin/           # Admin user directory, status & audit view
│       ├── main/resources/
│       │   ├── application.yml
│       │   └── db/migration/    # Flyway V1–V5 (37 PostgreSQL tables + reference seed)
│       └── test/java/com/sipkart/
├── frontend/                    # React + Vite + Tailwind CSS v4 (4 role portals)
│   ├── package.json
│   ├── vite.config.js
│   └── src/
│       ├── api/client.js
│       ├── context/AuthContext.jsx
│       ├── components/
│       └── pages/               # /, /customer, /shop, /partner, /admin
├── database/
│   └── init-db.sql              # Creates the local 'sipkart' database
└── .env.example
```

---

## Implemented Scope (Phase 1 & Phase 2)

### Phase 1 — Project Setup
- Monorepo structure (`backend/`, `frontend/`, `database/`).
- Spring Boot 3.5.7 + Java 21 configuration targeting local PostgreSQL 18.
- React 18 + Vite 6 + Tailwind CSS v4 unified 4-portal frontend (`/customer`, `/shop`, `/partner`, `/admin`).
- `.env.example`, `.gitignore`, and Git initialization.

### Phase 2 — Complete PostgreSQL Schema (37 Tables) & Authentication
- **Flyway Migrations (`V1`–`V5`)**:
  - **Authentication & Audit**: `roles`, `users`, `user_roles`, `otp_verifications`, `audit_logs`
  - **Location & Compliance**: `states`, `districts`, `service_areas`, `legal_rules`, `state_service_rules`, `dry_days`
  - **Customer**: `customer_profiles`, `addresses`, `age_verifications`, `permits`
  - **Shop & Catalog**: `shops`, `shop_licenses`, `categories`, `products`, `shop_inventory`
  - **Cart, Orders & Reservations**: `carts`, `cart_items`, `orders`, `order_items`, `shop_orders`, `shop_order_items` (with `order_item_id` FK), `inventory_reservations`
  - **Payments & Refunds**: `payments`, `refunds`
  - **Delivery**: `delivery_partners`, `deliveries`, `delivery_stops` (with `shop_order_id` FK and `stop_type`), `delivery_tracking`
  - **Settlements & Support**: `settlements`, `reviews`, `complaints`, `notifications`
- **JWT & Role-Based Access Control**:
  - `POST /api/auth/register` (supports `CUSTOMER`, `SHOP_OWNER`, `DELIVERY_PARTNER`; blocks `ADMIN` self-registration)
  - `POST /api/auth/login` (mobile or email + password)
  - `POST /api/auth/otp/request` & `POST /api/auth/otp/verify` (simulated OTP mode in dev)
  - `GET /api/auth/me`
  - Role-guarded endpoints: `/api/customer/**`, `/api/shop/**`, `/api/partner/**`, `/api/admin/**`
  - Public system & compliance telemetry: `GET /api/system/status`

---

## Running Locally (PostgreSQL 18 + Spring Boot + React)

### 1. Create the PostgreSQL 18 Database
Ensure PostgreSQL 18 is running on `localhost:5432`, then create the `sipkart` database:
```powershell
& "C:\Program Files\PostgreSQL\18\bin\psql.exe" -U postgres -h localhost -f database/init-db.sql
```

### 2. Configure Database Credentials
Set environment variables (or copy `.env.example` values into your shell):
```powershell
$env:JAVA_HOME = "C:\Program Files\Java\jdk-21.0.12.1"
$env:SIPKART_DB_URL = "jdbc:postgresql://localhost:5432/sipkart"
$env:SIPKART_DB_USER = "postgres"
$env:SIPKART_DB_PASSWORD = "<your-postgres-password>"
```

### 3. Run the Spring Boot Backend
From `backend/`:
```powershell
.\mvnw.cmd spring-boot:run
```
Flyway automatically applies `V1` through `V5` on startup, validates all JPA mappings against PostgreSQL 18, and seeds simulation demo accounts (password `SipKart@2026`):
- **Admin**: `9000000001` (`admin@sipkart.local`)
- **Customer**: `9000000002` (`customer@sipkart.local`)
- **Shop Owner**: `9000000003` (`shop@sipkart.local`)
- **Delivery Partner**: `9000000004` (`partner@sipkart.local`)

### 4. Run the React Frontend
From `frontend/`:
```powershell
npm install
npm run dev
```
Open `http://localhost:5173`.
=======
# Sipkart
Sipkart is a demo web application created solely for educational and portfolio purposes. All products, prices, brands, and images displayed on this site are for demonstration only. No real transactions, payments, or deliveries take place. Do not enter real credit/debit card details or sensitive personal information.
>>>>>>> 6e191a367dfa325c761e41d915080a7ca10d0434
