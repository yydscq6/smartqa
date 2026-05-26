# SmartQA - AI 智能问答笔记本

<div align="center">

🤖 **基于 Spring Boot 3 + Vue 3 的 AI 智能问答系统**

支持多轮对话 · 知识库 RAG · 文档管理 · 多模型切换

[![Java](https://img.shields.io/badge/Java-21-orange)](https://jdk.java.net/)
[![Spring Boot](https://img.shields.io/badge/Spring%20Boot-3.4.5-green)](https://spring.io/)
[![Vue](https://img.shields.io/badge/Vue-3.4-brightgreen)](https://vuejs.org/)
[![License](https://img.shields.io/badge/License-MIT-blue)](#)

</div>

---

## 📖 项目简介

SmartQA 是一个功能完整的 AI 智能问答笔记本系统，采用前后端分离架构，支持 AI 流式对话、知识库管理、RAG 检索增强生成、多模型切换等核心功能。

### ✨ 核心特性

| 特性 | 说明 |
|------|------|
| 🗣️ AI 流式对话 | 基于 SSE 实时流式输出，支持多轮上下文对话 |
| 📚 知识库 RAG | 文档上传 → 自动分块 → 向量/关键词混合检索 |
| 📄 文档管理 | 支持 PDF、Word、TXT、Markdown 等格式解析与预览 |
| 🤖 多模型切换 | 用户自定义 AI 模型配置，支持默认模型设置 |
| 🎨 提示词模板 | 18 个内置模板 + 自定义模板，支持变量替换 |
| 🌙 暗黑主题 | 一键切换亮色/暗色主题 |
| 📱 响应式设计 | 适配桌面端和移动端 |
| 🌐 多语言支持 | 中文 / English 双语切换 |
| ⌨️ 键盘快捷键 | Ctrl+N 新建、Ctrl+K 搜索、Ctrl+/ 帮助等 |

---

## 🏗️ 技术栈

### 后端

| 技术 | 版本 | 用途 |
|------|------|------|
| Spring Boot | 3.4.5 | Web 框架 |
| MyBatis-Plus | 3.5.9 | ORM 持久层 |
| Sa-Token | 1.39.0 | 认证授权 |
| Spring AI | 1.0.0 | AI 模型集成 |
| Apache Tika | 2.9.2 | 文档解析 |
| Redis | 8.x | 缓存 & 会话 |
| MySQL | 8.0 | 数据存储 |
| Lombok | 1.18.38 | 代码简化 |

### 前端

| 技术 | 版本 | 用途 |
|------|------|------|
| Vue 3 | 3.4+ | 前端框架 |
| Vite | 5.2+ | 构建工具 |
| Element Plus | 2.6+ | UI 组件库 |
| Pinia | 2.1+ | 状态管理 |
| Vue Router | 4.3+ | 路由管理 |
| Vue I18n | 9.14+ | 国际化 |
| Marked + Highlight.js | - | Markdown 渲染 & 代码高亮 |
| PDF.js | 4.0+ | PDF 文档预览 |

---

## 📁 项目结构

```
smartqa/
├── src/main/java/com/smartqa/
│   ├── SmartQaApplication.java           # 启动类
│   ├── common/                           # 公共模块
│   │   ├── BaseEntity.java               # 基础实体
│   │   ├── BusinessException.java        # 业务异常
│   │   ├── ErrorCode.java                # 错误码枚举
│   │   ├── GlobalExceptionHandler.java   # 全局异常处理
│   │   └── Result.java                   # 统一响应封装
│   ├── config/                           # 配置类
│   │   ├── ChatConfig.java               # AI 对话配置
│   │   ├── MybatisPlusConfig.java        # MyBatis-Plus 配置
│   │   ├── RedisConfig.java              # Redis 配置
│   │   ├── SaTokenConfig.java            # 认证拦截配置
│   │   └── WebConfig.java                # CORS 跨域配置
│   ├── entity/                           # 实体类
│   ├── mapper/                           # 数据访问层
│   ├── service/                          # 业务逻辑层
│   ├── controller/                       # 控制器层
│   ├── dto/                              # 数据传输对象
│   ├── vo/                               # 视图对象
│   └── util/                             # 工具类
│
├── src/main/resources/
│   ├── application.yml                   # 应用配置
│   └── db/init.sql                       # 数据库初始化脚本
│
├── frontend/                             # Vue 3 前端
│   └── src/
│       ├── i18n/                         # 国际化 (中文/English)
│       ├── composables/                  # 组合式函数 (键盘快捷键)
│       ├── components/                   # 公共组件
│       ├── stores/                       # Pinia 状态管理
│       ├── views/                        # 页面视图
│       ├── layouts/                      # 布局组件
│       ├── styles/                       # 样式文件
│       └── utils/                        # 工具函数
│
├── Dockerfile                            # Docker 镜像构建
├── docker-compose.yml                    # Docker Compose 编排
├── pom.xml                               # Maven 依赖配置
└── README.md                             # 项目说明文档
```

---

## 🗄️ 数据库设计

共 **10 张表**，覆盖用户、对话、知识库、向量搜索等核心业务：

```sql
-- 用户表
user              (id, username, password, nickname, email, avatar, role, status)

-- 对话 & 消息
conversation      (id, user_id, title, model_name, kb_id)
message           (id, conversation_id, role, content, token_count)

-- 知识库 & 文档
knowledge_base    (id, user_id, name, description, doc_count, status)
document          (id, kb_id, file_name, file_type, file_size, file_path, content, chunk_count, status)
document_chunk    (id, doc_id, kb_id, chunk_index, content, char_length)

-- 提示词模板
prompt_template   (id, user_id, name, content, category, description, use_count, status)

-- AI 模型配置
ai_model_config   (id, user_id, model_name, display_name, base_url, api_key, max_tokens, temperature, is_default)

-- 系统配置
system_config     (id, user_id, config_key, config_value, config_type, description, config_group)

-- 向量索引
chunk_vector      (id, chunk_id, doc_id, kb_id, vector_data, dimensions)
```

---

## 🔌 API 接口

### 认证接口
| 方法 | 路径 | 说明 | 鉴权 |
|------|------|------|------|
| POST | `/api/auth/register` | 用户注册 | ❌ |
| POST | `/api/auth/login` | 用户登录 | ❌ |
| GET | `/api/auth/me` | 获取当前用户 | ✅ |

### 对话接口
| 方法 | 路径 | 说明 | 鉴权 |
|------|------|------|------|
| POST | `/api/chat/send` | 发送消息 (SSE 流式) | ✅ |
| GET | `/api/chat/conversations` | 获取对话列表 | ✅ |
| GET | `/api/chat/messages/{id}` | 获取消息历史 | ✅ |
| DELETE | `/api/chat/conversations/{id}` | 删除对话 | ✅ |

### 知识库接口
| 方法 | 路径 | 说明 | 鉴权 |
|------|------|------|------|
| POST | `/api/kb` | 创建知识库 | ✅ |
| GET | `/api/kb` | 知识库列表 | ✅ |
| DELETE | `/api/kb/{id}` | 删除知识库 | ✅ |
| POST | `/api/kb/{id}/documents` | 上传文档 | ✅ |
| GET | `/api/kb/{id}/documents` | 文档列表 | ✅ |
| GET | `/api/kb/documents/{id}/content` | 文档内容预览 | ✅ |
| DELETE | `/api/kb/documents/{id}` | 删除文档 | ✅ |
| POST | `/api/kb/rag/query` | RAG 检索查询 | ✅ |

### 模型配置 & 提示词 & 系统配置
| 方法 | 路径 | 说明 |
|------|------|------|
| CRUD | `/api/models/*` | AI 模型配置管理 |
| CRUD | `/api/templates/*` | 提示词模板管理 |
| CRUD | `/api/config/*` | 系统配置管理 |

---

## ⌨️ 键盘快捷键

| 快捷键 | 功能 |
|--------|------|
| `Ctrl + N` | 新建对话 |
| `Ctrl + Enter` | 发送消息 |
| `Ctrl + Shift + D` | 切换暗黑模式 |
| `Ctrl + K` | 搜索消息 |
| `Ctrl + B` | 切换侧边栏 |
| `Ctrl + I` | 聚焦输入框 |
| `Ctrl + /` | 显示快捷键帮助 |

---

## 🚀 快速开始

### 环境要求

| 工具 | 版本 |
|------|------|
| JDK | 21+ |
| Maven | 3.9+ |
| MySQL | 8.0+ |
| Redis | 8.x+ |
| Node.js | 18+ (前端开发) |

### 1. 初始化数据库

```bash
mysql -u root -p < src/main/resources/db/init.sql
```

### 2. 配置 AI 模型

编辑 `src/main/resources/application.yml`：

```yaml
spring:
  ai:
    openai:
      api-key: your-api-key
      base-url: https://your-api-url/v1
      model: your-model-name

smartqa:
  ai:
    max-history-messages: 20
    system-prompt: "You are SmartQA, an AI assistant..."
```

### 3. 启动后端

```bash
export JAVA_HOME=/path/to/jdk-21
mvn clean compile
mvn spring-boot:run
```

### 4. 启动前端

```bash
cd frontend
npm install
npm run dev
```

### 5. Docker 部署（可选）

```bash
docker-compose up -d
docker-compose logs -f
```

---

## 📊 项目统计

| 指标 | 数量 |
|------|------|
| 📁 项目文件数 | 112 |
| ☕ Java 文件 (后端) | 71 |
| 🎨 Vue/JS 文件 (前端) | 22 |
| 🔌 API 接口数 | 34 |
| 🗄️ 数据库表 | 10 |
| 📝 代码行数 | 9000+ |

---

## 📋 开发进度

| 阶段 | 状态 | 功能 |
|------|------|------|
| Phase 1: 基础对话 | ✅ 100% | 用户认证、AI 对话、SSE 流式输出 |
| Phase 2: 知识库 RAG | ✅ 100% | 知识库 CRUD、文档上传、RAG 检索 |
| Phase 3: 功能增强 | ✅ 100% | 提示词模板、多模型、系统配置、Docker |
| Phase 4: 前端开发 | ✅ 100% | Vue3 + Element Plus 完整 UI |
| Phase 5: 高级特性 | ✅ 100% | 向量搜索、暗黑主题、响应式、i18n、文档预览、快捷键 |

---

## ⚠️ 已知问题

1. **AI 对话返回 500 错误** - 已添加流式回退机制
2. **Redis 需要手动启动** - 重启后需手动运行 redis-server

---

## 📄 License

MIT License

---

<div align="center">

**如果这个项目对你有帮助，请给一个 ⭐ Star 支持一下！**

</div>
