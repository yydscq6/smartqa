# Phase 3 API 文档

## 提示词模板管理

### 创建模板
```http
POST /api/templates
Authorization: {token}
Content-Type: application/json

{
  "name": "我的模板",
  "content": "请帮我{action}以下内容：\n\n{content}",
  "category": "general",
  "description": "自定义模板"
}
```

**响应示例：**
```json
{
  "code": 200,
  "message": "success",
  "data": {
    "id": 1,
    "name": "我的模板",
    "content": "请帮我{action}以下内容：\n\n{content}",
    "category": "general",
    "description": "自定义模板",
    "useCount": 0,
    "status": 1,
    "createdAt": "2026-05-22T15:30:00"
  }
}
```

### 更新模板
```http
PUT /api/templates/{id}
Authorization: {token}
Content-Type: application/json

{
  "name": "更新后的模板",
  "content": "新内容...",
  "category": "general"
}
```

### 查询模板列表
```http
GET /api/templates
GET /api/templates?category=code
Authorization: {token}
```

### 获取单个模板
```http
GET /api/templates/{id}
Authorization: {token}
```

### 删除模板
```http
DELETE /api/templates/{id}
Authorization: {token}
```

### 应用模板（替换变量）
```http
POST /api/templates/{id}/apply
Authorization: {token}
Content-Type: application/json

{
  "action": "翻译",
  "content": "Hello World"
}
```

**响应示例：**
```json
{
  "code": 200,
  "message": "success",
  "data": "请帮我翻译以下内容：\n\nHello World"
}
```

---

## 多模型管理

### 添加模型配置
```http
POST /api/models
Authorization: {token}
Content-Type: application/json

{
  "modelName": "gpt-4",
  "displayName": "GPT-4",
  "baseUrl": "https://api.openai.com/v1",
  "apiKey": "sk-xxx",
  "maxTokens": 8192,
  "temperature": 0.7,
  "isDefault": 0
}
```

### 更新模型配置
```http
PUT /api/models/{id}
Authorization: {token}
Content-Type: application/json

{
  "displayName": "GPT-4 Turbo",
  "maxTokens": 128000
}
```

### 查询模型列表
```http
GET /api/models
Authorization: {token}
```

**响应示例：**
```json
{
  "code": 200,
  "message": "success",
  "data": [
    {
      "id": 1,
      "modelName": "MiMo-v2.5-pro",
      "displayName": "MiMo v2.5 Pro",
      "baseUrl": "https://token-plan-cn.xiaomimimo.com/v1",
      "maxTokens": 4096,
      "temperature": 0.7,
      "isDefault": 1,
      "status": 1
    },
    {
      "id": 2,
      "modelName": "gpt-4",
      "displayName": "GPT-4",
      "baseUrl": "https://api.openai.com/v1",
      "maxTokens": 8192,
      "temperature": 0.7,
      "isDefault": 0,
      "status": 1
    }
  ]
}
```

### 获取单个模型
```http
GET /api/models/{id}
Authorization: {token}
```

### 删除模型配置
```http
DELETE /api/models/{id}
Authorization: {token}
```

### 设置默认模型
```http
PUT /api/models/{id}/default
Authorization: {token}
```

### 获取默认模型
```http
GET /api/models/default
Authorization: {token}
```

---

## 系统配置管理

### 设置配置项
```http
POST /api/config
Authorization: {token}
Content-Type: application/json

{
  "configKey": "chat.history_limit",
  "configValue": "50",
  "configType": "number",
  "description": "聊天历史记录上限",
  "configGroup": "chat"
}
```

### 获取配置项
```http
GET /api/config/{key}
Authorization: {token}
```

**响应示例：**
```json
{
  "code": 200,
  "message": "success",
  "data": {
    "id": 1,
    "configKey": "chat.history_limit",
    "configValue": "50",
    "configType": "number",
    "description": "聊天历史记录上限",
    "configGroup": "chat"
  }
}
```

### 查询配置列表
```http
GET /api/config
GET /api/config?group=chat
Authorization: {token}
```

### 删除配置项
```http
DELETE /api/config/{key}
Authorization: {token}
```

### 批量更新配置
```http
POST /api/config/batch
Authorization: {token}
Content-Type: application/json

{
  "chat.history_limit": "100",
  "chat.auto_save": "true",
  "ui.theme": "dark"
}
```

---

## 预置模板分类

### 通用 (general)
- 通用问答 - 适用于大多数问题
- 总结提炼 - 总结长文本内容
- 解释说明 - 解释复杂概念

### 翻译 (translate)
- 中英互译 - 中英文翻译
- 多语言翻译 - 多风格翻译
- 本地化适配 - 内容本地化

### 代码 (code)
- 代码生成 - 生成代码
- 代码解释 - 解释代码
- 代码重构 - 重构代码
- Bug 修复 - 修复代码错误
- 单元测试 - 生成单元测试

### 创意 (creative)
- 文案撰写 - 撰写各类文案
- 故事创作 - 创作故事
- 头脑风暴 - 创意头脑风暴
- Slogan 生成 - 生成品牌口号

### 分析 (analysis)
- 数据分析 - 数据分析
- 竞品分析 - 竞品分析
- SWOT 分析 - SWOT分析
- 风险评估 - 风险评估
- 用户反馈分析 - 用户反馈分析

---

## 配置项分组

### general - 通用配置
- `user.language` - 用户语言偏好
- `user.timezone` - 用户时区

### ai - AI 配置
- `ai.default_model` - 默认 AI 模型
- `ai.max_tokens` - 最大 token 数
- `ai.temperature` - 温度参数

### chat - 聊天配置
- `chat.history_limit` - 历史记录上限
- `chat.auto_save` - 自动保存
- `chat.show_timestamp` - 显示时间戳

### ui - 界面配置
- `ui.theme` - 主题 (light/dark)
- `ui.font_size` - 字体大小
- `ui.sidebar_collapsed` - 侧边栏折叠

---

## 使用示例

### 示例 1: 使用翻译模板

**1. 查询翻译类模板**
```http
GET /api/templates?category=translate
Authorization: {token}
```

**2. 应用模板**
```http
POST /api/templates/4/apply
Authorization: {token}
Content-Type: application/json

{
  "target_language": "英文",
  "content": "人工智能正在改变世界"
}
```

**响应：**
```json
{
  "code": 200,
  "data": "请将以下内容翻译成英文：\n\n人工智能正在改变世界\n\n要求：\n1. 翻译准确自然\n2. 保持原文风格\n3. 专业术语准确"
}
```

### 示例 2: 配置多模型切换

**1. 添加 DeepSeek 模型**
```http
POST /api/models
Authorization: {token}
Content-Type: application/json

{
  "modelName": "deepseek-chat",
  "displayName": "DeepSeek Chat",
  "baseUrl": "https://api.deepseek.com/v1",
  "apiKey": "your-api-key",
  "maxTokens": 4096,
  "temperature": 0.7
}
```

**2. 设置为默认模型**
```http
PUT /api/models/2/default
Authorization: {token}
```

### 示例 3: 批量配置

```http
POST /api/config/batch
Authorization: {token}
Content-Type: application/json

{
  "ai.default_model": "deepseek-chat",
  "chat.history_limit": "100",
  "ui.theme": "dark",
  "chat.auto_save": "true"
}
```

---

## 错误码

| 错误码 | 说明 |
|--------|------|
| 4001 | 模板不存在 |
| 4002 | 模板名称重复 |
| 5001 | 模型配置不存在 |
| 5002 | 模型名称重复 |

---

**Phase 3 API 文档** 📚