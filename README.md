# 花间集 · 鲜花电商系统

一个前后端分离的鲜花电商演示项目：**顾客 / 商家 / 平台管理员** 三种角色，一套系统、三套工作台，覆盖从商品上架、跨店下单、拆单发货、评价晒图到售后退款、平台审计的完整闭环。

后端 Spring Boot 3 + MyBatis-Plus + MySQL 8 + Spring Security(JWT)，前端 Vue 3 + Vite + Element Plus + Pinia + ECharts，接口文档用 Knife4j（OpenAPI 3）自动生成。

---

## 目录结构

```
flower-platform/
├── flower-shop/                 # 后端（Spring Boot 3，端口 8080，context-path=/api）
│   ├── src/main/java/org/wpy/   # controller / service / mapper / entity / dto / vo / config ...
│   ├── src/main/resources/
│   │   └── application.yml      # 数据源、JWT、上传、Knife4j 配置
│   ├── uploads/                 # 演示图片（商品图 / 店铺 Logo），开箱即用
│   └── pom.xml
├── flower-front/                # 前端（Vue 3 + Vite，端口 5173）
│   ├── src/
│   │   ├── api/                 # 按模块拆分的接口封装
│   │   ├── layouts/             # 顾客 / 商家 / 平台 三套布局
│   │   ├── router/              # 按角色动态挂载路由树
│   │   ├── stores/              # Pinia：用户、购物车
│   │   └── views/               # auth / customer / merchant / admin
│   ├── docs/screenshots/        # 各页面截图
│   └── package.json
├── sql/flower_mange.sql         # 数据库结构与演示数据（含分类、商品、订单、评价、公告、轮播）
└── README.md
```

---

## 功能一览

### 顾客端

- 首页：轮播图（可跳商品/站内页/外链）、公告栏、商品推荐
- 商品：分类筛选、关键词、价格区间、综合/价格排序、详情（SPU + 多规格 SKU）、评价与评分分布
- 购物车、确认订单（可跨店下单，**按店铺自动拆单**）、地址簿
- 订单：待支付 / 待发货 / 待收货 / 已完成 / 已取消，支付、取消、确认收货、申请售后
- 售后：仅退款 / 退货退款，撤销申请
- 评价：星级 + 文字 + 晒图（最多 3 张），可匿名
- 收藏：**商品与店铺都能收藏**，店铺主页可一键进店、看店内全部鲜花
- 个人中心：资料与头像、改密（改密后旧 JWT 立即失效，即「改密即踢下线」）

### 商家端

- 数据看板：销售额、订单量、商品数、待处理事项
- 商品管理：SPU + 多 SKU 新增/编辑、上下架、删除、Excel 导出
- 订单管理：本店订单分页、详情、发货、导出
- 评价管理：回复评价
- 售后处理：同意 / 驳回 / 完成退款
- 店铺设置：店铺名称、Logo、简介（与个人资料、改密分栏）

### 平台管理端

- 数据看板：用户/商家/商品/订单总览，近 7 日订单趋势、订单状态分布、价格带分布、商家成交排行（ECharts）
- 分类管理：两级分类树
- 商品管理：全平台商品检索
- 轮播图管理：图片上传、标题、跳转链接、排序、启用/停用
- 公告管理：发布、编辑、下架、删除
- 订单管理：全平台订单、详情、导出
- 用户管理：按角色/状态检索、启用/禁用
- 商家管理：店铺检索、启用/停用
- 操作日志：管理员每一次增删改都留痕（操作人、模块、动作、URI、参数脱敏、IP、耗时、结果）

---

## 技术栈

| 层 | 选型 |
| --- | --- |
| 后端框架 | Spring Boot 3.3.5、Spring Security 6、Spring Validation |
| 持久层 | MyBatis-Plus 3.5.7（逻辑删除、分页插件）、MySQL 8 |
| 认证 | JWT（jjwt 0.12.5）+ 自定义过滤器 + `tokenVersion` 版本号 |
| 文档 | Knife4j 4.5.0（OpenAPI 3），`@Tag` / `@Operation` / `@Parameter` / `@Schema` 全覆盖 |
| 报表 | Apache POI 5.2.5（订单、商品 Excel 导出） |
| 前端 | Vue 3.5、Vite 6、Vue Router 4、Pinia 2、Axios、Element Plus 2.9、ECharts 5 |
| 运行环境 | JDK 17+（实测 21）、Node 18+、MySQL 8 |

---

## 快速开始

### 1. 准备数据库

```bash
# 建库并导入结构 + 演示数据（脚本里已含 CREATE DATABASE）
mysql -uroot -p < sql/flower_mange.sql
```

默认连接串：`jdbc:mysql://127.0.0.1:3306/flower_mange`。

### 2. 启动后端

```bash
cd flower-shop
./mvnw spring-boot:run          # Windows: mvnw.cmd spring-boot:run
```

- 服务地址：`http://localhost:8080/api`
- 接口文档：`http://localhost:8080/api/doc.html`（分组：认证与公共 / 顾客端 / 商家端 / 管理端）
- 首次启动会自动创建管理员账号（`app.admin.*`），已存在则跳过

