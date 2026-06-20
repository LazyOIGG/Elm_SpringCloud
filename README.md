# 饿了么外卖系统 - Spring Cloud 微服务架构

## 项目简介

本项目是一个基于 Spring Cloud 的分布式微服务外卖系统，采用 DDD（领域驱动设计）架构，包含用户管理、商家管理、购物车、订单等核心业务模块。

## 技术栈

| 技术                          | 版本       | 说明      |
|-----------------------------|----------|---------|
| Spring Boot                 | 4.0.3    | 基础框架    |
| Spring Cloud                | 2025.1.1 | 微服务框架   |
| Spring Cloud Gateway        | 5.0.1    | API 网关  |
| Spring Cloud Netflix Eureka | 5.0.1    | 服务注册与发现 |
| Spring Cloud Config         | -        | 配置中心    |
| Spring Cloud OpenFeign      | -        | 服务间调用   |
| Spring Cloud Bus            | -        | 消息总线    |
| Resilience4j                | 2.3.0    | 熔断降级    |
| Spring Data JPA             | -        | 数据持久化   |
| MySQL                       | 9.7.0    | 数据库     |
| RabbitMQ                    | -        | 消息队列    |
| Knife4j                     | 4.5.0    | API 文档  |
| Lombok                      | 1.18.42  | 代码简化    |

## 项目结构

```
Elm_SpringCloud/
├── Elm_Common/              # 公共模块（实体类、DTO、工具类）
├── User_Service/            # 用户微服务（端口 15001）
├── Business_Service/        # 商家微服务（端口 15002）
├── Cart_Service/            # 购物车微服务（端口 15003）
├── Order_Service/           # 订单微服务（端口 15004）
├── Gateway_13000/           # API 网关（端口 13000）
├── Eureka_19000/            # 注册中心节点1（端口 19000）
├── Eureka_19001/            # 注册中心节点2（端口 19001）
├── Eureka_19002/            # 注册中心节点3（端口 19002）
├── Config_17000/            # 配置中心节点1（端口 17000）
├── Config_17001/            # 配置中心节点2（端口 17001）
└── Config_17002/            # 配置中心节点3（端口 17002）
```

## 启动顺序

### 1. 启动基础设施（必须最先启动）

```
Eureka_19000 → Eureka_19001 → Eureka_19002
```

> **注意**：三个 Eureka 节点需要全部启动，形成集群高可用。

### 2. 启动配置中心

```
Config_17000 → Config_17001 → Config_17002
```

> **注意**：
> - Config 服务依赖 RabbitMQ，请确保 RabbitMQ 已启动
> - 配置文件从 GitHub 仓库 `https://github.com/LazyOIGG/Elm_SpringCloud_Config.git` 读取

### 3. 启动业务服务

```
User_Service → Business_Service → Cart_Service → Order_Service
```

> **注意**：
> - 所有业务服务都依赖 MySQL 数据库，请确保数据库已启动
> - 所有业务服务都依赖 RabbitMQ（用于 Spring Cloud Bus 配置刷新）

### 4. 启动网关

```
Gateway_13000
```

> **注意**：Gateway 依赖所有业务服务，请在业务服务启动后再启动。

## 环境要求

- JDK 17+
- MySQL 8.0+
- RabbitMQ 3.8+
- Maven 3.6+

## 数据库配置

所有业务服务连接同一个数据库 `elm`，包含以下 7 张表：

| 表名              | 说明    | 所属服务             |
|-----------------|-------|------------------|
| user            | 用户表   | User_Service     |
| business        | 商家表   | Business_Service |
| food            | 食品表   | Business_Service |
| cart            | 购物车表  | Cart_Service     |
| orders          | 订单表   | Order_Service    |
| orderdetailet   | 订单明细表 | Order_Service    |
| deliveryaddress | 收货地址表 | User_Service     |

## API 网关路由

所有请求通过 Gateway（端口 13000）访问：

| 路径前缀                          | 转发服务             | 示例                                                          |
|-------------------------------|------------------|-------------------------------------------------------------|
| /UserController/**            | User_Service     | POST /UserController/getUserByIdByPass                      |
| /DeliveryAddressController/** | User_Service     | POST /DeliveryAddressController/listDeliveryAddressByUserId |
| /BusinessController/**        | Business_Service | POST /BusinessController/listAllBusiness                    |
| /FoodController/**            | Business_Service | POST /FoodController/listFoodByBusinessId                   |
| /CartController/**            | Cart_Service     | POST /CartController/listCart                               |
| /OrdersController/**          | Order_Service    | POST /OrdersController/createOrders                         |

## API 文档

启动服务后，通过 Knife4j 访问 API 文档：

```
http://localhost:{port}/doc.html
```

## 端口汇总

| 服务               | 端口                |
|------------------|-------------------|
| Gateway          | 13000             |
| Eureka           | 19000/19001/19002 |
| Config           | 17000/17001/17002 |
| User_Service     | 15001             |
| Business_Service | 15002             |
| Cart_Service     | 15003             |
| Order_Service    | 15004             |

## 常见问题

### 1. 服务无法注册到 Eureka

检查 Eureka 集群是否全部启动，`defaultZone` 配置是否正确。

### 2. 配置无法刷新

检查 RabbitMQ 是否启动，Spring Cloud Bus 配置是否正确。

### 3. Feign 调用失败

检查目标服务是否注册到 Eureka，服务名称是否匹配。

### 4. 数据库连接失败

检查 MySQL 服务是否启动，数据库名是否为 `elm`，连接配置是否正确。

### 5. Config Server 无法拉取配置

检查 GitHub 仓库地址是否正确，网络是否可访问。

### 6. 前端无法调用后端

检查 Gateway 是否启动，前端 baseURL 是否指向 `http://localhost:13000`。
