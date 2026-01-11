# 微服务图书管理系统 API 文档

## 概述

本系统采用微服务架构，包含以下服务：
- **用户服务** (user-service): 端口 8080 - 用户认证和管理
- **目录服务** (catalog-service): 端口 8081 - 图书目录管理
- **流通服务** (circulation-service): 端口 8082 - 图书借阅管理
- **网关服务** (gateway-service): 端口 9999 - API网关和统一认证

所有API请求通过网关服务访问，网关地址：`http://localhost:9999`

## 认证与授权

### JWT令牌
- 所有受保护的API需要携带JWT令牌
- 令牌格式：`Bearer {token}`
- 令牌在登录成功后返回，有效期为24小时

### 用户角色
- `READER`: 普通读者
- `LIBRARIAN`: 图书管理员
- `ADMIN`: 系统管理员

## 1. 认证服务 API

### 1.1 用户注册
- **URL**: `/api/auth/register`
- **方法**: POST
- **认证**: 不需要
- **请求体**:
```json
{
  "username": "string",      // 用户名，唯一
  "password": "string",      // 密码
  "name": "string",          // 姓名
  "email": "string",         // 邮箱，唯一
  "userType": "READER"       // 用户类型：READER, LIBRARIAN, ADMIN
}
```
- **响应** (201 Created):
```json
{
  "code": 201,
  "message": "用户创建成功",
  "data": {
    "id": "uuid",
    "username": "string",
    "name": "string",
    "email": "string",
    "userType": "READER",
    "isActive": true,
    "maxBorrowLimit": 5,
    "currentBorrowed": 0
  }
}
```

### 1.2 用户登录
- **URL**: `/api/auth/login`
- **方法**: POST
- **认证**: 不需要
- **请求体**:
```json
{
  "username": "string",
  "password": "string"
}
```
- **响应** (200 OK):
```json
{
  "code": 200,
  "message": "success",
  "data": {
    "token": "jwt_token",
    "userId": "uuid",
    "name": "string",
    "userType": "READER",
    "expiration": 86400000
  }
}
```

### 1.3 健康检查
- **URL**: `/api/auth/health`
- **方法**: GET
- **认证**: 不需要
- **响应**:
```json
{
  "code": 200,
  "message": "success",
  "data": "User Service is healthy"
}
```

## 2. 用户管理 API

### 2.1 获取所有用户
- **URL**: `/api/users`
- **方法**: GET
- **认证**: 需要 (LIBRARIAN 或 ADMIN)
- **查询参数**:
  - `username`: 按用户名查询
  - `email`: 按邮箱查询
  - `userType`: 按用户类型查询 (READER, LIBRARIAN, ADMIN)
  - `name`: 按姓名搜索
- **响应**:
```json
{
  "code": 200,
  "message": "success",
  "data": {
    "users": [
      {
        "id": "uuid",
        "username": "string",
        "name": "string",
        "email": "string",
        "userType": "READER",
        "isActive": true,
        "maxBorrowLimit": 5,
        "currentBorrowed": 0
      }
    ]
  }
}
```

### 2.2 获取单个用户
- **URL**: `/api/users/{id}`
- **方法**: GET
- **认证**: 需要 (用户自己或管理员)
- **响应**:
```json
{
  "code": 200,
  "message": "success",
  "data": {
    "id": "uuid",
    "username": "string",
    "name": "string",
    "email": "string",
    "userType": "READER",
    "isActive": true,
    "maxBorrowLimit": 5,
    "currentBorrowed": 0
  }
}
```

### 2.3 按用户名查询用户
- **URL**: `/api/users/username/{username}`
- **方法**: GET
- **认证**: 需要
- **说明**: 专门为其他服务提供的接口

### 2.4 创建用户
- **URL**: `/api/users`
- **方法**: POST
- **认证**: 需要 (ADMIN)
- **请求体**: 同注册接口
- **响应**: 201 Created

### 2.5 更新用户
- **URL**: `/api/users/{id}`
- **方法**: PUT
- **认证**: 需要 (用户自己或管理员)
- **请求体**: 同注册接口
- **响应**: 200 OK

### 2.6 部分更新用户
- **URL**: `/api/users/{id}`
- **方法**: PATCH
- **认证**: 需要 (用户自己或管理员)
- **请求体**:
```json
{
  "name": "新姓名",
  "email": "新邮箱",
  "isActive": false
}
```
- **响应**: 200 OK

