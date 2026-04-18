# CLAUDE.md

This file provides guidance to Claude Code (claude.ai/code) when working with code in this repository.

## Quick Reference

- **Backend**: Spring Boot 3.5.5 + Java 17 on port 8081
- **Frontend**: Vue 3 + Vite on port 5173/5174
- **Database**: MySQL 8.0, database name `studyroom`
- **Build**: `mvn spring-boot:run` (backend), `cd StudyRoom-ui && npm run dev` (frontend)
- **Test Admin**: superadmin/123456
- **DB Init**: `mysql -u root -p < src/main/resources/sql/database_init.sql`
- **Migrations**: `src/main/resources/sql/add_refund_amount.sql` (run after init if needed)

## Development Commands

```bash
# Backend
mvn spring-boot:run                    # Start backend (port 8081)
mvn clean package                      # Build JAR → target/studyroom-0.0.1-SNAPSHOT.jar
mvn test                               # Run tests
mvn test -Dtest=OrderServiceTest       # Run single test class

# Frontend
cd StudyRoom-ui
npm install                            # Install deps
npm run dev                            # Dev server (port 5173)
npm run build                          # Production build → dist/
```

### Windows Process Management
```bash
netstat -ano | findstr :8081           # Find PID on port 8081
taskkill //F //PID <pid>               # Kill process by PID
```

## Architecture

**Stack**: Spring Boot 3.5.5 + MyBatis 3.0.3 + Vue 3.5.18 + Element Plus 2.11.2 + Pinia 3.0.3 + Tailwind CSS 4.2.1 + ECharts 6.0 (charts in admin reports/monitoring)

**Layered backend**: Controller → Service → Mapper (MyBatis interface) → XML mapper (`src/main/resources/mapper/*.xml`)

### Critical Architecture Rule: Order Writes
`OrderController` is **query-only**. ALL order write operations go through `SeatReservationService` / `SeatReservationController`:
- Reserve → start-using → end-using → cancel → process-expired
- This centralizes the two-phase reservation timing logic in one service.

### Backend Package Structure
```
com.example.studyroom/
├── config/          # SecurityConfig (JWT, CORS, auth rules), SchedulingConfig
├── controller/      # REST endpoints (see Key API Endpoints below)
│                     Includes: BatchOperationController, AdminWorkbenchController, ReportController, OperationLogController
├── service/         # Business logic + @Transactional
├── mapper/          # MyBatis interfaces
├── entity/          # Domain models (User, Admin, Seat, Order, PackageInfo, Notification, OperationLog)
└── security/        # JWT: JwtUtils, JwtAuthenticationFilter, UserPrincipal
```

### Frontend Structure
```
StudyRoom-ui/src/
├── views/user/      # User pages (Home, Seats, MySeat, Profile, Notifications, Payment, etc.)
├── views/admin/     # Admin pages (Dashboard, Seats, Users, Orders, Monitoring, Reports, etc.)
│                     Layout.vue wraps all admin pages; NotFound.vue for 404
├── components/      # UserNavbar.vue (shared navigation with theme + notifications)
├── composables/     # useTheme.js (dark/light), useNotifications.js (auto-refresh 30s)
├── store/           # Pinia: user.js, admin.js, seat.js (persisted to localStorage via pinia-plugin-persistedstate)
├── api/             # request.js (axios + JWT interceptor), config.js (endpoints, constants), domain modules
└── router/          # index.js (route meta: requiresAuth, requiresAdmin, hideForAuth)
```
Frontend uses `@` path alias (configured in vite.config.js → `src/`), e.g. `import Foo from '@/components/Foo.vue'`.

## Status Codes

| Type | 0 | 1 | 2 | 3 | 4 |
|------|---|---|---|---|---|
| Seat | Available | Reserved | In Use | — | — |
| Order | — | Paid/Reserved | In Use | Completed | Cancelled |
| Admin Role | — | Regular | Super | — | — |
| Admin Status | Disabled | Active | — | — | — |

Notification types: 1=ExpiringSoon, 2=Expired, 3=ReservationSuccess, 4=UsageStart, 5=UsageEnd, 6=LowBalance

