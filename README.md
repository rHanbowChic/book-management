# book-management
一个 Spring Boot **图书管理系统**。Yet Another!

使用**前后端分离**架构，后端仅提供API，前端可适配各种实现，包括移动客户端、网页端、微信小程序，etc.

## 技术栈

标准的Spring Boot全家桶。

| 层次 | 技术选型 |
|------|----------|
| **语言** | Java 8 |
| **构建工具** | Maven（多模块） |
| **核心框架** | Spring Boot 2.6.13 |
| **ORM** | MyBatis（注解式 SQL，驼峰自动映射） |
| **数据库** | MySQL 8.x |
| **连接池** | HikariCP |
| **缓存** | Redis（Spring Data Redis） |
| **分页** | PageHelper |
| **密码加密** | Spring Security Crypto (BCrypt) |
| **API 文档** | SpringDoc OpenAPI (Swagger UI) |
| **JSON** | FastJSON + Jackson |
| **测试** | JUnit 5 + Mockito |
| **简化代码** | Lombok |

## 系统架构

这是一个**模块化单体（Modular Monolith）**，分为6个子模块。不需要在这里用微服务！

```
book-management (父工程)
├── book-management-common      # 公共基础设施
├── book-management-user        # 用户管理模块
├── book-management-bookinfo    # 图书信息管理模块
├── book-management-auth        # 认证与授权模块
├── book-management-loan        # 借阅 / 归还 / 罚金业务模块
└── book-management-bootstrap   # 应用启动入口
```

## 核心功能

总而言之，它做图书馆会做的事。

### 用户管理（`/userManagement/*`）

### 图书管理（`/bookManagement/*`）

### 认证与授权（`/loginService/*`）

### 借阅业务（`/bookBusiness/*`、`/student/*`、`/cb/*`）

| 前缀 | 面向用户 | 端点举例 |
|------|----------|----------|
| `/loginService` | 所有用户 | `/login`, `/logout`, `/check`, `/register` |
| `/userManagement` | 管理员 | `/list`, `/getById`, `/save`, `/changePassword` |
| `/bookManagement` | 管理员 | `/list`, `/getById`, `/save`, `/statistics` |
| `/bookBusiness` | 管理员 | `/borrowBook`, `/returnBook`, `/renewBorrow`, `/dailyRecordStatistics` |
| `/student` | 学生 | `/listRelevantRecords`, `/getPersonalTickets`, `/requestPayment` |
| `/cb` | 外部回调 | `/paymentNotify` |


## 测试覆盖

涉及复杂业务逻辑的核心Service方法均已被覆盖。

- `UserServiceTest`: 10 个用例，覆盖注册、登录验证、密码修改、重复检查
- `BookServiceTest`: 6 个用例，覆盖新增 / 更新图书的库存计算逻辑
- `ApplicationServiceTest`: 10 个用例，覆盖借书 / 还书 / 续借全部流程及异常路径
- `RecordServiceTest`: 2 个用例，覆盖借阅记录的新增与重复校验

## 待改进事项

- [ ] 缺少数据库初始化脚本。可以引入 Flyway/Liquibase 等管理数据库版本
- [ ] 数据库密码等为硬编码，应使用环境变量或配置中心
- [ ] `requestPaymentThenGetUrl()` 目前返回占位字符串。需要对接真实支付服务（购买API密钥...）
- [ ] 经典的竞态条件和数据不一致问题。`borrowBook()` 中存在乐观锁 TODO 注释，高并发场景下有超借风险。