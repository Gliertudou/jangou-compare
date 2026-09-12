# 简购比价（Jangou Compare）

核心电商购物系统 + 类识货比价导购扩展模块。前后端分离，可本地启动、可演示。

- **核心电商**：注册登录（JWT）、商品浏览/搜索/分类、购物车、下单、模拟支付、订单管理、后台管理
- **比价导购**：多平台价格对比（3-5 平台）、最低价推荐、180 天历史价格趋势（ECharts）、降价提醒（站内通知）、Quartz 定时采集任务

> 所有平台（京东/天猫/拼多多/苏宁/唯品会）均为**演示命名**，价格由 `MockPriceCollector` 模拟生成，**不抓取任何真实网站**，不实现真实支付。

## 技术栈

| 层 | 技术 |
|---|---|
| 后端 | Java 17、Spring Boot 3.x、Spring Security + JWT、MyBatis-Plus、MySQL 8、Redis 7、Quartz、Knife4j |
| 前端 | Vue 3 + Vite + TypeScript、Pinia、Vue Router、Element Plus、ECharts 5、Axios |
| 工程 | Maven、Docker Compose |

## 目录结构

```text
├── backend/                  # Spring Boot 后端
│   └── src/main/java/com/example/shop/
│       ├── common/           # Result 统一响应、全局异常、SecurityUtil
│       ├── config/           # Security / Redis / Quartz / Knife4j 配置
│       ├── controller/       # 用户端接口
│       │   └── admin/        # 后台管理接口（ADMIN 角色）
│       ├── service/          # 业务逻辑
│       ├── mapper/           # MyBatis-Plus Mapper
│       ├── entity/           # 15 张表实体
│       ├── dto/              # request / vo
│       ├── job/              # Quartz 采集任务 Job
│       └── collector/        # PriceCollector 接口 + Mock/OpenApi/PublicPage 实现
├── frontend/                 # Vue3 前端（用户端 + 管理端同工程）
│   └── src/
│       ├── api/              # axios 封装 + 模块 API
│       ├── views/user/       # 用户端页面
│       ├── views/admin/      # 后台管理页面
│       ├── layouts/          # 用户端 / 管理端布局
│       ├── stores/           # Pinia（用户、购物车）
│       ├── router/           # 路由与守卫
│       └── components/       # ProductCard、PriceChart(ECharts)
├── sql/
│   ├── 01-schema.sql         # 建库建表（15 表）
│   └── 02-data.sql           # 模拟数据（5 平台 / 24 商品 / 180 天历史价格 / 订单 / 任务）
├── docker-compose.yml        # MySQL + Redis（可选 backend 容器化）
├── docker-compose.local.yml  # 本地覆盖：MySQL 映射 3307（本机 3306 被占用时）
└── smoke-test.ps1            # 端到端冒烟测试（30 项检查）
```

## 快速启动

### 方式一：Docker 启动数据库 + 本地跑前后端（推荐）

```bash
# 1. 启动 MySQL + Redis（首次自动执行 sql/ 初始化，含模拟数据）
docker compose up -d

# 2. 启动后端（确保本机 JDK 17 + Maven）
cd backend
mvn spring-boot:run

# 3. 启动前端（确保本机 Node 18+）
cd frontend
npm install
npm run dev
```

### 方式二：全部容器化

```bash
docker compose --profile full up -d --build
# 后端: http://localhost:8080
```

### 方式三：预构建产物部署（新设备免编译）

先构建产物（或使用已构建好的发布包）：

```bash
# 后端可执行 jar（目标设备只需 JDK 17+，无需 Maven）
cd backend && mvn package -DskipTests

# 前端构建产物（任意静态服务器托管，无需 Node 常驻）
cd frontend && npm install && npm run build
```

目标设备步骤：

```bash
# 1. 启动 MySQL + Redis（自动初始化库表与模拟数据）
docker compose up -d

# 2. 启动后端
java -jar backend/target/shop-1.0.0.jar

# 3. 前端：将 frontend/dist/ 托管到静态服务器，并把 /api 反向代理到后端 8080
```

Nginx 反向代理示例：

```nginx
server {
    listen 80;
    root /var/www/jangou/dist;
    index index.html;
    location /api { proxy_pass http://localhost:8080; }
    location / { try_files $uri $uri/ /index.html; }
}
```

### 数据库手动初始化（可选）

如果 MySQL 已存在且未自动初始化：

```bash
mysql -h127.0.0.1 -uroot -p123456 < sql/01-schema.sql
mysql -h127.0.0.1 -uroot -p123456 < sql/02-data.sql
```

## 访问入口

| 入口 | 地址 |
|---|---|
| 用户端 | http://localhost:5173 |
| 管理后台 | http://localhost:5173/admin |
| 接口文档（Knife4j） | http://localhost:8080/doc.html |

### 默认账号