## Authentication & Authorization

- **JWT**: Stateless, 24h expiration (`jwt.expiration=86400000`), auto-attached via axios interceptor
- **Dual-token system**: Separate tokens for user (`user-token`) and admin (`admin-token`) stored in localStorage. Axios interceptor auto-selects based on URL path (`/admin` prefix → admin-token, otherwise → user-token)
- **Admin identity**: Use `@AuthenticationPrincipal UserPrincipal currentUser` — never trust client-sent headers
- **Super Admin (role=2)**: Can register/delete/reset other admins, batch operations
- **Regular Admin (role=1)**: Can manage seats/packages/orders/users, cannot manage other admins
- **SecurityConfig.java**: Defines all endpoint access rules. CORS is configured centrally there (no `@CrossOrigin` on controllers)

### Auth Guard Summary
- **Public**: `/api/users/register`, `/api/users/login`, `/api/admin/login`, `GET /api/seats/**`, `GET /api/packages/**`, `/api/monitoring/system/health`
- **User auth**: `/api/orders/**`, `/api/seat-reservation/**`, `/api/notifications/user/**`
- **Admin only**: `/api/admin/**`, `/api/operation-logs/**`, `/api/auto-release/**`, `/api/reports/**`, `/api/users/*/recharge`, `/api/users/*/deduct`, `/api/users/*/reset-password`, write ops on seats/packages/monitoring

## Reservation Timing (Two-Phase)

**Phase 1 — Reservation Period (status=1)**:
- `startTime` = null, `endTime` = null
- `reservationExpireTime` = reservationTime + 15 minutes (only deadline field set)
- Auto-release: full refund if user doesn't start within 15 min

**Phase 2 — Usage Period (status=2)**:
- User clicks "开始使用" → `startTime`/`endTime` reset to actual start + package duration
- `actualEndTime` repurposed to store actual start time
- Auto-release: tiered refund per `calculateRefundAmount()` rules

**Always check `status` before interpreting time fields.** Backend logic in `SeatReservationService.java`, frontend display in `MySeat.vue`.

## Scheduled Tasks

All scheduled tasks require `SchedulingConfig.java` (`@EnableScheduling`) to be enabled.

| Service | Method | Schedule | Purpose |
|---------|--------|----------|---------|
| `AutoReleaseService` | `processExpiredOrders()` | Every 60s (`fixedRate = 60000`) | Process expired orders, release seats, calculate refunds |
| `NotificationService` | `checkExpiringOrdersAndNotify()` | Every 5 minutes (`fixedRate = 300000`) | Send "expiring soon" notifications (5 minutes before order ends) |
| `NotificationService` | `deleteExpiredNotifications()` | Daily at 2 AM (`cron = "0 0 2 * * ?"`) | Delete notifications older than 30 days |

## Auto-Release & Stale Data Recovery

`AutoReleaseService` runs every 60s via `@Scheduled(fixedRate = 60000)`, calls `selectExpiredOrders`.

**Transaction fix (2026-04-07)**: Uses `TransactionTemplate` (programmatic transaction) instead of `@Transactional` self-invocation. The scheduled method calls `doProcessExpiredOrder()` internally, wrapped in `TransactionTemplate` per order. This ensures each order gets its own transaction — Spring AOP proxy self-invocation was bypassing `@Transactional`.

**Fallback conditions** added to `OrderMapper.xml` `selectExpiredOrders` (2026-04-05):
- status=1 with both `reservation_expire_time` AND `end_time` NULL → treat as expired if `create_time` > 30 minutes ago
- status=2 with `end_time` NULL → treat as expired if `create_time` > 24 hours ago

These catch legacy orders created before the two-phase reservation fix (2026-03-17).

**Manual seat reset** when seat is stuck but no active order exists:
```sql
UPDATE seat SET status = 0, update_time = NOW() WHERE id = <seat_id>;
```

## Concurrency

