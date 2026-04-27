# Multi-Tenant Admin Platform (Spring Boot)

Production-style starter backend for a tenant-aware admin platform with:
- Tenant isolation on every tenant-scoped API via `X-Tenant-Id`
- RBAC (users, roles, permissions)
- Persistent audit logs
- Integration framework with provider abstraction (`WEBHOOK` implemented)

## Package Namespace
- Base package: `com.bishwa.adminplatform`
- Maven groupId: `com.bishwa`

## Tech Stack
- Java 17
- Spring Boot 3.3.4
- Spring Security (HTTP Basic + method security)
- Spring Data JPA (Hibernate)
- Flyway migrations
- H2 in-memory database

## Architecture Overview
- `tenant/`:
  - `TenantContextFilter` resolves `X-Tenant-Id` to tenant row and sets request tenant context.
  - `TenantContext` stores tenant id in `ThreadLocal` for service/controller access.
- `security/`:
  - `DatabaseUserDetailsService` loads users/roles/permissions from DB.
  - `TenantAccessValidator` enforces tenant ownership unless actor has `PLATFORM_ADMIN`.
  - `SecurityConfig` wires security chain + tenant and audit filters.
- `role/`, `user/`, `permission/`: core RBAC entities and services.
- `audit/`:
  - `AuditLoggingFilter` persists request audit entries after each call.
  - `AuditController` exposes tenant-scoped audit listing.
- `integration/`:
  - `IntegrationProvider` SPI.
  - `WebhookIntegrationProvider` sample provider.
  - `IntegrationService` routes execution to provider by key.
- `platform/controller/`:
  - platform-only endpoints (`/api/platform/**`) for tenant lifecycle.

## Data Model
Tables (via Flyway `V1__init_schema.sql`):
- `tenants`
- `platform_users`
- `roles`
- `permissions`
- `user_roles`
- `role_permissions`
- `audit_logs`
- `integration_configs`

## Seed Data
Tenants:
- `acme`
- `globex`

Users:
- `platform_admin / admin123` (platform role)
- `acme_admin / admin123` (tenant admin)
- `globex_admin / admin123` (tenant admin)

Permissions seeded:
- `USER_READ`, `USER_WRITE`
- `ROLE_READ`, `ROLE_WRITE`
- `AUDIT_READ`
- `INTEGRATION_MANAGE`, `INTEGRATION_EXECUTE`

## Security Rules
- `/actuator/health` and `/h2-console/**` are public.
- `/api/platform/**` requires authority `PLATFORM_ADMIN`.
- All other APIs require authentication.
- Tenant-scoped APIs also require `X-Tenant-Id` and tenant match validation.

## Run Locally
```bash
mvn spring-boot:run
```

App:
- Base URL: `http://localhost:8080`
- H2 Console: `http://localhost:8080/h2-console`
  - JDBC URL: `jdbc:h2:mem:admin_platform`
  - User: `sa`
  - Password: (empty)

## API Endpoints
Platform:
- `GET /api/platform/tenants`
- `POST /api/platform/tenants`

Tenant RBAC:
- `GET /api/roles`
- `POST /api/roles`
- `GET /api/users`
- `POST /api/users`

Audit:
- `GET /api/audit`

Integrations:
- `GET /api/integrations`
- `POST /api/integrations`
- `POST /api/integrations/{id}/trigger`

## cURL Examples
Platform tenant list:
```bash
curl -u platform_admin:admin123 http://localhost:8080/api/platform/tenants
```

Tenant users list:
```bash
curl -u acme_admin:admin123 -H 'X-Tenant-Id: acme' http://localhost:8080/api/users
```

Create role:
```bash
curl -u acme_admin:admin123 -H 'X-Tenant-Id: acme' \
  -H 'Content-Type: application/json' \
  -d '{"name":"OPS","permissionCodes":["USER_READ","AUDIT_READ"]}' \
  http://localhost:8080/api/roles
```

Create user:
```bash
curl -u acme_admin:admin123 -H 'X-Tenant-Id: acme' \
  -H 'Content-Type: application/json' \
  -d '{"username":"ops_user","password":"admin123","roleNames":["OPS"]}' \
  http://localhost:8080/api/users
```

Create integration:
```bash
curl -u acme_admin:admin123 -H 'X-Tenant-Id: acme' \
  -H 'Content-Type: application/json' \
  -d '{"provider":"WEBHOOK","endpoint":"https://example.com/hook"}' \
  http://localhost:8080/api/integrations
```

Trigger integration:
```bash
curl -u acme_admin:admin123 -H 'X-Tenant-Id: acme' -X POST \
  http://localhost:8080/api/integrations/1/trigger
```

Audit logs:
```bash
curl -u acme_admin:admin123 -H 'X-Tenant-Id: acme' http://localhost:8080/api/audit
```

## Notes
- This starter uses HTTP Basic for simplicity. For production, replace with OAuth2/OIDC or JWT.
- Passwords are seeded with `{noop}` for quick start; use encoded passwords in production.
- Integration provider model is extensible. Add new provider beans implementing `IntegrationProvider`.