### 2.7 删除用户
- **URL**: `/api/users/{id}`
- **方法**: DELETE
- **认证**: 需要 (ADMIN)
- **响应**: 200 OK

### 2.8 获取可用用户
- **URL**: `/api/users/available`
- **方法**: GET
- **认证**: 需要
- **说明**: 获取借阅未达上限的用户
- **响应**: 用户列表

### 2.9 按激活状态获取用户
- **URL**: `/api/users/active/{active}`
- **方法**: GET
- **认证**: 需要 (LIBRARIAN 或 ADMIN)
- **响应**: 用户列表

## 3. 图书目录 API

### 3.1 获取所有图书
- **URL**: `/api/books`
- **方法**: GET
- **认证**: 不需要
- **响应**:
```json
{
  "code": 200,
  "message": "success",
  "data": [
    {
      "id": "uuid",
      "isbn": "string",
      "title": "string",
      "authorId": "uuid",
      "category": "string",
      "publisher": "string",
      "publishYear": 2024,
      "stock": 10,
      "available": 8,
      "description": "string"
    }
  ]
}
```

### 3.2 搜索图书
- **URL**: `/api/books/search`
- **方法**: GET
- **认证**: 不需要
- **查询参数**:
  - `authorId`: 按作者ID查询
  - `keyword`: 按书名关键词搜索
  - `category`: 按分类查询
- **响应**: 图书列表

### 3.3 按ISBN查询图书
- **URL**: `/api/books/isbn/{isbn}`
- **方法**: GET
- **认证**: 不需要
- **响应**: 单个图书信息

### 3.4 获取可借阅图书
- **URL**: `/api/books/available`
- **方法**: GET
- **认证**: 不需要
- **响应**: 可借阅图书列表

### 3.5 获取单个图书
- **URL**: `/api/books/{id}`
- **方法**: GET
- **认证**: 不需要
- **响应**: 单个图书信息

### 3.6 创建图书
- **URL**: `/api/books`
- **方法**: POST
- **认证**: 需要 (LIBRARIAN 或 ADMIN)
- **请求体**:
```json
{
  "isbn": "string",
  "title": "string",
  "authorId": "uuid",
  "category": "string",
  "publisher": "string",
  "publishYear": 2024,
  "stock": 10,
  "description": "string"
}
```
- **响应**: 201 Created

### 3.7 更新图书
- **URL**: `/api/books/{id}`
- **方法**: PUT
- **认证**: 需要 (LIBRARIAN 或 ADMIN)
- **请求体**: 同创建接口
- **响应**: 200 OK

### 3.8 部分更新图书
- **URL**: `/api/books/{id}`
- **方法**: PATCH
- **认证**: 需要 (LIBRARIAN 或 ADMIN)
- **请求体**:
```json
{
  "available": 5,
  "title": "新书名",
  "stock": 15
}
```
- **响应**: 200 OK

### 3.9 删除图书
- **URL**: `/api/books/{id}`
- **方法**: DELETE
- **认证**: 需要 (ADMIN)
- **响应**: 200 OK

## 4. 图书借阅 API

### 4.1 获取所有借阅记录
- **URL**: `/api/loans`
- **方法**: GET
- **认证**: 需要 (LIBRARIAN 或 ADMIN)
- **响应**:
```json
{
  "code": 200,
  "message": "success",
  "data": {
    "loans": [
      {
        "id": "uuid",
        "bookId": "uuid",
        "userId": "uuid",
        "borrowDate": "2024-01-01T10:00:00",
        "dueDate": "2024-02-01T10:00:00",
        "returnDate": null,
        "status": "BORROWED",
        "renewCount": 0
      }
    ]
  }
}
```

### 4.2 按图书ID获取借阅记录
- **URL**: `/api/loans/book/{bookId}`
- **方法**: GET
- **认证**: 需要
- **响应**: 借阅记录列表

### 4.3 按用户ID获取借阅记录
- **URL**: `/api/loans/user/{userId}`
- **方法**: GET
- **认证**: 需要 (用户自己或管理员)
- **响应**: 借阅记录列表

### 4.4 借阅图书
- **URL**: `/api/loans/borrow`
- **方法**: POST
- **认证**: 需要 (READER, LIBRARIAN, ADMIN)
- **请求头**:
  - `X-User-Id`: 用户ID (网关自动添加)
  - `X-Username`: 用户名 (网关自动添加)
  - `X-User-Role`: 用户角色 (网关自动添加)