Critical methods available but must be used correctly:
- `SeatMapper.selectByIdForUpdate(id)` — pessimistic lock (`SELECT ... FOR UPDATE`) for seat reservation
- `UserMapper.deductBalanceAtomic(id, amount)` — atomic balance deduction with balance check; use instead of check-then-deduct
- `Order` entity has `version` field for optimistic locking

`AutoReleaseService` runs every 60s and may conflict with concurrent user operations.

## Operation Logging

All admin write operations are logged via `OperationLogService`. Two method signatures:
- `log(adminId, operation, description)` — simplified, IP will be "未知"
- `log(adminId, operation, description, HttpServletRequest)` — extracts real IP from X-Forwarded-For / X-Real-IP headers

Logged operations: admin login/register/update/delete/status-reset, seat CRUD, package CRUD, user recharge/deduct, notification broadcast, expired order processing.

## Environment Configuration

Currently points to production DB (`47.100.77.26`). For local dev, change:

1. **Backend** `src/main/resources/application.properties`: `spring.datasource.url` → `jdbc:mysql://localhost:3306/studyroom?useUnicode=true&characterEncoding=utf8&useSSL=false&serverTimezone=Asia/Shanghai&allowPublicKeyRetrieval=true`
2. **Frontend** `StudyRoom-ui/src/api/config.js`: `API_BASE_URL` → `http://localhost:8081/api`
3. Restart both services

### Key `application.properties` settings
- `server.port=8081`
- `mybatis.mapper-locations=classpath:mapper/*.xml` — all XML mappers must be in this directory
- `mybatis.configuration.map-underscore-to-camel-case=true` — DB columns auto-map to camelCase Java fields
- `mybatis.configuration.log-impl=org.apache.ibatis.logging.stdout.StdOutImpl` — SQL logging to stdout (remove for production)
- CORS origins configured via `cors.allowed-origins` property

### Production Deployment
- `nginx-config/` directory contains nginx configuration for production reverse proxy
- Frontend built with `npm run build` → served as static files via nginx
- Backend runs as JAR (`target/studyroom-0.0.1-SNAPSHOT.jar`)

## Diagnostic Tools

- `diagnose.sh` — Linux server diagnostic script (checks port 8081, Java process, health endpoint, firewall, logs)
- Health check: `GET /api/monitoring/system/health` (public, no auth needed)

## Key Pitfalls

- **MyBatis caches table structure at startup** — always restart backend after `ALTER TABLE` or schema changes
- **Two separate auth systems** — user (`useUserStore`) vs admin (`useAdminStore`); don't mix them
- **`endTime` has dual meaning** — depends on order status (null during reservation, set during usage)
- **Frontend API constants** — use exports from `api/config.js` (`SEAT_STATUS`, `ORDER_STATUS`, etc.) instead of magic numbers
- **User pages** must include `<UserNavbar />` and apply `:class="{ 'dark-mode': isDark }"` with `useTheme()` composable
- **Axios interceptor unwraps `response.data`** — API calls receive the response body directly, so use `response.success` not `response.data.success`. Interceptor also auto-saves JWT tokens from login responses and handles 401 cleanup per route context
- **All controllers must return `{success, message, data}`** — frontend expects this wrapper pattern; do not return raw data
- **Use dedicated API modules** — import from `api/order.js`, `api/notification.js`, etc. instead of raw `request.post()` calls to avoid duplicate code
- **Admin operations need both `@AuthenticationPrincipal` and `HttpServletRequest`** — for audit logging (OperationLogService)
- **MyBatis `Map<String, Object>` returns `java.sql.Timestamp`** — not `LocalDateTime`; use a conversion helper when querying `findCompletedOrdersBetween` or similar map-returning queries
- **Seat can be stuck without active order** — if order was processed but seat status not reset, seat stays in reserved/occupied state. Fix with direct SQL `UPDATE seat SET status = 0`
- **`actualEndTime` field stores actual START time** — confusing but deliberate (line 381 of SeatReservationService). No `actualStartTime` column exists
- **Admin scoped CSS + `@import` breaks `<el-icon>` sizing** — `frontend-design-system.css` loaded via `<style scoped>` `@import` adds `data-v-*` to SVG elements, preventing Element Plus global `.el-icon svg` from matching. Fix: add `:deep(.el-icon svg) { width: 1em !important; height: 1em !important; }` in each admin page's scoped style

