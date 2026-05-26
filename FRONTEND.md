# SmartQA 前端开发文档

## 项目概述

SmartQA 前端采用 Vue3 + Vite + Element Plus 构建，提供现代化的用户界面和流畅的交互体验。

## 技术架构

```
┌─────────────────────────────────────────────────────┐
│                    Vue 3 + Composition API           │
├─────────────────────────────────────────────────────┤
│  Element Plus UI    │    Pinia 状态管理    │  Vue Router  │
├─────────────────────────────────────────────────────┤
│                    Vite 构建工具                       │
├─────────────────────────────────────────────────────┤
│                    Axios HTTP 客户端                   │
└─────────────────────────────────────────────────────┘
```

## 核心功能

### 1. 用户认证
- ✅ 登录页面
- ✅ 注册功能
- ✅ Token 管理
- ✅ 路由守卫

### 2. AI 聊天
- ✅ 流式输出（SSE）
- ✅ Markdown 渲染
- ✅ 代码高亮
- ✅ 对话管理
- ✅ 多模型切换

### 3. 知识库管理
- ✅ 知识库列表
- ✅ 创建/编辑/删除
- 🚧 文档上传
- 🚧 RAG 查询

### 4. 提示词模板
- 🚧 模板列表
- 🚧 模板应用
- 🚧 变量替换

### 5. 系统设置
- 🚧 模型配置
- 🚧 个人设置
- 🚧 界面配置

## 页面路由

| 路径 | 页面 | 认证要求 |
|------|------|----------|
| `/login` | 登录/注册 | 否 |
| `/` | AI 聊天 | 是 |
| `/knowledge` | 知识库列表 | 是 |
| `/knowledge/:id` | 知识库详情 | 是 |
| `/templates` | 提示词模板 | 是 |
| `/settings` | 系统设置 | 是 |

## 状态管理

### User Store
```javascript
// 用户状态
{
  token: '',           // 认证 Token
  userInfo: null,      // 用户信息
  isAuthenticated: false  // 是否已认证
}
```

### Chat Store
```javascript
// 聊天状态
{
  conversations: [],      // 对话列表
  currentConversation: null,  // 当前对话
  messages: [],           // 消息列表
  loading: false          // 加载状态
}
```

## API 接口

### 认证接口
- `POST /api/auth/login` - 用户登录
- `POST /api/auth/register` - 用户注册
- `GET /api/auth/me` - 获取用户信息

### 聊天接口
- `POST /api/chat/send` - 发送消息（SSE）
- `GET /api/chat/conversations` - 获取对话列表
- `GET /api/chat/messages/{id}` - 获取消息历史
- `DELETE /api/chat/conversations/{id}` - 删除对话

### 知识库接口
- `GET /api/kb` - 获取知识库列表
- `POST /api/kb` - 创建知识库
- `PUT /api/kb/{id}` - 更新知识库
- `DELETE /api/kb/{id}` - 删除知识库
- `POST /api/kb/{id}/documents` - 上传文档
- `GET /api/kb/{id}/documents` - 获取文档列表

### 模板接口
- `GET /api/templates` - 获取模板列表
- `POST /api/templates` - 创建模板
- `PUT /api/templates/{id}` - 更新模板
- `DELETE /api/templates/{id}` - 删除模板
- `POST /api/templates/{id}/apply` - 应用模板

### 模型接口
- `GET /api/models` - 获取模型列表
- `POST /api/models` - 添加模型
- `PUT /api/models/{id}` - 更新模型
- `DELETE /api/models/{id}` - 删除模型
- `PUT /api/models/{id}/default` - 设置默认模型

## 组件结构

```
src/
├── components/           # 公共组件
│   ├── ChatMessage.vue  # 聊天消息组件
│   ├── FileUpload.vue   # 文件上传组件
│   └── ...
├── layouts/              # 布局组件
│   └── MainLayout.vue   # 主布局
├── views/                # 页面组件
│   ├── Login.vue        # 登录页
│   ├── Chat.vue         # 聊天页
│   ├── KnowledgeBase.vue # 知识库页
│   ├── Templates.vue    # 模板页
│   └── Settings.vue     # 设置页
└── App.vue              # 根组件
```

