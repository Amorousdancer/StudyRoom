# 数字化自习室管理系统

基于 Spring Boot 3.5.5 + Vue 3.5.18 + MyBatis + MySQL 的全栈数字化自习室管理系统，提供座位预约（两阶段计时）、自动退款、实时监控、ECharts 统计报表、操作审计日志等功能。

## 功能特性

### 用户端
- 座位预约系统（15 分钟保留期 → 开始使用 → 套餐计时）
- 实时倒计时与自动过期提醒
- 套餐购买（体验/基础/半天/标准/全天）
- 消息通知中心（过期提醒、预约成功等）
- 个人中心（余额管理、信息编辑）
- 暗色模式（全局切换，持久化到 localStorage）

### 管理后台
- 管理员管理（超级/普通两级角色）
- 座位/套餐/订单/用户 CRUD
- 实时监控仪表盘（座位使用率、今日收入、在线用户）
- 统计报表（收入、客流、座位利用率、用户活跃度 + ECharts 图表）
- 操作日志审计（记录管理员所有写操作）
- 批量操作（批量启用/禁用座位）
- 广播通知（向所有用户推送消息）

### 技术亮点
- 两阶段预约计时（保留期 + 使用期）
- 即时自动退款（按使用时长阶梯计算）
- JWT 双令牌认证（用户/管理员分离）
- 自动释放过期订单（每 60 秒扫描）
- 乐观锁 + 悲观锁并发控制
- 事务模板（TransactionTemplate）解决定时任务事务问题

## 技术栈

| 层级 | 技术 |
|------|------|
| 后端框架 | Spring Boot 3.5.5 + Java 17 |
| ORM | MyBatis 3.0.3（XML 映射） |
| 安全 | Spring Security + JWT（24h 过期） |
| 数据库 | MySQL 8.0 |
| 前端框架 | Vue 3.5.18（Composition API） |
| UI 组件 | Element Plus 2.11.2 |
| 状态管理 | Pinia 3.0.3（持久化到 localStorage） |
| 样式 | Tailwind CSS 4.2.1 |
| 图表 | ECharts 6.0 |
| 构建工具 | Maven（后端）+ Vite（前端） |
| HTTP | Axios（自动 JWT 拦截器） |

## 快速开始

### 环境要求
- JDK 17+
- MySQL 8.0+
- Maven 3.6+
- Node.js 16+ / npm 8+

### 1. 数据库初始化

```bash
mysql -u root -p < src/main/resources/sql/database_init.sql
# 如需退款字段，额外执行：
mysql -u root -p < src/main/resources/sql/add_refund_amount.sql
```

### 2. 修改配置

**后端** `src/main/resources/application.properties`：
```properties
spring.datasource.url=jdbc:mysql://localhost:3306/studyroom?useUnicode=true&characterEncoding=utf8&useSSL=false&serverTimezone=Asia/Shanghai&allowPublicKeyRetrieval=true
spring.datasource.username=你的用户名
spring.datasource.password=你的密码
```

**前端** `StudyRoom-ui/src/api/config.js`：
```javascript
API_BASE_URL: 'http://localhost:8081/api'
```

### 3. 启动服务

```bash
# 后端（端口 8081）
mvn spring-boot:run

# 前端（端口 5173）
cd StudyRoom-ui
npm install
npm run dev
```

### Windows 进程管理
```bash
netstat -ano | findstr :8081     # 查找占用端口的 PID
taskkill //F //PID <pid>         # 终止进程
```

## 测试账号

| 角色 | 用户名 | 密码 | 权限 |
|------|--------|------|------|
| 超级管理员 | `superadmin` | `123456` | 所有权限，可管理其他管理员 |
| 普通管理员 | 由超级管理员创建 | — | 除管理员管理外的所有权限 |
| 用户 | 自行注册 | — | 预约、使用、个人管理 |

## 系统访问

### 用户端
- 首页 `/`
- 登录 `/login` · 注册 `/register`
- 座位选择 `/seats` · 我的座位 `/my-seat`
- 个人中心 `/profile` · 消息通知 `/notifications`
- 帮助中心 `/help` · 联系我们 `/contact`
- 意见反馈 `/feedback` · 关于 `/about`
- 服务条款 `/terms` · 隐私政策 `/privacy`

