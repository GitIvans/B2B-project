# B2B Order Automation System

Simplified CPQ-style workflow for small B2B companies. The project covers the main business path without extra enterprise complexity:

Product catalog -> Quote draft -> Submit for approval -> Approve/reject -> Create order.

## Modules

- `api-gateway` - browser UI, role-based access, pages for quotes, products, users, notifications, audit, and orders.
- `auth-service` - users and roles.
- `catalog-service` - products and categories.
- `quote-service` - quote creation, editing, discounts, status workflow.
- `order-service` - orders created from approved quotes.
- `notification-service` - notifications and audit events.

## Required Infrastructure

Start PostgreSQL and MongoDB:

```powershell
docker compose up -d
```

## Service Ports

- UI / API Gateway: `http://localhost:8080`
- Auth: `8081`
- Catalog: `8082`
- Quote: `8083`
- Order: `8084`
- Notification: `8085`

## Demo Users

- `admin / admin123` - full access.
- `sales / sales123` - creates and edits draft quotes, adds products, submits quotes.
- `director / director123` - sales permissions plus quote approval/rejection.

## Suggested Demo Flow

1. Log in as `admin`.
2. Create a category and product.
3. Log out and log in as `sales`.
4. Create a quote, add products, adjust discounts, and submit it.
5. Confirm that `sales` cannot approve or reject the quote.
6. Log in as `director`.
7. Open the submitted quote and approve or reject it.
8. Log in as `admin`.
9. Create an order from the approved quote.

## Reset Demo Data

The project includes optional scripts for preparing a clean demo dataset. They preserve users and roles, but reset catalog, quote, order, notification, and audit data.

Run PostgreSQL demo reset from PowerShell:

```powershell
Get-Content .\scripts\reset-demo-postgres-data.sql | docker exec -i b2b-postgres psql -U postgres -d postgres
```

Run MongoDB notification/audit reset from PowerShell:

```powershell
Get-Content .\scripts\reset-demo-mongo-data.js | docker exec -i b2b-mongo mongosh -u mongo -p mongo --authenticationDatabase admin
```

The MongoDB script assumes the default demo users are `sales` with id `2` and `director` with id `3`, which is true for a fresh local database initialized by the application demo users.

## Role Matrix

| Action | Admin | Sales manager | Director / Approver |
| --- | --- | --- | --- |
| View products | Yes | Yes | Yes |
| Create products/categories | Yes | No | No |
| Create and edit draft quotes | Yes | Yes | Yes |
| Submit quotes | Yes | Yes | Yes |
| Approve/reject quotes | Yes | No | Yes |
| Create orders | Yes | No | No |
| View users | Yes | No | No |

## Notes

The UI shows a friendly error page if a backend service is unavailable. For the complete end-to-end demo, run all services. For quote-only testing, `auth-service`, `catalog-service`, `quote-service`, `notification-service`, and `api-gateway` are enough.
