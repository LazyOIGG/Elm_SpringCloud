# 饿了么外卖系统 - Spring Cloud 微服务版

> 基于 Spring Cloud 2025 + Spring Boot 4.0 + JPA 构建的分布式外卖订餐系统

## 项目简介

这是一个仿饿了么外卖平台的全栈项目，采用微服务架构设计，实现了商家浏览、菜品选购、购物车管理、订单创建与支付等核心业务流程。系统由三个独立仓库组成：

| 仓库                                                                           | 说明        | 技术栈                                             |
|------------------------------------------------------------------------------|-----------|-------------------------------------------------|
| **Elm_SpringCloud**（本仓库）                                                     | 后端微服务集群   | Spring Cloud 2025.1.1 + Spring Boot 4.0.3 + JPA |
| [Elm_SpringCloud_Config](https://github.com/LazyOIGG/Elm_SpringCloud_Config) | 远程配置文件仓库  | Git + Spring Cloud Config                       |
| [elm-vue-springcloud](https://github.com/LazyOIGG/elm-vue-springcloud)       | 前端 SPA 应用 | Vue 3 + Element Plus + UnoCSS                   |

## 系统架构

```
                           ┌─────────────────┐
                           │  前端 (Vue 3)    │
                           │ localhost:5173   │
                           └────────┬────────┘
                                    │
                                    ▼
┌──────────────────────────────────────────────────────────────────┐
│                     Gateway 网关 (:9000)                         │
│            路由转发 │ Token 认证 │ 熔断降级 │ CORS               │
└──────────────┬──────────────────┬──────────────────┬─────────────┘
               │                  │                  │
               ▼                  ▼                  ▼
    ┌─────────────────┐ ┌─────────────────┐ ┌─────────────────┐
    │  Eureka 集群     │ │  Config 集群     │ │   业务服务集群    │
    │  :21000/01/02   │ │  :20000/01/02   │ │                 │
    └─────────────────┘ └─────────────────┘ └────────┬────────┘
                                                      │
                          ┌───────────────────────────┼───────────────────────────┐
                          │                           │                           │
                          ▼                           ▼                           ▼
               ┌──────────────────┐       ┌──────────────────┐       ┌──────────────────┐
               │  Business 服务    │       │   Cart 服务       │       │   Order 服务     │
               │  :11000/01/02    │◄──────│  :12000/01/02    │       │  :13000/01/02    │
               │  商家/菜品管理    │  Feign│  购物车管理       │       │  订单管理        │
               └──────────────────┘       └──────────────────┘       └────────┬───────┘
                                                                               │ Feign
                                                                               ▼
                                                                    ┌──────────────────┐
                                                                    │   User 服务      │
                                                                    │  :14000/01/02    │
                                                                    │  用户/地址管理    │
                                                                    └──────────────────┘
```

## 模块说明

### 基础设施层

| 模块                 | 端口          | 说明                           |
|--------------------|-------------|------------------------------|
| Eureka_21000/01/02 | 21000-21002 | 服务注册中心集群（3 节点互注，高可用）         |
| Config_20000/01/02 | 20000-20002 | 配置中心集群（从 Git 仓库读取配置，Bus 热刷新） |
| Gateway_9000       | 9000        | API 网关（统一路由、认证、熔断）           |

### 业务服务层

| 模块               | 端口          | 说明          | 核心接口       |
|------------------|-------------|-------------|------------|
| Service_Business | 11000-11002 | 商家服务（3 实例）  | 商家列表、菜品查询  |
| Service_Cart     | 12000-12002 | 购物车服务（3 实例） | 购物车增删改查    |
| Service_Order    | 13000-13002 | 订单服务（3 实例）  | 订单创建、支付、查询 |
| Service_User     | 14000-14002 | 用户服务（3 实例）  | 登录注册、收货地址  |

### 公共模块

| 模块         | 说明                                   |
|------------|--------------------------------------|
| Elm_Common | 实体类（Entity）、DTO、ApiResponse 统一响应、工具类 |

## 技术栈

### 后端

| 技术                          | 版本                | 说明                                            |
|-----------------------------|-------------------|-----------------------------------------------|
| Spring Boot                 | 4.0.3             | 基础框架                                          |
| Spring Cloud                | 2025.1.1          | 微服务框架                                         |
| Spring Cloud Gateway        | 5.0.1             | API 网关                                        |
| Spring Cloud Netflix Eureka | 5.0.1             | 服务注册与发现                                       |
| Spring Cloud Config         | 5.0.1             | 配置中心                                          |
| Spring Cloud OpenFeign      | 5.0.1             | 声明式服务调用                                       |
| Spring Cloud LoadBalancer   | 5.0.1             | 客户端负载均衡                                       |
| Spring Cloud Bus            | 5.0.1             | 消息总线（配置刷新）                                    |
| Resilience4j                | 2.3.0             | 熔断降级（CircuitBreaker / RateLimiter / Bulkhead） |
| Spring Data JPA             | 4.0.3             | 数据持久化                                         |
| Hibernate                   | 7.2.4             | ORM 框架                                        |
| MySQL                       | 9.7.0 (connector) | 数据库                                           |
| RabbitMQ                    | -                 | 消息队列（Config Bus 依赖）                           |
| Knife4j                     | 4.5.0             | API 文档（OpenAPI 3）                             |
| Lombok                      | 1.18.42           | 代码简化                                          |
| JDK                         | 17                | Java 版本                                       |

### 前端

| 技术           | 版本   | 说明                    |
|--------------|------|-----------------------|
| Vue          | 3.5  | 前端框架（Composition API） |
| Vite         | 7.2  | 构建工具                  |
| Element Plus | 2.13 | UI 组件库                |
| UnoCSS       | 66.5 | 原子化 CSS 框架            |
| Axios        | 1.13 | HTTP 客户端              |
| Vue Router   | 4.6  | 前端路由                  |

## 核心功能

### 用户模块
- 手机号注册/登录
- Token 认证（UUID Token，网关统一校验）
- 收货地址管理（增删改查）

### 商家模块
- 按分类浏览商家列表
- 商家详情查看
- 菜品列表展示

### 购物车模块
- 添加菜品到购物车（同菜品自动累加数量）
- 修改购物车数量
- 清空购物车

### 订单模块
- 创建订单（含订单明细）
- 批量创建订单
- 订单支付（模拟）
- 按状态查询订单
- 历史订单查看

## 容错机制

项目实现了完整的多层容错体系：

```
前端请求 → Gateway(9000)
              ├─ AuthGlobalFilter      → 401 未授权
              ├─ CircuitBreaker Filter → 503 熔断降级
              └─ 路由转发 → 服务集群
                             ├─ @RateLimiter → 限流降级
                             ├─ @Bulkhead    → 隔板降级
                             └─ FallbackFactory → Feign 熔断静默降级
```

| 层级 | 组件              | 触发条件            | 效果          |
|----|-----------------|-----------------|-------------|
| 网关 | Token 认证        | 无 Token 访问受保护接口 | 401         |
| 网关 | CircuitBreaker  | 下游服务失败率 > 阈值    | 503，等待后半开探测 |
| 服务 | @RateLimiter    | 接口调用超过限流阈值      | 降级响应        |
| 服务 | @Bulkhead       | 并发调用超过隔板阈值      | 降级响应        |
| 服务 | FallbackFactory | Feign 调用下游服务失败  | 返回默认数据      |

## 快速开始

### 环境要求

- JDK 17+
- Maven 3.8+
- MySQL 8.x
- RabbitMQ 3.x（Config Bus 依赖）
- Node.js 20+（前端）

### 后端启动

```bash
# 1. 创建数据库并导入数据
mysql -u root -p < elm.sql

# 2. 修改远程配置
# 编辑 Elm_SpringCloud_Config 仓库中的 service-*-dev.yml
# 修改数据库连接信息和 RabbitMQ 配置

# 3. 按顺序启动服务

# 3.1 启动 Eureka 注册中心集群
mvn spring-boot:run -pl Eureka_21000
mvn spring-boot:run -pl Eureka_21001
mvn spring-boot:run -pl Eureka_21002

# 3.2 启动 Config 配置中心集群（需先启动 RabbitMQ）
mvn spring-boot:run -pl Config_20000
mvn spring-boot:run -pl Config_20001
mvn spring-boot:run -pl Config_20002

# 3.3 启动业务服务（每个服务至少启动一个实例）
mvn spring-boot:run -pl Service_Business_11000
mvn spring-boot:run -pl Service_Cart_12000
mvn spring-boot:run -pl Service_Order_13000
mvn spring-boot:run -pl Service_User_14000

# 3.4 启动 API 网关
mvn spring-boot:run -pl Gateway_9000
```

### 前端启动

```bash
cd elm-vue-springcloud
npm install
npm run dev
```

访问 http://localhost:5173

## API 文档

启动服务后，通过 Knife4j 访问各服务的 API 文档：

| 服务       | 文档地址                            | 认证             |
|----------|---------------------------------|----------------|
| Business | http://localhost:11000/doc.html | admin / 123456 |
| Cart     | http://localhost:12000/doc.html | admin / 123456 |
| Order    | http://localhost:13000/doc.html | admin / 123456 |
| User     | http://localhost:14000/doc.html | admin / 123456 |

## 网关路由

所有外部请求通过 Gateway（端口 9000）统一访问：

| 路径前缀                          | 转发目标             | 说明     |
|-------------------------------|------------------|--------|
| /UserController/**            | service-user     | 用户管理   |
| /DeliveryAddressController/** | service-user     | 收货地址管理 |
| /BusinessController/**        | service-business | 商家管理   |
| /FoodController/**            | service-business | 菜品管理   |
| /CartController/**            | service-cart     | 购物车管理  |
| /OrdersController/**          | service-order    | 订单管理   |

## 数据库

所有业务服务连接同一个数据库 `elm`，包含以下表：

| 表名              | 说明    | 关联服务     |
|-----------------|-------|----------|
| user            | 用户表   | User     |
| deliveryaddress | 收货地址表 | User     |
| business        | 商家表   | Business |
| food            | 菜品表   | Business |
| cart            | 购物车表  | Cart     |
| orders          | 订单表   | Order    |
| orderdetailet   | 订单明细表 | Order    |

## 端口分配

| 服务类型     | 端口范围        | 实例数 |
|----------|-------------|-----|
| Gateway  | 9000        | 1   |
| Eureka   | 21000-21002 | 3   |
| Config   | 20000-20002 | 3   |
| Business | 11000-11002 | 3   |
| Cart     | 12000-12002 | 3   |
| Order    | 13000-13002 | 3   |
| User     | 14000-14002 | 3   |

## 测试

### 单元测试

项目使用 JUnit 5 + Mockito + MockMvc 进行控制器层单元测试，所有测试通过 Mock 服务层依赖，不连接真实数据库。

```bash
# 运行所有测试
mvn test

# 运行单个模块测试
mvn test -pl Service_Business_11000

# 运行指定测试类
mvn test -pl Service_Business_11000 -Dtest=BusinessControllerTest
```

测试统计：6 个控制器、25 个接口、49 个测试用例。

### JMeter 压力测试

项目提供 JMeter 测试计划 `测试计划-饿了么.jmx`，覆盖：
- 熔断器测试（停止下游服务 → 超时 → 503）
- 限流器测试（高并发 → 触发限流）
- Token 认证测试（401 / 200）
- 隔板隔离测试（并发超限 → 降级）
- 功能测试（全接口验证）

## 配置管理

### 远程配置仓库

业务服务的配置存储在 [Elm_SpringCloud_Config](https://github.com/LazyOIGG/Elm_SpringCloud_Config) 仓库，通过 Spring Cloud Config Server 统一管理：

- `service-business-dev.yml` - 商家服务配置
- `service-cart-dev.yml` - 购物车服务配置
- `service-order-dev.yml` - 订单服务配置
- `service-user-dev.yml` - 用户服务配置

### 配置热更新

通过 Spring Cloud Bus + RabbitMQ 实现配置热更新：

```bash
# 刷新所有服务配置
curl -X POST http://localhost:20000/actuator/busrefresh
```

## 项目结构

```
Elm_SpringCloud/
├── pom.xml                              # 父 POM（统一版本管理）
├── elm.sql                              # 数据库初始化脚本
├── 测试计划-饿了么.jmx                    # JMeter 测试计划
│
├── Elm_Common/                          # 公共模块
│   └── src/main/java/ynu/edu/
│       ├── entity/                      # 实体类（JPA Entity）
│       ├── dto/                         # DTO、ApiResponse
│       └── util/                        # 工具类（TokenStore）
│
├── Gateway_9000/                        # API 网关
│   └── src/main/java/ynu/edu/gateway/
│       ├── AuthGlobalFilter.java        # 全局认证过滤器
│       └── FallbackController.java      # 熔断降级控制器
│
├── Service_Business_1100{0,1,2}/        # 商家服务（3 实例）
├── Service_Cart_1200{0,1,2}/            # 购物车服务（3 实例）
├── Service_Order_1300{0,1,2}/           # 订单服务（3 实例）
├── Service_User_1400{0,1,2}/            # 用户服务（3 实例）
│
├── Eureka_2100{0,1,2}/                  # Eureka 注册中心（3 节点）
├── Config_2000{0,1,2}/                  # Config 配置中心（3 节点）
│
└── docs/                                # 项目文档
    ├── 单元测试说明.md
    ├── 集群调用延迟问题分析.md
    └── 容错机制完整说明.md
```

## 跨服务调用关系

| 调用方   | 被调用方     | Feign 接口              | 降级策略              |
|-------|----------|-----------------------|-------------------|
| Cart  | Business | BusinessServiceClient | 返回默认商家信息 / 空食品列表  |
| Order | Business | BusinessServiceClient | 返回默认商家信息 / 默认食品信息 |
| Order | Cart     | CartServiceClient     | 返回空购物车列表          |

## 常见问题

### 服务无法注册到 Eureka
检查 Eureka 集群是否全部启动，确认 `defaultZone` 配置正确指向三个节点。

### 配置无法从 Config Server 拉取
- 确认 Config Server 已启动
- 确认 RabbitMQ 已启动（Config Bus 依赖）
- 确认 GitHub 仓库 `Elm_SpringCloud_Config` 可访问

### Feign 调用超时
- 确认目标服务已注册到 Eureka
- 如果集群只有部分实例运行，LoadBalancer 可能轮询到未启动的实例
- 建议启动集群中的所有实例，或调整 Feign 超时配置

### 前端出现 401
请求未携带 Token。登录后 Token 自动保存到 sessionStorage，请求拦截器自动添加 Authorization 头。

## 相关文档

- [单元测试说明](docs/单元测试说明.md)
- [集群调用延迟问题分析](docs/集群调用延迟问题分析.md)
- [容错机制完整说明](docs/容错机制完整说明.md)

## 许可证

本项目仅供学习参考。