### 管理后台
- 登录 `/admin-login`
- 仪表盘 `/admin` · 座位管理 `/admin/seats`
- 用户管理 `/admin/users` · 套餐管理 `/admin/packages`
- 订单管理 `/admin/orders` · 实时监控 `/admin/monitoring`
- 统计报表 `/admin/reports` · 管理员管理 `/admin/admins`
- 操作日志 `/admin/operation-logs` · 广播通知 `/admin/broadcast`

## 项目结构

```
StudyRoom/
├── src/main/java/com/example/studyroom/
│   ├── StudyRoomApplication.java
│   ├── config/
│   │   ├── SecurityConfig.java              # JWT + CORS + 端点权限
│   │   └── SchedulingConfig.java            # 定时任务启用
│   ├── controller/
│   │   ├── UserController.java              # 用户注册/登录/信息
│   │   ├── AdminController.java             # 管理员登录/注册/CRUD
│   │   ├── SeatController.java              # 座位查询（写操作经预约控制器）
│   │   ├── PackageController.java           # 套餐管理
│   │   ├── OrderController.java             # 订单查询（只读）
│   │   ├── SeatReservationController.java   # 预约/开始/结束/取消（所有订单写入）
│   │   ├── NotificationController.java      # 用户通知 + 管理员广播
│   │   ├── AutoReleaseController.java       # 手动触发过期处理
│   │   ├── MonitoringController.java        # 实时监控数据
│   │   ├── ReportController.java            # 统计报表
│   │   ├── OperationLogController.java      # 操作日志查询
│   │   ├── BatchOperationController.java    # 批量操作
│   │   └── AdminWorkbenchController.java    # 管理员工作台
│   ├── service/
│   │   ├── UserService.java
│   │   ├── AdminService.java
│   │   ├── SeatService.java
│   │   ├── PackageService.java
│   │   ├── OrderService.java
│   │   ├── SeatReservationService.java      # 核心预约逻辑 + 退款计算
│   │   ├── NotificationService.java         # 通知 + 过期提醒（每 60s）
│   │   ├── AutoReleaseService.java          # 过期订单释放（TransactionTemplate）
│   │   ├── MonitoringService.java
│   │   ├── ReportService.java               # 四类报表（收入/客流/利用率/活跃度）
│   │   ├── OperationLogService.java         # 审计日志
│   │   ├── BatchOperationService.java
│   │   └── AdminWorkbenchService.java
│   ├── mapper/
│   │   ├── UserMapper.java
│   │   ├── AdminMapper.java
│   │   ├── SeatMapper.java
│   │   ├── PackageMapper.java
│   │   ├── OrderMapper.java
│   │   ├── NotificationMapper.java
│   │   └── OperationLogMapper.java
│   ├── entity/
│   │   ├── User.java
│   │   ├── Admin.java
│   │   ├── Seat.java
│   │   ├── PackageInfo.java
│   │   ├── Order.java                       # 含 version 乐观锁字段
│   │   ├── Notification.java
│   │   └── OperationLog.java
│   └── security/
│       ├── JwtUtils.java                    # 令牌生成/验证
│       ├── JwtAuthenticationFilter.java     # 请求拦截
│       └── UserPrincipal.java               # 认证主体
├── src/main/resources/
│   ├── application.properties
│   ├── mapper/*.xml                         # MyBatis XML 映射（7 个）
│   └── sql/
│       ├── database_init.sql                # 完整建库建表 + 初始数据
│       └── add_refund_amount.sql            # 退款字段迁移
├── StudyRoom-ui/
│   ├── src/
│   │   ├── views/
│   │   │   ├── user/                        # 14 个用户页面
│   │   │   │   ├── Home.vue                 # 首页
│   │   │   │   ├── Login.vue / Register.vue
│   │   │   │   ├── Seats.vue                # 座位选择（底部浮动确认栏）
│   │   │   │   ├── MySeat.vue               # 我的座位（两阶段倒计时）
│   │   │   │   ├── Profile.vue              # 个人中心
│   │   │   │   ├── Payment.vue              # 支付页
│   │   │   │   ├── Notifications.vue        # 通知中心
│   │   │   │   ├── HelpCenter.vue / Contact.vue / Feedback.vue
│   │   │   │   └── About.vue / Terms.vue / Privacy.vue
│   │   │   └── admin/                       # 12 个管理页面
│   │   │       ├── Layout.vue               # 管理后台布局框架
│   │   │       ├── Dashboard.vue            # 仪表盘
│   │   │       ├── Seats.vue / Users.vue / Packages.vue / Orders.vue
│   │   │       ├── Monitoring.vue           # 实时监控
│   │   │       ├── Reports.vue              # ECharts 统计报表
│   │   │       ├── Admins.vue               # 管理员管理
│   │   │       ├── OperationLogs.vue        # 操作日志
│   │   │       ├── BroadcastNotification.vue
│   │   │       ├── AdminProfile.vue
│   │   │       └── NotFound.vue             # 404 页面
│   │   ├── components/
│   │   │   └── UserNavbar.vue               # 用户导航栏（主题切换 + 通知铃铛）
│   │   ├── composables/
│   │   │   ├── useTheme.js                  # 暗色模式切换
│   │   │   └── useNotifications.js          # 通知自动刷新（30s）
│   │   ├── api/
│   │   │   ├── request.js                   # Axios 实例 + JWT 拦截器
│   │   │   ├── config.js                    # 端点常量 + 状态码枚举
│   │   │   ├── user.js / admin.js / seat.js / package.js
│   │   │   ├── order.js / reservation.js / notification.js
│   │   │   ├── monitoring.js / report.js / operationLog.js
│   │   │   └── batchOperations.js
│   │   ├── store/
│   │   │   ├── user.js / admin.js / seat.js # Pinia 状态（持久化）
│   │   │   └── index.js
│   │   ├── router/
│   │   │   └── index.js                     # 路由守卫（requiresAuth/requiresAdmin/hideForAuth）
│   │   └── styles/
│   │       └── frontend-design-system.css   # 管理端设计系统
│   ├── package.json
│   └── vite.config.js                       # @ → src 别名
├── nginx-config/
│   └── studyroom.conf                       # Nginx 反向代理配置
├── docs/
│   ├── 接口文档.md                           # 完整 API 文档
│   └── 预约计时修复总结.md                    # 两阶段计时说明
├── 服务器管理脚本.sh                          # 生产环境服务管理
├── diagnose.sh                              # 服务器诊断脚本
├── pom.xml
└── README.md
```

