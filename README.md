# Tingshu 有声书平台

## 项目概述

Tingshu 是一款基于微服务架构的有声书内容分享平台，支持音频专辑管理、用户系统、订单支付、搜索服务、积分体系等核心功能。项目采用 Spring Cloud Alibaba 技术栈构建，具有高可用、易扩展的特点。

### 主要功能

- **专辑管理**：音频专辑的创建、分类、审核、统计
- **声音管理**：音频文件上传、转码、播放
- **用户系统**：用户注册登录、VIP服务、收听记录
- **评论系统**：专辑评论、点赞、回复
- **订单支付**：订单生成、微信支付、退款处理
- **账户系统**：账户余额、充值记录、支付记录
- **搜索服务**：专辑搜索、ES索引重建
- **积分系统**：积分规则、积分记录、余额查询
- **任务调度**：定时任务、异步处理
- **数据同步**：CDC数据变更捕获

### 技术特点

- 微服务架构，服务拆分合理
- API网关统一路由
- Nacos服务注册与配置中心
- Feign服务间调用
- 消息队列异步处理
- 分布式缓存
- 分布式事务

## 环境要求

### 开发环境

| 组件 | 版本要求 |
|-----|---------|
| JDK | 17+ |
| Maven | 3.6+ |
| Node.js | 16+ (前端项目) |
| Git | 2.0+ |

### 运行环境

| 组件 | 版本要求 | 用途 |
|-----|---------|------|
| MySQL | 8.0.30+ | 主数据库 |
| Redis | 6.x+ | 缓存、分布式锁 |
| Kafka | 2.13-3.1.0 | 消息队列 |
| Nacos | 2.x+ | 服务注册配置 |
| MinIO | 最新版 | 对象存储 |
| 腾讯云VOD | 2.1.4 | 音视频转码 |
| XXL-JOB | 2.4.0 | 定时任务 |

### 依赖版本

| 依赖 | 版本 |
|-----|------|
| Spring Boot | 3.0.5 |
| Spring Cloud | 2022.0.2 |
| Spring Cloud Alibaba | 2022.0.0.0-RC1 |
| MyBatis-Plus | 3.5.3.1 |
| Knife4j | 4.1.0 |
| Redisson | 3.20.0 |

## 安装与配置

### 1. 环境准备

```bash
# 安装JDK 17
# 下载地址: https://www.oracle.com/java/technologies/downloads/

# 安装Maven
# 下载地址: https://maven.apache.org/download.cgi

# 配置环境变量
export JAVA_HOME=/path/to/jdk-17
export MAVEN_HOME=/path/to/maven
export PATH=$JAVA_HOME/bin:$MAVEN_HOME/bin:$PATH
```

### 2. 数据库配置

```sql
-- 创建数据库
CREATE DATABASE tingshu_account DEFAULT CHARACTER SET utf8mb4;
CREATE DATABASE tingshu_album DEFAULT CHARACTER SET utf8mb4;
CREATE DATABASE tingshu_dispatch DEFAULT CHARACTER SET utf8mb4;
CREATE DATABASE tingshu_live DEFAULT CHARACTER SET utf8mb4;
CREATE DATABASE tingshu_order DEFAULT CHARACTER SET utf8mb4;
CREATE DATABASE tingshu_payment DEFAULT CHARACTER SET utf8mb4;
CREATE DATABASE tingshu_points DEFAULT CHARACTER SET utf8mb4;
CREATE DATABASE tingshu_system DEFAULT CHARACTER SET utf8mb4;
CREATE DATABASE tingshu_user DEFAULT CHARACTER SET utf8mb4;

-- 执行SQL脚本
source DB/tingshu_account.sql
source DB/tingshu_album.sql
source DB/tingshu_order.sql
source DB/tingshu_payment.sql
source DB/tingshu_points.sql
source DB/tingshu_system.sql
source DB/tingshu_user.sql
```

### 3. 项目构建

```bash
# 克隆项目
git clone <repository-url>
cd tingshu-parent

# 构建项目
mvn clean install -DskipTests
```

### 4. 配置说明

各服务模块的配置文件位于 `src/main/resources/bootstrap.properties`，主要配置项：

```properties
# 服务名称
spring.application.name=service-album

# 环境配置
spring.profiles.active=dev

# Nacos配置
spring.cloud.nacos.discovery.server-addr=192.168.13.128:8848
spring.cloud.nacos.config.server-addr=192.168.13.128:8848
spring.cloud.nacos.config.prefix=${spring.application.name}
spring.cloud.nacos.config.file-extension=yaml
spring.cloud.nacos.config.shared-configs[0].data-id=common.yaml
```

### 5. 启动顺序