## Refund Logic (2026-04-07 Overhaul)

**Mode**: Instant auto-refund — no admin approval needed. Refund calculated and applied immediately on cancel/end/auto-expire.

**Unified refund calculation** in `SeatReservationService.calculateRefundAmount()` (public method):
- **Status 1 (paid, not started)**: Full refund
- **Status 2, used < 30min**: Charge `min(¥10, packagePrice × 50%)`, refund the rest. The cap protects low-price packages (e.g. ¥6 experience package → charge ¥3, refund ¥3)
- **Status 2, 30min ~ package 50%**: Refund 50%
- **Status 2, package 50% ~ 100%**: Refund proportional to remaining time
- **Status 2, used ≥ 100%**: No refund
- **`actualDurationMinutes`** pre-computed in `endUsingSeat` is reused (avoids `LocalDateTime.now()` timing drift)

**All three refund triggers use the same method**:
1. `cancelReservation()` — user cancels → refund → status=4
2. `endUsingSeat()` — user ends → refund → status=3
3. `AutoReleaseService.doProcessExpiredOrder()` — auto-expire → calls `seatReservationService.calculateRefundAmount()` → status=3

**Auto-expire refund failure handling**: If `addBalanceAtomic` returns 0, the order is NOT marked completed — `return false` keeps it for next scheduler cycle retry. Each order processed in its own `TransactionTemplate` transaction.

**Revenue reporting**: `sumRevenueBetween` SQL counts `total_amount - refund_amount` for status=3 only. Cancelled orders (status=4) excluded from revenue entirely.

## ReportService Notes

`ReportService.java` uses `toDateTime()` helper for Timestamp→LocalDateTime conversion. All four report types (revenue, customer-flow, seat-utilization, user-activity) return `daysInRange`, `startDate`, `endDate` fields. Seat utilization uses dynamic `daysInRange` (not hardcoded 30). Reports endpoint (`/api/reports/**`) requires ADMIN role in SecurityConfig.

## Seats Page UX (2026-04-05 Optimizations)

- **Bottom floating confirm bar** — fixed at viewport bottom when seat selected, no scrolling needed
- **Balance display** — shows user balance in confirm bar; disables button when insufficient
- **Disabled seats filtered** — `is_enabled=0` seats excluded from grid
- **Package recommendation** — "推荐" badge on best value package (lowest price per hour); per-hour unit price shown on all packages

## Frontend Dark Mode Design Tokens

- Background: `linear-gradient(135deg, #0f172a 0%, #1e1b4b 100%)`
- Cards: `rgba(30, 41, 59, 0.7)` + `backdrop-filter: blur(20px)`
- Borders: `rgba(255, 255, 255, 0.08)`, Text: `#f1f5f9` / `rgba(255, 255, 255, 0.7)`
- Accent: `#667eea` → `#764ba2` gradient

## Key API Endpoints

| Endpoint | Method | Auth | Description |
|----------|--------|------|-------------|
| `/api/seat-reservation/reserve` | POST | User | Reserve a seat |
| `/api/seat-reservation/start-using` | POST | User | Start using seat |
| `/api/seat-reservation/end-using` | POST | User | End seat usage |
| `/api/seat-reservation/cancel` | POST | User | Cancel reservation |
| `/api/seat-reservation/user` | GET | User | Current reservation |
| `/api/orders/**` | GET | User/Admin | Query-only order endpoints |
| `/api/admin/register` | POST | SuperAdmin | Register admin |
| `/api/users/{id}/reset-password` | POST | Admin | Reset user password (no old password needed) |
| `/api/users/{id}/recharge` | POST | Admin | Recharge user balance |
| `/api/users/{id}/deduct` | POST | Admin | Deduct user balance |
| `/api/notifications/admin/broadcast-all` | POST | Admin | Broadcast notification to all users |
| `/api/auto-release/process-expired` | POST | Admin | Trigger expired order processing |
| `/api/monitoring/system/health` | GET | Public | Health check |