## 核心业务逻辑

### 两阶段预约计时

```
用户选座 → 预约（status=1）
         → 15 分钟保留期（reservationExpireTime）
         → 用户点击"开始使用"（status=2）
         → 套餐计时（startTime + package duration → endTime）
         → 用户点击"结束使用"或自动过期（status=3/4）
```

**Phase 1（保留期 status=1）**：`startTime=null, endTime=null`，仅 `reservationExpireTime` 设定 15 分钟截止时间。超时未开始则自动取消并全额退款。

**Phase 2（使用期 status=2）**：用户点击"开始使用"后，`startTime/endTime` 设为实际开始 + 套餐时长，`actualEndTime` 记录实际开始时间。

### 退款规则（即时自动退款）

在 `SeatReservationService.calculateRefundAmount()` 统一计算：

| 条件 | 退款金额 |
|------|----------|
| status=1（未开始） | 全额退款 |
| status=2，使用 < 30 分钟 | 退 `总价 - min(¥10, 总价×50%)` |
| status=2，使用 30 分钟 ~ 50% 套餐时长 | 退 50% |
| status=2，使用 50% ~ 100% 套餐时长 | 按剩余时间比例退 |
| status=2，使用 ≥ 100% | 不退 |

所有退款即时执行，无需管理员审批。退款失败时订单不标记完成，下次定时任务重试。

### 自动释放

`AutoReleaseService` 每 60 秒扫描过期订单，使用 `TransactionTemplate` 逐单处理事务，兼容历史遗留数据。

### 并发控制

- `SeatMapper.selectByIdForUpdate(id)` — 悲观锁（SELECT ... FOR UPDATE）
- `UserMapper.deductBalanceAtomic(id, amount)` — 原子扣款（余额检查 + 扣款合一）
- `Order.version` — 乐观锁字段

## 数据库设计

### 主要数据表