配置项支持环境变量覆盖，不想改文件可以这样起：

```bash
DB_USERNAME=root DB_PASSWORD=你的密码 JWT_SECRET=至少32字节的随机串 ./mvnw spring-boot:run
```

| 变量 | 默认值 | 说明 |
| --- | --- | --- |
| `DB_HOST` / `DB_PORT` / `DB_NAME` | `127.0.0.1` / `3306` / `flower_mange` | 数据源 |
| `DB_USERNAME` / `DB_PASSWORD` | `root` / `123456` | 数据库账号 |
| `JWT_SECRET` | 内置演示密钥 | **上线必须更换** |

### 3. 启动前端

```bash
cd flower-front
npm install
npm run dev
```

打开 `http://localhost:5173`。开发环境通过 Vite 代理把 `/api` 转发到后端，目标地址在 `.env.development` 的 `VITE_PROXY_TARGET`（默认 `http://localhost:8080`）。如果你把后端换成了 8888，改这里再重启 dev。

### 4. 演示账号

| 角色 | 账号 | 密码 | 说明 |
| --- | --- | --- | --- |
| 平台管理员 | `admin` | `Admin@123456` | 首次启动自动创建 |
| 顾客 | `huahua` | `123456` | 花小满 |
| 商家 | `huadian` | `123456` | 城南花店 |
| 商家 | `huajian` | `123456` | 花间小铺 |

---

## 页面预览

| 登录 | 商品列表 |
| --- | --- |
| ![登录](flower-front/docs/screenshots/login.png) | ![商品列表](flower-front/docs/screenshots/products.png) |

| 商品详情 | 订单拆单 |
| --- | --- |
| ![商品详情](flower-front/docs/screenshots/product-detail.png) | ![订单拆单](flower-front/docs/screenshots/order-split.png) |

| 商家看板 | 平台看板 |
| --- | --- |
| ![商家看板](flower-front/docs/screenshots/merchant-dashboard.png) | ![平台看板](flower-front/docs/screenshots/admin-dashboard.png) |

更多截图见 `flower-front/docs/screenshots/`。

---

## 设计要点

**1. 三角色双隔离**

前端按登录角色动态 `router.addRoute` 挂载对应路由树，切账号时卸载旧树；后端 Spring Security 按路径前缀（`/customer/**`、`/merchant/**`、`/admin/**`）校验角色，商家查询强制带 `merchant_id` 条件，从接口层杜绝越权。

**2. JWT + tokenVersion「改密即踢下线」**

`user.token_version` 存在 token 里，每次请求与库中版本比对；改密时版本 +1，旧 token 立刻失效，无需维护黑名单。

**3. 跨店下单自动拆单**

购物车按 `merchant_id` 分组，一次结算生成多个订单，每个商家只看到自己那张单，订单项保存规格名与单价快照，商品后续改价不影响历史订单。

**4. 订单状态机**

`PAY_WAIT → PAID → SHIPPED → FINISHED`，可取消分支到 `CANCEL`；状态流转集中在 `OrderStatusEnum`，业务代码不直接拼状态字符串。

**5. 统一响应与异常**

所有接口返回 `Result<T>{code,msg,data,timestamp}`；参数校验、业务异常、权限异常由 `GlobalExceptionHandler` 统一转换，前端拦截器统一弹提示。

**6. 收藏单表承载两类对象**

`favorite(user_id, target_type, target_id)` 用 `SPU` / `SHOP` 区分商品与店铺，唯一键 `uk_user_target` 防重复；取消后再收藏走 restore，避免逻辑删除 + 唯一键冲突。

**7. 操作日志 AOP**

`@AdminLog(module, action)` 注解切面记录管理员写操作，参数自动脱敏截断，落 `admin_operation_log` 供审计。

**8. 文档即代码**

Controller 全量 `@Tag` / `@Operation` / `@Parameter`，DTO / VO / Entity 全量 `@Schema`，Knife4j 按业务域分 4 组，敏感字段（如密码）`hidden = true`。

---

## 常见问题

| 现象 | 原因与处理 |
| --- | --- |
| 登录提示「服务端异常」 | 前端代理目标与后端端口不一致，检查 `flower-front/.env.development` |
| 商品图片 404 | 后端工作目录下需有 `uploads/`；用 `flower-shop` 目录启动，或把 `uploads` 放到运行目录 |
| 文档页 500 | Spring Boot 升到 3.4+ 时 springdoc 需显式升级到 2.7+，或把 Boot 固定在 3.3.x |
| 时间差 8 小时 | 数据源 `serverTimezone=Asia/Shanghai` 与 Jackson 时区需保持一致 |
| 建表/字段报错 | 请用 MySQL 8（脚本使用 `utf8mb4_0900_ai_ci` 排序规则） |

---

## 说明

- 项目用于学习与演示，商品/店铺图片为示例素材，商用请自行确认素材版权。
- `uploads/` 里的演示图片故意入库，方便克隆后直接看到效果；正式环境建议改为对象存储并忽略该目录。
- 如需在本地继续开发，建议把 `application.yml` 里的数据库口令与 `JWT_SECRET` 换成自己的，或者用环境变量注入。