```bash
# 1. 启动Nacos
sh startup.sh -m standalone

# 2. 启动Kafka
# 3. 启动Redis
# 4. 启动MinIO

# 5. 启动网关
cd server-gateway
mvn spring-boot:run

# 6. 启动各业务服务
cd service/service-album
mvn spring-boot:run

cd service/service-user
mvn spring-boot:run

# ... 依次启动其他服务
```

## 使用指南

### API文档访问

各服务模块集成 Knife4j 提供API文档，访问地址：

```
http://localhost:端口号/doc.html
```

### 核心功能使用

#### 专辑管理

- 创建专辑：`POST /album/info`
- 获取专辑信息：`GET /album/info/{id}`
- 获取专辑列表：`GET /album/info/list`
- 专辑分类管理：`GET /category/{categoryId}`

#### 用户管理

- 用户登录：`POST /user/login`
- 获取用户信息：`GET /user/info/{id}`
- 获取收听进度：`GET /user/listen/{userId}/{albumId}`

#### 订单管理

- 创建订单：`POST /order/info`
- 获取订单列表：`GET /order/info/list`
- 取消订单：`PUT /order/info/cancel/{orderId}`

#### 支付管理

- 微信支付：`POST /payment/wxPay`
- 支付回调：`POST /payment/wxPay/notify`

#### 评论管理

- 添加评论：`POST /comment`
- 获取评论列表：`GET /comment/list/{albumId}`
- 点赞评论：`PUT /comment/like/{id}`

#### 搜索服务

- 搜索专辑：`GET /search/album/{keyword}`
- 重建索引：`POST /search/item/rebuild`

## 项目结构说明

```
tingshu-parent/
├── common/                          # 公共模块
│   ├── common-util/                # 工具类
│   ├── common-log/                 # 日志组件
│   ├── rabbit-util/                # RabbitMQ工具
│   └── service-util/               # 服务工具类
├── model/                          # 数据模型
├── service/                        # 业务服务
│   ├── service-album/              # 专辑管理服务
│   │   ├── api/                    # API控制器
│   │   ├── mapper/                 # 数据访问
│   │   ├── service/                # 业务逻辑
│   │   ├── config/                 # 配置类
│   │   ├── receiver/               # 消息接收
│   │   └── task/                   # 定时任务
│   ├── service-user/               # 用户服务
│   ├── service-order/              # 订单服务
│   ├── service-payment/            # 支付服务
│   ├── service-account/            # 账户服务
│   ├── service-search/             # 搜索服务
│   ├── service-point/              # 积分服务
│   ├── service-cdc/                # 数据同步
│   └── service-dispatch/           # 任务调度
├── service-client/                 # 服务客户端
│   ├── service-album-client/
│   ├── service-user-client/
│   ├── service-order-client/
│   └── ...
└── server-gateway/                 # API网关
```

### 模块职责

| 模块 | 职责 |
|-----|------|
| common | 提供公共组件和工具 |
| model | 实体类、VO、DTO定义 |
| service-album | 专辑、声音、评论管理 |
| service-user | 用户、VIP、收听记录 |
| service-order | 订单、减免管理 |
| service-payment | 支付、退款处理 |
| service-account | 账户、充值管理 |
| service-search | 全文搜索服务 |
| service-point | 积分系统 |
| service-cdc | 数据变更同步 |
| service-dispatch | 定时任务调度 |
| server-gateway | 网关路由、鉴权 |

## 贡献指南

### 代码规范

1. **命名规范**
   - 类名：大驼峰命名，如 `UserInfoService`
   - 方法名：小驼峰命名，如 `getUserInfo()`
   - 常量：全大写下划线，如 `DEFAULT_PAGE_SIZE`
   - 包名：全小写，如 `com.atguigu.tingshu.album`

2. **接口设计**
   - 遵循 Controller → Service → Repository 分层架构
   - 每个功能点拆分为独立接口
   - 基于接口编程，高层不依赖低层实现

3. **异常处理**
   - 使用统一的异常类型和错误码
   - 配合全局异常处理机制

4. **日志规范**
   - 使用 SLF4J 日志框架
   - 关键操作记录日志

### 提交规范

```
<type>(<scope>): <subject>

<body>

<footer>
```

**Type类型**：
- feat: 新功能
- fix: Bug修复
- docs: 文档更新
- style: 代码格式
- refactor: 重构
- test: 测试
- chore: 构建工具

### PR流程

1. Fork 项目
2. 创建特性分支 `git checkout -b feature/xxx`
3. 提交代码 `git commit -m 'feat(module): xxx'`
4. 推送分支 `git push origin feature/xxx`
5. 创建 Pull Request
6. 代码审查
7. 合并到主分支

## 许可证

本项目基于 MIT License 开源。

## 联系方式

- 项目维护者：尚硅谷
- 技术支持：https://www.atguigu.com

## 致谢

感谢以下开源项目：
- Spring Boot / Spring Cloud
- MyBatis-Plus
- Knife4j
- Redisson
- MinIO