- **请求体**:
```json
{
  "bookIsbn": "string",
  "userId": "uuid"
}
```
- **响应** (201 Created):
```json
{
  "code": 201,
  "message": "借阅成功",
  "data": {
    "id": "uuid",
    "bookId": "uuid",
    "userId": "uuid",
    "borrowDate": "2024-01-01T10:00:00",
    "dueDate": "2024-02-01T10:00:00",
    "returnDate": null,
    "status": "BORROWED",
    "renewCount": 0
  }
}
```

### 4.5 归还图书
- **URL**: `/api/loans/return/{loanId}`
- **方法**: POST
- **认证**: 需要 (LIBRARIAN 或 ADMIN)
- **响应**:
```json
{
  "code": 200,
  "message": "success",
  "data": "归还成功"
}
```

### 4.6 续借图书
- **URL**: `/api/loans/renew/{loanId}`
- **方法**: POST
- **认证**: 需要 (用户自己或管理员)
- **响应**:
```json
{
  "code": 200,
  "message": "success",
  "data": "续借成功"
}
```

### 4.7 获取图书借阅次数
- **URL**: `/api/loans/count/{bookId}`
- **方法**: GET
- **认证**: 需要
- **响应**: 借阅次数 (整数)

### 4.8 检查用户是否借阅某图书
- **URL**: `/api/loans/isBorrowed`
- **方法**: GET
- **认证**: 需要
- **查询参数**:
  - `bookId`: 图书ID
  - `userId`: 用户ID
- **响应**: true/false

### 4.9 获取逾期借阅记录
- **URL**: `/api/loans/overdue`
- **方法**: GET
- **认证**: 需要 (LIBRARIAN 或 ADMIN)
- **响应**: 逾期借阅记录列表

## 5. 服务发现与健康检查

### 5.1 服务端口信息
- **URL**: `/api/users/port` (用户服务)
- **URL**: `/api/loans/port` (流通服务)
- **方法**: GET
- **认证**: 不需要
- **响应**:
```json
{
  "code": 200,
  "message": "success",
  "data": {
    "containerName": "user-service-1",
    "port": "8080"
  }
}
```

### 5.2 服务间连接测试
- **URL**: `/api/loans/userport` (测试流通服务连接用户服务)
- **URL**: `/api/loans/bookport` (测试流通服务连接目录服务)
- **方法**: GET
- **认证**: 不需要
- **响应**: 服务连接状态信息

## 6. 错误响应格式

所有API错误响应遵循统一格式：

```json
{
  "code": 错误码,
  "message": "错误描述",
  "data": null
}
```

### 常见错误码
- `200`: 成功
- `201`: 创建成功
- `400`: 请求参数错误
- `401`: 未认证或认证失败
- `403`: 权限不足
- `404`: 资源不存在
- `500`: 服务器内部错误
- `503`: 服务暂时不可用

## 7. 使用示例

### 7.1 用户注册和登录流程
```bash
# 1. 注册用户
curl -X POST http://localhost:9999/api/auth/register \
  -H "Content-Type: application/json" \
  -d '{
    "username": "testuser",
    "password": "password123",
    "name": "测试用户",
    "email": "test@example.com",
    "userType": "READER"
  }'

# 2. 登录获取令牌
curl -X POST http://localhost:9999/api/auth/login \
  -H "Content-Type: application/json" \
  -d '{
    "username": "testuser",
    "password": "password123"
  }'

# 3. 使用令牌访问受保护API
curl -X GET http://localhost:9999/api/users \
  -H "Authorization: Bearer {your_jwt_token}"
```

### 7.2 图书借阅流程
```bash
# 1. 查询可借阅图书
curl -X GET http://localhost:9999/api/books/available

# 2. 借阅图书
curl -X POST http://localhost:9999/api/loans/borrow \
  -H "Authorization: Bearer {your_jwt_token}" \
  -H "Content-Type: application/json" \
  -d '{
    "bookIsbn": "978-7-121-12345-6",
    "userId": "user-uuid"
  }'
```

## 8. 部署信息

### 服务端口
- 网关服务: 9999
- 用户服务: 8080
- 目录服务: 8081
- 流通服务: 8082
- Nacos控制台: 8848

### 数据库
- 用户数据库: user_db (端口 3306)
- 目录数据库: catalog_db (端口 3307)
- 流通数据库: circulation_db (端口 3308)
- Nacos数据库: nacos_db (端口 3309)

---

**文档版本**: 1.0  
**最后更新**: 2024年1月  
**系统版本**: 微服务图书管理系统 v1.0