| 角色 | 账号 | 密码 |
|---|---|---|
| 管理员 | admin | admin123 |
| 普通用户 | user | user123 |

## 演示流程建议

1. **用户端**：登录 `user/user123` → 首页浏览商品 → 进入商品详情 → 点击"去比价"
2. **比价页**：查看 5 平台价格表（最低价标记）→ 切换 30/90/180 天历史趋势 → 设置降价提醒（目标价设为高于当前到手价，便于触发）
3. **购物下单**：加购 → 购物车勾选结算 → 模拟支付
4. **管理后台**：登录 `admin/admin123` → 数据看板（ECharts）→ 采集任务 → 手动"执行"任务
5. **验证通知**：执行采集任务后，回到用户端"消息通知"查看降价提醒通知；采集日志中查看执行记录

## 核心接口一览（前缀 /api）

| 模块 | 接口 |
|---|---|
| 认证 | POST `/auth/register`、POST `/auth/login`、GET `/auth/me` |
| 商品 | GET `/products`、GET `/products/{id}`、GET `/categories` |
| 购物车 | GET/POST `/cart`、PUT/DELETE `/cart/{itemId}` |
| 订单 | POST `/orders`、GET `/orders`、GET `/orders/{id}`、POST `/orders/{id}/pay`、POST `/orders/{id}/cancel` |
| 比价 | GET `/compare/products/{productId}/prices`、GET `/compare/products/{productId}/lowest`、GET `/compare/products/{productId}/history?days=30` |
| 提醒 | POST/GET `/price-alerts`、PUT/DELETE `/price-alerts/{id}` |
| 通知 | GET `/notifications`、PUT `/notifications/{id}/read`、PUT `/notifications/read-all` |
| 后台 | `/admin/users`、`/admin/products`、`/admin/categories`、`/admin/orders`、`/admin/payments`、`/admin/platforms`、`/admin/collect-tasks`（+`/{id}/run`）、`/admin/collect-logs`、`/admin/dashboard/stats` |

商品/分类/比价为公开只读接口；购物车/订单/提醒/通知需登录；`/api/admin/**` 需 ADMIN 角色。

## 配置说明

后端配置 `backend/src/main/resources/application.yml`：

| 配置 | 默认值 | 说明 |
|---|---|---|
| `spring.datasource.*` | localhost:3306 / root / 123456 | MySQL 连接 |
| `spring.data.redis.*` | localhost:6379 | Redis（缓存商品详情/最低价/历史价格，TTL 5-30 分钟） |
| `jwt.secret` | demo 密钥 | 生产环境务必更换（≥32 字符） |
| `jwt.expire-hours` | 48 | Token 有效期 |
| `collect.mock.fluctuation` | 0.05 | 模拟采集器价格波动幅度 ±5% |

## 采集与比价逻辑

```text
Quartz(cron) → 采集Job → PriceCollector(Mock/OpenApi/PublicPage)
  → 获取 价格/运费/优惠 → 计算到手价
  → 写入 price_history
  → 更新 platform_product 当前价/到手价/更新时间
  → 重算商品最低价
  → 检查 price_alert（到手价 ≤ 目标价 且未重复通知）→ 写入 notification
  → 写入 collect_log（状态/条数/耗时）
  → 清除 Redis 缓存（product:detail / compare:lowest / compare:history）
```

`PriceCollector` 为统一接口；`MockPriceCollector` 为默认实现（模拟波动）；`OpenApiPriceCollector`、`PublicPagePriceCollector` 为预留扩展点（后者默认关闭）。**遵守 robots.txt 与平台条款，不实现登录绕过、验证码识别、代理池等任何反爬手段。**

## 运行测试

```bash
cd backend
mvn test   # 26 个单元测试（购物车/订单/比价/降价提醒/Mock采集器/Redis序列化回归）

# 端到端冒烟测试（需先启动 MySQL/Redis 与后端，30 项检查）
powershell -ExecutionPolicy Bypass -File ../smoke-test.ps1
```

## 常见问题

- **端口冲突**：MySQL 3306 / Redis 6379 / 后端 8080 / 前端 5173，如占用请修改 `docker-compose.yml` 与 `application.yml`。本机 3306 被占用时可改用 3307 映射：
  `docker compose -p jangou -f docker-compose.yml -f docker-compose.local.yml up -d`，
  后端启动前设置环境变量 `SPRING_DATASOURCE_URL=jdbc:mysql://localhost:3307/shop_compare?useUnicode=true&characterEncoding=utf8&serverTimezone=Asia/Shanghai&useSSL=false&allowPublicKeyRetrieval=true`
- **数据初始化失败重置**：`docker compose down -v` 删除卷后重新 `up -d`
- **历史价格图数据量大**：24 商品 × ~5 平台 × 180 天 ≈ 2 万行，查询已按天聚合与索引优化
