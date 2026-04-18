# CLAUDE 中文指南

本文件为 Claude Code (claude.ai/code) 提供项目上下文，中文版。英文原版见 `CLAUDE.md`。

## 快速参考

- **后端**: Spring Boot 3.5.5 + Java 17，端口 8081
- **前端**: Vue 3 + Vite，端口 5173/5174
- **数据库**: MySQL 8.0，库名 `studyroom`
- **构建**: `mvn spring-boot:run`（后端），`cd StudyRoom-ui && npm run dev`（前端）
- **测试管理员**: superadmin/123456
- **数据库初始化**: `mysql -u root -p < src/main/resources/sql/database_init.sql`
- **迁移脚本**: `src/main/resources/sql/add_refund_amount.sql`（初始化后按需执行）

## 开发命令

```bash
# 后端
mvn spring-boot:run                    # 启动后端（端口 8081）
mvn clean package                      # 打包 JAR → target/studyroom-0.0.1-SNAPSHOT.jar
mvn test                               # 运行全部测试
mvn test -Dtest=OrderServiceTest       # 运行单个测试类

# 前端
cd StudyRoom-ui
npm install                            # 安装依赖
npm run dev                            # 开发服务器（端口 5173）
npm run build                          # 生产构建 → dist/
```

### Windows 进程管理
```bash
netstat -ano | findstr :8081           # 查找占用 8081 端口的 PID
taskkill //F //PID <pid>               # 按 PID 结束进程
```

## 系统架构

**技术栈**: Spring Boot 3.5.5 + MyBatis 3.0.3 + Vue 3.5.18 + Element Plus 2.11.2 + Pinia 3.0.3 + Tailwind CSS 4.2.1 + ECharts 6.0（管理端报表/监控图表）

**后端分层**: Controller → Service → Mapper（MyBatis 接口）→ XML mapper（`src/main/resources/mapper/*.xml`）

### 关键架构规则：订单写入
`OrderController` 是**只读查询**的。所有订单写操作必须通过 `SeatReservationService` / `SeatReservationController`：
- 预约 → 开始使用 → 结束使用 → 取消 → 处理过期
- 这样做的目的是将两阶段预约计时逻辑集中在一个 Service 中。

### 后端包结构
```
com.example.studyroom/
├── config/          # SecurityConfig（JWT、CORS、鉴权规则）、SchedulingConfig
├── controller/      # REST 端点（见下方 API 端点表）
│                     包含：BatchOperationController、AdminWorkbenchController、ReportController、OperationLogController
├── service/         # 业务逻辑 + @Transactional
├── mapper/          # MyBatis 接口
├── entity/          # 领域模型（User、Admin、Seat、Order、PackageInfo、Notification、OperationLog）
└── security/        # JWT：JwtUtils、JwtAuthenticationFilter、UserPrincipal
```

### 前端结构
```
StudyRoom-ui/src/
├── views/user/      # 用户页面（首页、座位、我的座位、个人资料、通知、支付等）
├── views/admin/     # 管理页面（仪表板、座位、用户、订单、监控、报表等）
│                     Layout.vue 包裹所有管理页面；NotFound.vue 处理 404
├── components/      # UserNavbar.vue（共享导航栏，含主题切换+通知）
├── composables/     # useTheme.js（深色/浅色）、useNotifications.js（30秒自动刷新）
├── store/           # Pinia：user.js、admin.js、seat.js（通过 pinia-plugin-persistedstate 持久化到 localStorage）
├── api/             # request.js（axios + JWT 拦截器）、config.js（端点、常量）、领域模块
└── router/          # index.js（路由 meta：requiresAuth、requiresAdmin、hideForAuth）
```
前端使用 `@` 路径别名（在 vite.config.js 中配置为 `src/`），例如 `import Foo from '@/components/Foo.vue'`。

## 状态码

| 类型 | 0 | 1 | 2 | 3 | 4 |
|------|---|---|---|---|---|
| 座位 | 空闲 | 已预约 | 使用中 | — | — |
| 订单 | — | 已支付/预约中 | 使用中 | 已完成 | 已取消 |
| 管理员角色 | — | 普通管理员 | 超级管理员 | — | — |
| 管理员状态 | 禁用 | 正常 | — | — | — |

