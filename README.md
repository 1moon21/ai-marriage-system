# AI婚恋系统

基于 Spring Boot + Vue 3 的智能婚恋匹配系统。

## 技术栈

### 后端
- **框架**: Spring Boot 3.2.x
- **数据库**: H2 (文件持久化)
- **安全**: Spring Security
- **ORM**: Spring Data JPA

### 前端
- **框架**: Vue 3 + Vite
- **UI组件**: Element Plus
- **路由**: Vue Router
- **HTTP客户端**: Axios

## 功能特性

- ✅ 用户注册与登录
- ✅ 个人资料管理
- ✅ 偏好设置（匹配条件）
- ✅ AI智能匹配推荐
- ✅ 匹配互动（喜欢/拒绝）
- ✅ 双向匹配检测

## 快速开始

### 环境要求

- JDK 17+
- Maven 3.8+
- Node.js 18+
- npm 9+

### 启动后端服务

```bash
cd ai
mvn spring-boot:run
```

后端服务将在 http://localhost:8080 启动

### 启动前端服务

```bash
cd frontend
npm install
npm run dev
```

前端服务将在 http://localhost:3000 启动

### 访问系统

打开浏览器访问 http://localhost:3000

## 测试账号

系统启动时会自动创建以下测试账号：

| 用户名 | 密码 |
|--------|------|
| testuser | 123456 |
| testgirl | 123456 |
| testboy | 123456 |
| testwoman | 123456 |

## 项目结构

```
aisystem/
├── ai/                    # 后端服务
│   ├── src/main/java/     # Java源代码
│   ├── src/main/resources/# 配置文件
│   └── pom.xml            # Maven配置
├── frontend/              # 前端应用
│   ├── src/               # Vue源代码
│   ├── index.html         # 入口HTML
│   ├── package.json       # npm配置
│   └── vite.config.js     # Vite配置
└── README.md              # 项目说明
```

## API接口

### 认证接口
- `POST /api/auth/register` - 用户注册
- `POST /api/auth/login` - 用户登录
- `GET /api/auth/me` - 获取当前用户

### 用户接口
- `GET /api/users/me/profile` - 获取个人资料
- `PUT /api/users/me/profile` - 更新个人资料

### 匹配接口
- `GET /api/matches/preferences` - 获取偏好设置
- `PUT /api/matches/preferences` - 更新偏好设置
- `GET /api/matches/candidates` - 获取匹配候选人
- `POST /api/matches/action` - 匹配操作（喜欢/拒绝）

## H2数据库控制台

访问 http://localhost:8080/h2-console 查看数据库

- JDBC URL: `jdbc:h2:file:./data/matchmakingdb`
- Username: `sa`
- Password: (空)

## 注意事项

1. 数据库使用H2文件存储，数据会持久化到 `ai/data/` 目录
2. 首次启动会自动创建测试账号
3. 前端默认代理到后端 http://localhost:8080
4. 如果需要修改端口，修改 `application.properties` 和 `vite.config.js`

## 开发说明

### 添加新功能

1. 后端：在 `ai/src/main/java/org/example/ai/` 下添加Controller/Service/Repository
2. 前端：在 `frontend/src/views/` 下添加页面组件

### 代码规范

- Java代码遵循Google Java Style
- Vue代码使用Composition API
- 使用ESLint检查前端代码

## License

MIT License