## 样式规范

### 颜色方案
- 主色: `#409eff` (Element Plus 默认蓝)
- 成功: `#67c23a`
- 警告: `#e6a23c`
- 危险: `#f56c6c`
- 信息: `#909399`

### 字体
- 主字体: `Helvetica Neue`, `PingFang SC`, `Microsoft YaHei`
- 代码字体: `Consolas`, `Monaco`, `monospace`

### 间距
- 页面边距: 20px
- 组件间距: 16px
- 内边距: 12px-16px

## 开发指南

### 添加新页面

1. 创建组件文件
```vue
<!-- src/views/NewPage.vue -->
<template>
  <div class="new-page">
    <!-- 内容 -->
  </div>
</template>

<script setup>
// 逻辑
</script>

<style lang="scss" scoped>
.new-page {
  // 样式
}
</style>
```

2. 添加路由配置
```javascript
// src/router/index.js
{
  path: '/new-page',
  name: 'NewPage',
  component: () => import('@/views/NewPage.vue'),
  meta: { requiresAuth: true }
}
```

3. 添加菜单项
```vue
<!-- src/layouts/MainLayout.vue -->
<el-menu-item index="/new-page">
  <el-icon><IconName /></el-icon>
  <template #title>新页面</template>
</el-menu-item>
```

### 添加新 Store

```javascript
// src/stores/newStore.js
import { defineStore } from 'pinia'
import { ref } from 'vue'
import request from '@/utils/request'

export const useNewStore = defineStore('new', () => {
  const data = ref(null)
  const loading = ref(false)

  async function fetchData() {
    loading.value = true
    try {
      const res = await request.get('/api/data')
      data.value = res.data
    } finally {
      loading.value = false
    }
  }

  return { data, loading, fetchData }
})
```

### 使用 SSE 流式输出

```javascript
function streamChat(message) {
  const eventSource = new EventSource(
    `/api/chat/send?message=${encodeURIComponent(message)}`
  )

  eventSource.onmessage = (event) => {
    if (event.data === '[DONE]') {
      eventSource.close()
      return
    }
    // 处理数据
    const data = JSON.parse(event.data)
    console.log(data.content)
  }

  eventSource.onerror = (error) => {
    eventSource.close()
    console.error(error)
  }
}
```

## 构建和部署

### 开发环境
```bash
npm run dev
# 访问 http://localhost:5173
```

### 生产构建
```bash
npm run build
# 输出到 dist/ 目录
```

### Docker 部署
```bash
docker build -t smartqa-frontend .
docker run -p 80:80 smartqa-frontend
```

## 性能优化

### 1. 代码分割
- 路由懒加载
- 组件异步导入

### 2. 资源优化
- 图片压缩
- 字体子集化
- CSS 提取

### 3. 缓存策略
- 静态资源缓存
- API 响应缓存

## 调试技巧

### 1. Vue Devtools
安装浏览器扩展，查看组件树和状态。

### 2. 网络请求
在浏览器开发者工具中查看 API 请求。

### 3. 控制台日志
```javascript
console.log('Debug:', data)
```

## 常见问题

### Q: 跨域问题？
**A:** 开发环境使用 Vite 代理，生产环境配置 Nginx 反向代理。

### Q: SSE 连接断开？
**A:** 检查网络连接，确保后端服务正常。

### Q: 样式不生效？
**A:** 检查 SCSS 语法，确保使用 `scoped` 避免样式污染。

## 后续计划

### 短期
- [ ] 完善知识库详情页
- [ ] 实现文档上传功能
- [ ] 添加提示词模板页面
- [ ] 完成系统设置页面

### 中期
- [ ] 添加暗黑主题
- [ ] 国际化支持
- [ ] 移动端适配
- [ ] 性能监控

### 长期
- [ ] PWA 支持
- [ ] 离线模式
- [ ] 多语言支持

---

**前端开发进行中...** 🚀