通知类型：1=即将过期、2=已过期、3=预约成功、4=开始使用、5=结束使用、6=余额不足

## 认证与授权

- **JWT**: 无状态，24小时过期（`jwt.expiration=86400000`），axios 拦截器自动附加
- **双 Token 体系**: 用户（`user-token`）和管理员（`admin-token`）分别存储在 localStorage。Axios 拦截器根据 URL 路径自动选择（`/admin` 前缀 → admin-token，否则 → user-token）
- **管理员身份**: 使用 `@AuthenticationPrincipal UserPrincipal currentUser` 获取，永远不要信任客户端发送的请求头
- **超级管理员 (role=2)**: 可注册/删除/重置其他管理员，执行批量操作
- **普通管理员 (role=1)**: 可管理座位/套餐/订单/用户，不能管理其他管理员
- **SecurityConfig.java**: 定义所有端点访问规则。CORS 在此集中配置（控制器上不加 `@CrossOrigin`）

### 鉴权规则
- **公开接口**: `/api/users/register`、`/api/users/login`、`/api/admin/login`、`GET /api/seats/**`、`GET /api/packages/**`、`/api/monitoring/system/health`
- **用户登录**: `/api/orders/**`、`/api/seat-reservation/**`、`/api/notifications/user/**`
- **仅管理员**: `/api/admin/**`、`/api/operation-logs/**`、`/api/auto-release/**`、`/api/reports/**`、`/api/users/*/recharge`、`/api/users/*/deduct`、`/api/users/*/reset-password`、座位/套餐/监控的写操作

## 预约计时（两阶段）

**第一阶段 — 预约保留期 (status=1)**:
- `startTime` = null，`endTime` = null
- `reservationExpireTime` = 预约时间 + 15 分钟（仅设置截止时间字段）
- 自动释放：用户未在 15 分钟内开始使用，全额退款

**第二阶段 — 使用期 (status=2)**:
- 用户点击"开始使用" → `startTime`/`endTime` 重置为实际开始时间 + 套餐时长
- `actualEndTime` 被复用为存储实际开始时间
- 自动释放：按 `calculateRefundAmount()` 阶梯规则退款

**解读时间字段前务必先检查 `status`。** 后端逻辑在 `SeatReservationService.java`，前端显示在 `MySeat.vue`。

## 自动释放与脏数据恢复

`AutoReleaseService` 每 60 秒通过 `@Scheduled(fixedRate = 60000)` 运行，调用 `selectExpiredOrders`。

**事务修复 (2026-04-07)**: 使用 `TransactionTemplate`（编程式事务）替代 `@Transactional` 自调用。定时任务方法内部调用 `doProcessExpiredOrder()`，每个订单用 `TransactionTemplate` 包裹。确保每个订单有独立事务——Spring AOP 代理的自调用会绕过 `@Transactional`。

**兜底条件**（添加于 `OrderMapper.xml` `selectExpiredOrders`，2026-04-05）:
- status=1 且 `reservation_expire_time` 和 `end_time` 均为 NULL → 如果 `create_time` 超过 30 分钟则视为过期
- status=2 且 `end_time` 为 NULL → 如果 `create_time` 超过 24 小时则视为过期

这些条件用于捕获两阶段预约修复前（2026-03-17）创建的旧订单。

**座位卡住时的手动重置**（座位被占用但没有活跃订单）:
```sql
UPDATE seat SET status = 0, update_time = NOW() WHERE id = <seat_id>;
```

## 并发控制

关键方法已提供，但必须正确使用：
- `SeatMapper.selectByIdForUpdate(id)` — 悲观锁（`SELECT ... FOR UPDATE`），用于座位预约
- `UserMapper.deductBalanceAtomic(id, amount)` — 原子扣款，内置余额检查；优先使用此方法而非先查后扣
- `Order` 实体有 `version` 字段用于乐观锁

`AutoReleaseService` 每 60 秒运行，可能与并发用户操作冲突。

## 操作日志

所有管理员写操作通过 `OperationLogService` 记录。两个方法签名：
- `log(adminId, operation, description)` — 简化版，IP 记录为"未知"
- `log(adminId, operation, description, HttpServletRequest)` — 从 X-Forwarded-For / X-Real-IP 头提取真实 IP

