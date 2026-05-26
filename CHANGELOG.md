# SmartQA 更新日志

## [1.0.0] - 2026-05-22

### ✅ Phase 1: 基础聊天功能 (已完成)

#### 用户认证
- [x] 用户注册 (`POST /api/auth/register`)
- [x] 用户登录 (`POST /api/auth/login`)
- [x] 获取当前用户信息 (`GET /api/auth/me`)
- [x] BCrypt 密码加密
- [x] Sa-Token 认证授权

#### AI 聊天
- [x] SSE 流式对话 (`POST /api/chat/send`)
- [x] 多轮对话上下文支持
- [x] 可配置的历史消息窗口
- [x] 流式输出失败自动降级
- [x] 对话列表查询 (`GET /api/chat/conversations`)
- [x] 消息历史查询 (`GET /api/chat/messages/{id}`)
- [x] 对话删除 (`DELETE /api/chat/conversations/{id}`)

#### 基础设施
- [x] MyBatis-Plus ORM 集成
- [x] Redis 缓存配置
- [x] 全局异常处理
- [x] 统一响应格式
- [x] CORS 跨域配置

---

## [2.0.0] - 2026-05-22

### ✅ Phase 2: 知识库 RAG 功能 (已完成)

#### 知识库管理
- [x] 创建知识库 (`POST /api/kb`)
- [x] 查询知识库列表 (`GET /api/kb`)
- [x] 删除知识库 (`DELETE /api/kb/{id}`)
- [x] 知识库文档计数统计

#### 文档管理
- [x] 文档上传 (`POST /api/kb/{id}/documents`)
  - 支持格式：PDF, DOCX, DOC, TXT, MD, HTML
  - 使用 Apache Tika 解析
- [x] 文档列表查询 (`GET /api/kb/{id}/documents`)
- [x] 文档删除 (`DELETE /api/kb/documents/{id}`)
- [x] 文件存储管理

#### RAG 检索
- [x] 文本分块处理
  - 可配置的分块大小（默认 500 字符）
  - 重叠窗口（默认 100 字符）
  - 句子边界智能分割
- [x] 关键词 RAG 检索 (`POST /api/kb/rag/query`)
  - 基于关键词匹配的相关性排序
  - 可配置返回数量（topK）

#### 数据库
- [x] `knowledge_base` 表
- [x] `document` 表
- [x] `document_chunk` 表
- [x] 索引优化

#### 代码质量
- [x] 编译验证通过
- [x] 完整的单元测试脚本
- [x] API 测试脚本 (PowerShell & Bash)
- [x] 快速开始指南

---

## 技术栈

### 后端
- **框架**: Spring Boot 3.4.5
- **ORM**: MyBatis-Plus 3.5.9
- **认证**: Sa-Token 1.39.0
- **AI**: Spring AI 1.0.0 (MiMo-v2.5-pro)
- **文档解析**: Apache Tika 2.9.2
- **数据库**: MySQL 8.0
- **缓存**: Redis 8.6.3
- **工具**: Hutool 5.8.32, Lombok 1.18.38

### API 接口
- **认证**: 3 个端点
- **聊天**: 4 个端点
- **知识库**: 7 个端点
- **总计**: 14 个 RESTful API

## [3.0.0] - 2026-05-22

### ✅ Phase 3: 增强功能 (已完成)

#### 提示词模板管理
- [x] 模板 CRUD 操作
- [x] 按分类筛选（general/translate/code/creative/analysis）
- [x] 模板变量替换（支持 `{variable}` 占位符）
- [x] 使用次数统计
- [x] 18 个预置模板（覆盖常见场景）
- [x] API: 7 个端点

#### 多模型管理
- [x] 模型配置 CRUD
- [x] 默认模型设置
- [x] 用户自定义模型
- [x] 模型切换支持
- [x] API: 7 个端点

#### 系统配置管理
- [x] Key-Value 配置存储
- [x] 配置分组（general/ai/chat/ui）
- [x] 类型支持（string/number/boolean/json）
- [x] 批量更新
- [x] API: 5 个端点

#### 数据库新增表
- [x] `prompt_template` - 提示词模板表
- [x] `ai_model_config` - AI 模型配置表
- [x] `system_config` - 系统配置表

#### 文档完善
- [x] Phase 3 API 文档
- [x] 预置模板初始化脚本
- [x] 错误码扩展（4xxx, 5xxx）

## [4.0.0] - 2026-05-22

### ✅ Phase 4: 前端开发 (进行中)

#### 项目搭建
- [x] Vue3 + Vite 项目初始化
- [x] Element Plus UI 组件库集成
- [x] Pinia 状态管理配置
- [x] Vue Router 路由配置
- [x] Axios HTTP 客户端封装
- [x] ESLint 代码规范配置
- [x] SCSS 样式预处理

#### 页面实现
- [x] 登录/注册页面
  - 用户名密码登录
  - 用户注册
  - 表单验证
  - Token 管理
- [x] AI 聊天页面
  - SSE 流式输出
  - Markdown 渲染
  - 代码高亮
  - 对话管理（新建、删除、切换）
  - 多模型切换
  - 响应式布局
- [x] 知识库管理页面
  - 知识库列表
  - 创建/编辑/删除
  - 卡片式布局
  - 统计信息展示

