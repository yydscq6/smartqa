# SmartQA 快速开始指南

## 前置条件

确保以下服务已启动：
- ✅ MySQL 8.0 (localhost:3306)
- ✅ Redis (localhost:6379)

## 步骤 1: 初始化数据库

打开 MySQL 客户端，执行初始化脚本：

```bash
mysql -u root -p2603861 < src/main/resources/db/init.sql
```

或者在 IDEA 数据库工具中运行 `init.sql` 文件。

## 步骤 2: 启动项目

### 方式 A: 使用 Maven 命令行

```powershell
cd D:\develop\projects\smartqa
$env:JAVA_HOME="D:\develop\jdk-21"
D:\develop\maven\bin\mvn.cmd spring-boot:run
```

### 方式 B: 使用 IDEA

1. 打开 IDEA
2. 导入项目 `D:\develop\projects\smartqa`
3. 运行 `SmartQaApplication.java`

## 步骤 3: 验证服务

服务启动后，访问：http://localhost:8080/api

## 步骤 4: 测试 API

### PowerShell 测试脚本

```powershell
cd D:\develop\projects\smartqa
.\test-api.ps1
```

### 手动测试

#### 1. 注册用户
```bash
curl -X POST http://localhost:8080/api/auth/register \
  -H "Content-Type: application/json" \
  -d '{"username":"testuser","password":"123456","nickname":"Test"}'
```

#### 2. 登录获取 Token
```bash
curl -X POST http://localhost:8080/api/auth/login \
  -H "Content-Type: application/json" \
  -d '{"username":"testuser","password":"123456"}'
```

#### 3. 创建知识库
```bash
curl -X POST http://localhost:8080/api/kb \
  -H "Content-Type: application/json" \
  -H "Authorization: YOUR_TOKEN" \
  -d '{"name":"My KB","description":"My knowledge base"}'
```

#### 4. 上传文档
```bash
curl -X POST http://localhost:8080/api/kb/1/documents \
  -H "Authorization: YOUR_TOKEN" \
  -F "file=@your_document.pdf"
```

#### 5. RAG 查询
```bash
curl -X POST http://localhost:8080/api/kb/rag/query \
  -H "Content-Type: application/json" \
  -H "Authorization: YOUR_TOKEN" \
  -d '{"kbId":1,"question":"Your question here","topK":5}'
```

#### 6. AI 聊天
```bash
curl -X POST http://localhost:8080/api/chat/send \
  -H "Content-Type: application/json" \
  -H "Authorization: YOUR_TOKEN" \
  -d '{"message":"Hello!"}'
```

## API 文档

详细的 API 文档请参考 [README.md](README.md) 中的 API Endpoints 部分。

## 常见问题

### Q: 启动时报错 ClassNotFoundException
**A:** 使用命令行启动，而不是 IDEA 的 Run 按钮：
```powershell
$env:JAVA_HOME="D:\develop\jdk-21"
D:\develop\maven\bin\mvn.cmd spring-boot:run
```

### Q: Redis 连接失败
**A:** 确保 Redis 已启动：
```powershell
D:\develop\redis\redis-server.exe
```

### Q: AI 聊天返回 500 错误
**A:** 检查 `application.yml` 中的 AI 模型配置：
```yaml
spring:
  ai:
    openai:
      api-key: tp-czlqvr616iurfuk3ok64hua60fxp5p8r1ujbtbisfy9bucm2
      base-url: https://token-plan-cn.xiaomimimo.com/v1
      chat:
        options:
          model: MiMo-v2.5-pro
```

## 下一步

- ✅ Phase 1 & 2 已完成
- 🚀 Phase 3: 增强功能（提示模板、多模型切换、Docker 部署）
- 🎨 Phase 4: Vue3 前端开发

## 技术支持

如有问题，请查看日志或提交 Issue。

---

**祝你使用愉快！** 🎉