| 表名 | 说明 |
|------|------|
| user | 用户（余额、状态、个人信息） |
| admin | 管理员（角色：1=普通, 2=超级；状态：0=禁用, 1=启用） |
| seat | 座位（状态：0=空闲, 1=已预约, 2=使用中；类型：0=普通, 1=包间, 2=讨论室） |
| package | 套餐（时长、价格、折扣、排序） |
| order | 订单（状态：1=已支付, 2=使用中, 3=已完成, 4=已取消；含退款金额、版本号） |
| seat_usage | 使用记录 |
| notification | 通知（类型：1=即将过期, 2=已过期, 3=预约成功, 4=开始使用, 5=结束使用, 6=余额不足） |
| operation_log | 操作审计日志（管理员操作 + IP） |
| system_config | 系统配置键值对 |

### 数据库初始化

```bash
# 完整初始化（建库 + 建表 + 初始数据）
mysql -u root -p < src/main/resources/sql/database_init.sql

# 退款字段迁移（如从旧版升级）
mysql -u root -p < src/main/resources/sql/add_refund_amount.sql
```

**注意**：MyBatis 启动时缓存表结构，执行 `ALTER TABLE` 后必须重启后端。

## API 接口概览

### 公开接口（无需认证）
| 方法 | 路径 | 说明 |
|------|------|------|
| POST | `/api/users/register` | 用户注册 |
| POST | `/api/users/login` | 用户登录 |
| POST | `/api/admin/login` | 管理员登录 |
| GET | `/api/seats/**` | 座位查询 |
| GET | `/api/packages/**` | 套餐查询 |
| GET | `/api/monitoring/system/health` | 健康检查 |

### 用户接口（需用户 JWT）
| 方法 | 路径 | 说明 |
|------|------|------|
| POST | `/api/seat-reservation/reserve` | 预约座位 |
| POST | `/api/seat-reservation/start-using` | 开始使用 |
| POST | `/api/seat-reservation/end-using` | 结束使用 |
| POST | `/api/seat-reservation/cancel` | 取消预约 |
| GET | `/api/seat-reservation/user` | 当前预约 |
| GET | `/api/orders/**` | 订单查询（只读） |
| GET | `/api/notifications/user/**` | 个人通知 |

### 管理员接口（需管理员 JWT）
| 方法 | 路径 | 说明 |
|------|------|------|
| POST | `/api/admin/register` | 注册管理员（仅超级管理员） |
| DELETE | `/api/admin/{id}` | 删除管理员（仅超级管理员） |
| POST | `/api/users/{id}/recharge` | 充值 |
| POST | `/api/users/{id}/deduct` | 扣款 |
| POST | `/api/users/{id}/reset-password` | 重置用户密码 |
| POST | `/api/notifications/admin/broadcast-all` | 广播通知 |
| POST | `/api/auto-release/process-expired` | 手动触发过期处理 |
| GET | `/api/reports/**` | 统计报表 |
| GET | `/api/operation-logs/**` | 操作日志 |

### 认证机制
- **双令牌**：用户 `user-token` + 管理员 `admin-token`，分别存储在 localStorage
- Axios 拦截器根据 URL 自动选择令牌（`/admin` 前缀 → admin-token）
- 所有接口返回 `{success, message, data}` 统一格式
- 拦截器自动解包 `response.data`，API 调用直接获取响应体

## 生产部署

### Nginx 配置
`nginx-config/studyroom.conf` 提供反向代理配置：
- `/api` → 后端 8081
- 静态文件 → Vue 构建产物
- Gzip 压缩 + 安全头

### 服务管理
```bash
# 使用管理脚本
bash 服务器管理脚本.sh start|stop|restart|status|logs|health
```

### 前端构建
```bash
cd StudyRoom-ui
npm run build    # 输出到 dist/
```

### 后端构建
```bash
mvn clean package    # 输出 target/studyroom-0.0.1-SNAPSHOT.jar
```

## 常见问题

| 问题 | 解决方案 |
|------|----------|
| 端口 8081 被占 | `netstat -ano \| findstr :8081` 找到 PID，`taskkill //F //PID <pid>` |
| 数据库连接失败 | 检查 MySQL 服务、连接参数、`studyroom` 库是否存在 |
| 前端无法访问 API | 确认后端已启动，检查 `config.js` 中 `API_BASE_URL` |
| MyBatis 字段映射错误 | 修改表结构后需重启后端（MyBatis 缓存表结构） |
| 座位状态卡住 | `UPDATE seat SET status = 0, update_time = NOW() WHERE id = <seat_id>` |
| 退款失败重试 | 自动释放服务下个周期自动重试，无需手动干预 |

## 许可证

MIT License