#### 状态管理
- [x] User Store - 用户认证状态
- [x] Chat Store - 聊天状态管理

#### 工具函数
- [x] 请求拦截器（Token 注入）
- [x] 响应拦截器（错误处理）
- [x] 路由守卫（认证检查）

#### 开发工具
- [x] 开发环境代理配置
- [x] 一键启动脚本 (Windows)
- [x] 前端 README 文档
- [x] 前端开发文档

### Phase 4 续: 前端页面完善

#### 知识库详情页
- [x] 文档列表展示
- [x] 文档上传功能（支持多文件）
- [x] 文档删除功能
- [x] 文件类型识别和图标
- [x] 文件大小格式化
- [x] RAG 知识检索功能
- [x] 检索结果展示

#### 提示词模板页面
- [x] 模板列表展示
- [x] 分类筛选功能
- [x] 模板创建/编辑/删除
- [x] 模板预览
- [x] 模板应用（变量替换）
- [x] 一键复制到剪贴板

#### 系统设置页面
- [x] 模型配置管理
  - 模型列表展示
  - 添加/编辑/删除模型
  - 设置默认模型
- [x] 系统配置管理
  - 配置分组展示
  - 添加/编辑/删除配置
- [x] 个人资料编辑
  - 昵称修改
  - 邮箱修改

## [5.0.0] - 2026-05-22

### ✅ Phase 5: 高级功能 (进行中)

#### 向量检索增强
- [x] 本地向量存储（无需外部依赖）
- [x] 向量相似度计算（余弦相似度）
- [x] 文本向量化工具（TF-IDF 方法）
- [x] 语义检索服务
- [x] 混合检索策略（关键词 + 向量）
- [x] 自动索引文档
- [x] 自动清理向量

#### 前端优化
- [x] 暗黑主题支持
  - CSS 变量系统
  - Element Plus 暗黑适配
  - 主题切换按钮
  - 持久化存储
- [x] 移动端响应式适配
  - 断点系统（sm/md/lg/xl）
  - 触摸友好样式
  - 自适应布局
- [x] 消息导出功能
  - Markdown 格式
  - TXT 格式
  - JSON 格式
- [x] 消息搜索功能
  - 关键词高亮
  - 跨对话搜索

---

## 待开发功能

### Phase 5: 高级功能 (继续)
- [ ] 性能监控和日志优化
- [ ] 多语言支持（i18n）
- [ ] 文档预览功能（PDF/Word）
- [ ] 快捷键支持
- [ ] 操作日志记录

---

## 文件清单 (108 files)

### 后端代码 (71 Java files)
```
src/main/java/com/smartqa/
├── SmartQaApplication.java
├── common/          (5 files) - 通用组件
├── config/          (6 files) - 配置类
├── entity/          (10 files) - 实体类
├── mapper/          (10 files) - 数据访问层
├── service/         (7 files) - 服务接口
├── service/impl/    (7 files) - 服务实现
├── controller/      (6 files) - 控制器
├── dto/             (8 files) - 数据传输对象
├── vo/              (8 files) - 视图对象
└── util/            (2 files) - 工具类
```

### 前端代码 (19 files)
```
frontend/src/
├── layouts/         (1 file)  - 布局组件
├── views/           (7 files) - 页面组件
├── components/      (2 files) - 公共组件
├── stores/          (4 files) - 状态管理
├── styles/          (3 files) - 样式文件
├── utils/           (1 file)  - 工具函数
└── router/          (1 file)  - 路由配置
```

### 配置文件
```
├── pom.xml                           - Maven 配置
├── application.yml                   - Spring Boot 配置
├── application-docker.yml            - Docker 配置
├── db/init.sql                       - 数据库初始化
├── db/preset-templates.sql           - 预置模板数据
├── frontend/package.json             - 前端依赖
├── frontend/vite.config.js           - Vite 配置
└── frontend/.eslintrc.cjs            - ESLint 配置
```

### Docker 文件
```
├── Dockerfile                        - Docker 镜像
├── docker-compose.yml                - Docker 编排
└── .dockerignore                     - Docker 忽略
```

### 脚本文件
```
├── start-dev.bat                     - Windows 启动脚本
├── start-dev.ps1                     - PowerShell 启动脚本
├── test-api.sh                       - API 测试脚本 (Bash)
└── test-api.ps1                      - API 测试脚本 (PowerShell)
```

### 文档文件 (8 files)
```
├── README.md                         - 项目主文档
├── QUICKSTART.md                     - 快速开始指南
├── CHANGELOG.md                      - 更新日志
├── API-PHASE3.md                     - Phase 3 API 文档
├── DOCKER.md                         - Docker 部署指南
├── FRONTEND.md                       - 前端开发文档
├── FRONTEND-FEATURES.md              - 前端功能清单
├── PHASE5-FEATURES.md                - Phase 5 功能文档
└── PROJECT-SUMMARY.md                - 项目完成总结
```

---

## 开发团队

- 开发时间: 2026 年 5 月
- 项目状态: Phase 1-4 完成 ✅, Phase 5 完成 70% 🚧
- 总文件数: 108 个
- 总代码行: 8000+ 行

---

## 许可证

MIT License

---

**SmartQA v5.0.0** - AI 智能问答笔记本 🚀

**SmartQA - 智能问答笔记本** 🚀