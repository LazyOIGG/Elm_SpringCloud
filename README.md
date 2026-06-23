# 饿了么外卖系统 - Spring Cloud 微服务架构

## 项目简介

本项目是一个基于 Spring Cloud 的分布式微服务外卖系统，采用 DDD（领域驱动设计）架构，包含用户管理、商家管理、购物车、订单等核心业务模块。每个业务服务均部署为三节点集群，实现高可用和负载均衡。

## 技术栈

| 技术                          | 版本       | 说明          |
|-----------------------------|----------|-------------|
| Spring Boot                 | 4.0.3    | 基础框架        |
| Spring Cloud                | 2025.1.1 | 微服务框架       |
| Spring Cloud Gateway        | 5.0.1    | API 网关      |
| Spring Cloud Netflix Eureka | 5.0.1    | 服务注册与发现     |
| Spring Cloud Config         | 5.0.1    | 配置中心        |
| Spring Cloud OpenFeign      | 5.0.1    | 服务间调用       |
| Spring Cloud LoadBalancer   | 5.0.1    | 客户端负载均衡     |
| Spring Cloud Bus            | 5.0.1    | 消息总线（配置刷新）  |
| Resilience4j                | 2.3.0    | 熔断降级        |
| Spring Data JPA             | 4.0.3    | 数据持久化       |
| Hibernate                   | 7.2.4    | ORM 框架      |
| MySQL                       | 9.7.0    | 数据库         |
| RabbitMQ                    | -        | 消息队列        |
| Knife4j                     | 4.5.0    | API 文档      |
| Lombok                      | 1.18.42  | 代码简化        |

## 项目结构

```
Elm_SpringCloud/
├── Elm_Common/                  # 公共模块（实体类、DTO、Feign 接口、工具类）
│
├── Service_Business_11000/      # 商家服务实例1（端口 11000）
├── Service_Business_11001/      # 商家服务实例2（端口 11001）
├── Service_Business_11002/      # 商家服务实例3（端口 11002）
│
├── Service_Cart_12000/          # 购物车服务实例1（端口 12000）
├── Service_Cart_12001/          # 购物车服务实例2（端口 12001）
├── Service_Cart_12002/          # 购物车服务实例3（端口 12002）
│
├── Service_Order_13000/         # 订单服务实例1（端口 13000）
├── Service_Order_13001/         # 订单服务实例2（端口 13001）
├── Service_Order_13002/         # 订单服务实例3（端口 13002）
│
├── Service_User_14000/          # 用户服务实例1（端口 14000）
├── Service_User_14001/          # 用户服务实例2（端口 14001）
├── Service_User_14002/          # 用户服务实例3（端口 14002）
│
├── Gateway_9000/                # API 网关（端口 9000）
│
├── Eureka_21000/                # 注册中心节点1（端口 21000）
├── Eureka_21001/                # 注册中心节点2（端口 21001）
├── Eureka_21002/                # 注册中心节点3（端口 21002）
│
├── Config_20000/                # 配置中心节点1（端口 20000）
├── Config_20001/                # 配置中心节点2（端口 20001）
└── Config_20002/                # 配置中心节点3（端口 20002）
```

## 端口分配

| 服务类型       | 端口范围          | 实例数 | 说明           |
|------------|---------------|-----|--------------|
| Gateway    | 9000          | 1   | API 网关       |
| Eureka     | 21000-21002   | 3   | 注册中心集群       |
| Config     | 20000-20002   | 3   | 配置中心集群       |
| Business   | 11000-11002   | 3   | 商家服务集群       |
| Cart       | 12000-12002   | 3   | 购物车服务集群      |
| Order      | 13000-13002   | 3   | 订单服务集群       |
| User       | 14000-14002   | 3   | 用户服务集群       |

## 启动顺序

### 第一步：Eureka 注册中心集群

```
Eureka_21000 → Eureka_21001 → Eureka_21002
```

三个节点互相注册，形成高可用集群。全部启动后才能进行下一步。

### 第二步：Config 配置中心集群

```
Config_20000 → Config_20001 → Config_20002
```

> **前置条件**：RabbitMQ 必须已启动（端口 5672），Config 使用 Spring Cloud Bus 实现配置刷新。

### 第三步：业务服务集群