记录的操作：管理员登录/注册/更新/删除/状态重置、座位增删改查、套餐增删改查、用户充值/扣款、通知广播、过期订单处理。

## 环境配置

当前连接生产数据库（`47.100.77.26`）。本地开发需修改：

1. **后端** `src/main/resources/application.properties`: `spring.datasource.url` → `jdbc:mysql://localhost:3306/studyroom?useUnicode=true&characterEncoding=utf8&useSSL=false&serverTimezone=Asia/Shanghai&allowPublicKeyRetrieval=true`
2. **前端** `StudyRoom-ui/src/api/config.js`: `API_BASE_URL` → `http://localhost:8081/api`
3. 重启两个服务

### `application.properties` 关键配置
- `server.port=8081`
- `mybatis.mapper-locations=classpath:mapper/*.xml` — 所有 XML mapper 必须在此目录
- `mybatis.configuration.map-underscore-to-camel-case=true` — 数据库列自动映射为驼峰 Java 字段
- `mybatis.configuration.log-impl=org.apache.ibatis.logging.stdout.StdOutImpl` — SQL 日志输出到控制台（生产环境需移除）
- CORS 允许来源通过 `cors.allowed-origins` 属性配置

### 生产部署
- `nginx-config/` 目录包含生产环境 nginx 反向代理配置
- 前端用 `npm run build` 构建 → 通过 nginx 提供静态文件服务
- 后端以 JAR 运行（`target/studyroom-0.0.1-SNAPSHOT.jar`）

## 诊断工具

- `diagnose.sh` — Linux 服务器诊断脚本（检查端口 8081、Java 进程、健康检查端点、防火墙、日志）
- 健康检查: `GET /api/monitoring/system/health`（公开接口，无需认证）

## 常见陷阱

- **MyBatis 启动时缓存表结构** — 执行 `ALTER TABLE` 或修改数据库结构后必须重启后端
- **两套独立的认证系统** — 用户（`useUserStore`）和管理员（`useAdminStore`），不要混用
- **`endTime` 有双重含义** — 取决于订单状态（预约期间为 null，使用期间有值）
- **前端 API 常量** — 使用 `api/config.js` 的导出（`SEAT_STATUS`、`ORDER_STATUS` 等），不要用魔法数字
- **用户页面** 必须包含 `<UserNavbar />` 并应用 `:class="{ 'dark-mode': isDark }"` 配合 `useTheme()` 组合式函数
- **Axios 拦截器会解包 `response.data`** — API 调用直接收到响应体，所以用 `response.success` 而不是 `response.data.success`。拦截器还会自动保存登录响应中的 JWT Token，并按路由上下文处理 401 清理
- **所有控制器必须返回 `{success, message, data}`** — 前端期望这个包装格式，不要返回原始数据
- **使用专用 API 模块** — 从 `api/order.js`、`api/notification.js` 等导入，而非直接调用 `request.post()`，避免重复代码
- **管理员操作需要同时使用 `@AuthenticationPrincipal` 和 `HttpServletRequest`** — 用于审计日志（OperationLogService）
- **MyBatis `Map<String, Object>` 返回 `java.sql.Timestamp`** — 不是 `LocalDateTime`；查询 `findCompletedOrdersBetween` 等返回 Map 的方法时需要转换工具
- **座位可能在没有活跃订单时卡住** — 如果订单已处理但座位状态未重置，座位会停留在已预约/使用中状态。用 SQL `UPDATE seat SET status = 0` 修复
- **`actualEndTime` 字段存储的是实际开始时间** — 命名令人困惑但是有意为之（SeatReservationService 第 381 行）。数据库中没有 `actualStartTime` 列
- **管理端 scoped CSS + `@import` 会破坏 `<el-icon>` 尺寸** — `frontend-design-system.css` 通过 `<style scoped>` 内的 `@import` 加载时，会给 SVG 元素添加 `data-v-*` 属性，导致 Element Plus 全局 `.el-icon svg` 无法匹配。修复方法：在每个管理页面的 scoped style 中添加 `:deep(.el-icon svg) { width: 1em !important; height: 1em !important; }`

## 退款逻辑（2026-04-07 全面修复）

