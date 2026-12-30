# stockTrack

Inventory and warehouse management system built with Spring Boot, MySQL, and Vue 3.

## Stack

- Backend: Java 25, Spring Boot, Spring Data JPA, Hibernate, Spring Security, MySQL
- Frontend: Vue 3, TypeScript, Pinia, Vue Router, Tailwind CSS, Axios

## Features

- Manage categories, products, suppliers, warehouses, batches, and users (Admin/Staff roles)
- Receive purchase orders to create batches, increase warehouse stock, and log ledger entries
- Complete sales orders using earliest-expiring batches first (FEFO); rejects orders when stock is insufficient
- Transfer stock between warehouses in one database transaction
- Perform manual stock adjustments with a required reason
- Insert-only stock movement ledger recording every stock change and user
- Live low-stock, near-expiry, and expired alerts
- Dashboard backed by aggregate queries with 30-second auto-refresh and CSS/SVG charts
- Search, filtering, sorting, and pagination using Spring Pageable on all lists

## Database Setup

1. Create a MySQL database named `stockTrack`.
2. Copy `backend/src/main/resources/application-local.properties` to `backend/src/main/resources/application-local.properties` and set your MySQL username and password. (Or set the environment variables `DB_URL`, `DB_USERNAME`, and `DB_PASSWORD`.)

Tables are created/updated automatically by Hibernate on startup.

## Default Admin Account

If the `users` table is empty at startup, a default Admin account is created:

- Email: `admin@stocktrack.local` (override with `ADMIN_EMAIL`)
- Password: `Admin@123` (override with `ADMIN_PASSWORD`)

Change this password after first login.

## Running Locally

Backend (runs on port 8080):

```bash
cd backend
./mvnw spring-boot:run
```

Frontend (runs on port 5173):

```bash
cd frontend
npm install
npm run dev
```

## Role Permissions

- ADMIN: full access, including user management (`/users`) and deleting master records (categories, products, suppliers, warehouses, batches)
- STAFF: manage day-to-day catalog updates, purchase orders, sales orders, transfers, adjustments, and view dashboard, alerts, stock, and movement ledger