每个服务至少启动一个实例，建议全部启动实现高可用：

```
# 商家服务（任选或全部启动）
Service_Business_11000
Service_Business_11001
Service_Business_11002

# 购物车服务
Service_Cart_12000
Service_Cart_12001
Service_Cart_12002

# 订单服务
Service_Order_13000
Service_Order_13001
Service_Order_13002

# 用户服务
Service_User_14000
Service_User_14001
Service_User_14002
```

> **前置条件**：MySQL 数据库（端口 3306，数据库名 `elm`）和 RabbitMQ 必须已启动。

### 第四步：API 网关

```
Gateway_9000
```

## 负载均衡

项目使用 Spring Cloud LoadBalancer 实现客户端负载均衡：

| 调用方式                | 说明                          |
|--------------------|-----------------------------|
| Gateway → 服务       | 通过 `lb://` URI 轮询分发请求到服务集群  |
| 服务间调用（OpenFeign）  | Feign 客户端自动集成 LoadBalancer   |
| 策略                  | 默认 Round Robin（轮询）          |

Feign 调用超时配置（通过远程配置中心下发）：

```yaml
spring:
  cloud:
    openfeign:
      client:
        config:
          default:
            connectTimeout: 3000   # 连接超时 3 秒
            readTimeout: 5000      # 读取超时 5 秒
    loadbalancer:
      health-check:
        path: /actuator/health     # 健康检查路径
        interval: 10s              # 检查间隔
      cache:
        ttl: 30s                   # 服务列表缓存时间
```

## API 网关路由

所有外部请求通过 Gateway（端口 9000）访问：

| 路径前缀                          | 转发服务    | 说明     |
|-------------------------------|---------|--------|
| /UserController/**            | service-user    | 用户管理   |
| /DeliveryAddressController/** | service-user    | 收货地址管理 |
| /BusinessController/**        | service-business | 商家管理   |
| /FoodController/**            | service-business | 食品管理   |
| /CartController/**            | service-cart    | 购物车管理  |
| /OrdersController/**          | service-order   | 订单管理   |

## API 文档

每个服务实例启动后，可通过 Knife4j 访问 API 文档：

```
http://localhost:{端口}/doc.html
```

示例：
- `http://localhost:11000/doc.html` — 商家服务实例1
- `http://localhost:12000/doc.html` — 购物车服务实例1

## 数据库

所有业务服务连接同一个数据库 `elm`，包含以下表：

| 表名              | 说明    | 关联服务   |
|-----------------|-------|-------|
| user            | 用户表   | 用户服务  |
| deliveryaddress | 收货地址表 | 用户服务  |
| business        | 商家表   | 商家服务  |
| food            | 食品表   | 商家服务  |
| cart            | 购物车表  | 购物车服务 |
| orders          | 订单表   | 订单服务  |
| orderdetailet   | 订单明细表 | 订单服务  |

## 环境要求

- JDK 17+
- MySQL 8.0+
- RabbitMQ 3.8+
- Maven 3.6+

## 常见问题

### 1. 服务无法注册到 Eureka

检查 Eureka 集群是否全部启动，`defaultZone` 配置是否正确指向 `eurekaService21000:21000`、`eurekaService21001:21001`、`eurekaService21002:21002`。

### 2. 配置无法从 Config Server 拉取

- 检查 Config Server 是否启动
- 检查 RabbitMQ 是否启动（Config Bus 依赖 RabbitMQ）
- 检查 GitHub 仓库 `Elm_SpringCloud_Config` 是否可访问

### 3. Feign 调用超时

- 检查目标服务是否注册到 Eureka
- 如果集群中只有部分实例运行，LoadBalancer 可能轮询到未启动的实例
- 建议启动集群中的所有实例，或调整 Feign 超时配置

### 4. 数据库连接失败

检查 MySQL 是否启动，数据库名是否为 `elm`，用户名密码是否正确。

### 5. 前端无法调用后端

检查 Gateway 是否启动，前端 `baseURL` 是否指向 `http://localhost:9000`。

## 相关项目

- 远程配置仓库：[Elm_SpringCloud_Config](https://github.com/LazyOIGG/Elm_SpringCloud_Config)
- 前端项目：`E:\Code\Vue\elm-vue-springcloud`