**模式**: 即时自动退款——无需管理员审批。取消/结束/过期时系统自动计算并退款。

**统一退款计算** 在 `SeatReservationService.calculateRefundAmount()`（public 方法）中：
- **状态 1（已支付，未开始）**: 全额退款
- **状态 2，使用 < 30分钟**: 扣除 `min(¥10, 套餐价格 × 50%)`，退还剩余。封顶保护低价套餐（如 ¥6 体验套餐 → 扣 ¥3，退 ¥3）
- **状态 2，30分钟 ~ 套餐50%**: 退还 50%
- **状态 2，套餐50% ~ 100%**: 按剩余时间比例退款
- **状态 2，使用 ≥ 套餐时长**: 不退款
- **`actualDurationMinutes`** 在 `endUsingSeat` 中预计算后会被复用（避免 `LocalDateTime.now()` 时间漂移）

**三个退款触发点都使用同一个方法**:
1. `cancelReservation()` — 用户取消 → 退款 → status=4
2. `endUsingSeat()` — 用户结束 → 退款 → status=3
3. `AutoReleaseService.doProcessExpiredOrder()` — 自动过期 → 调用 `seatReservationService.calculateRefundAmount()` → status=3

**自动过期退款失败处理**: 如果 `addBalanceAtomic` 返回 0，订单**不会**被标记为完成——`return false` 保持原状态，等待下一个调度周期重试。每个订单在自己的 `TransactionTemplate` 事务中处理。

**收入报表**: `sumRevenueBetween` SQL 只统计 status=3 的订单，计算 `total_amount - refund_amount`。已取消订单（status=4）完全不计入收入。

## ReportService 注意事项

`ReportService.java` 使用 `toDateTime()` 辅助方法进行 Timestamp→LocalDateTime 转换。四种报表类型（收入、客流、座位利用率、用户活跃度）都返回 `daysInRange`、`startDate`、`endDate` 字段。座位利用率使用动态 `daysInRange`（不是硬编码 30 天）。报表端点（`/api/reports/**`）在 SecurityConfig 中要求 ADMIN 角色。

## 座位页面用户体验（2026-04-05 优化）

- **底部浮动确认栏** — 选中座位后固定在视口底部，无需滚动
- **余额显示** — 确认栏中显示用户余额；余额不足时禁用按钮
- **已禁用座位过滤** — `is_enabled=0` 的座位从网格中排除
- **套餐推荐** — 性价比最高套餐显示"推荐"标签（每小时价格最低）；所有套餐显示每小时单价

## 前端深色模式设计参数

- 背景: `linear-gradient(135deg, #0f172a 0%, #1e1b4b 100%)`
- 卡片: `rgba(30, 41, 59, 0.7)` + `backdrop-filter: blur(20px)`
- 边框: `rgba(255, 255, 255, 0.08)`，文字: `#f1f5f9` / `rgba(255, 255, 255, 0.7)`
- 强调色: `#667eea` → `#764ba2` 渐变

## API 端点

| 端点 | 方法 | 权限 | 说明 |
|------|------|------|------|
| `/api/seat-reservation/reserve` | POST | 用户 | 预约座位 |
| `/api/seat-reservation/start-using` | POST | 用户 | 开始使用座位 |
| `/api/seat-reservation/end-using` | POST | 用户 | 结束使用座位 |
| `/api/seat-reservation/cancel` | POST | 用户 | 取消预约 |
| `/api/seat-reservation/user` | GET | 用户 | 当前预约信息 |
| `/api/orders/**` | GET | 用户/管理员 | 只读订单查询 |
| `/api/admin/register` | POST | 超级管理员 | 注册管理员 |
| `/api/users/{id}/reset-password` | POST | 管理员 | 重置用户密码（无需旧密码） |
| `/api/users/{id}/recharge` | POST | 管理员 | 充值用户余额 |
| `/api/users/{id}/deduct` | POST | 管理员 | 扣除用户余额 |
| `/api/notifications/admin/broadcast-all` | POST | 管理员 | 广播通知给所有用户 |
| `/api/auto-release/process-expired` | POST | 管理员 | 手动触发过期订单处理 |
| `/api/monitoring/system/health` | GET | 公开 | 健康检查 |
