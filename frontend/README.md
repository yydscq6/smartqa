# SmartQA Frontend

SmartQA 前端项目 - 基于 Vue3 + Vite + Element Plus

## 技术栈

- **框架**: Vue 3.4+
- **构建工具**: Vite 5.2+
- **UI 组件库**: Element Plus 2.6+
- **状态管理**: Pinia 2.1+
- **路由**: Vue Router 4.3+
- **HTTP 客户端**: Axios 1.6+
- **Markdown 渲染**: Marked 12.0+
- **代码高亮**: Highlight.js 11.9+

## 功能特性

### ✅ 已实现
- 用户登录/注册
- AI 聊天（流式输出）
- 对话管理（新建、删除、切换）
- 知识库管理（CRUD）
- 响应式布局
- 代码高亮

### 🚧 开发中
- 知识库详情页
- 文档上传和管理
- 提示词模板管理
- 系统设置页面
- Markdown 渲染优化

## 快速开始

### 前置条件

- Node.js 18+
- npm 9+ 或 yarn 1.22+

### 安装依赖

```bash
cd frontend
npm install
```

### 开发环境

```bash
npm run dev
```

访问 http://localhost:5173

### 构建生产版本

```bash
npm run build
```

构建产物将输出到 `dist` 目录。

### 代码检查

```bash
npm run lint
```

## 项目结构

```
frontend/
├── public/
│   └── favicon.ico
├── src/
│   ├── assets/          # 静态资源
│   ├── components/      # 公共组件
│   ├── layouts/         # 布局组件
│   │   └── MainLayout.vue
│   ├── router/          # 路由配置
│   │   └── index.js
│   ├── stores/          # Pinia 状态管理
│   │   ├── user.js
│   │   └── chat.js
│   ├── styles/          # 全局样式
│   │   └── main.scss
│   ├── utils/           # 工具函数
│   │   └── request.js
│   ├── views/           # 页面组件
│   │   ├── Login.vue
│   │   ├── Chat.vue
│   │   ├── KnowledgeBase.vue
│   │   ├── Templates.vue
│   │   └── Settings.vue
│   ├── App.vue          # 根组件
│   └── main.js          # 入口文件
├── index.html           # HTML 模板
├── vite.config.js       # Vite 配置
├── package.json         # 项目配置
└── .eslintrc.cjs        # ESLint 配置
```

## 开发指南

### 添加新页面

1. 在 `src/views/` 创建组件
2. 在 `src/router/index.js` 添加路由
3. 如需认证，添加 `meta: { requiresAuth: true }`

### 添加新 API

1. 在 `src/utils/request.js` 中配置基础 URL
2. 在组件中使用 `request.get/post/put/delete`

### 状态管理

使用 Pinia 管理状态：

```javascript
// src/stores/example.js
import { defineStore } from 'pinia'
import { ref } from 'vue'

export const useExampleStore = defineStore('example', () => {
  const data = ref(null)
  
  async function fetchData() {
    // API call
  }
  
  return { data, fetchData }
})
```

## 代理配置

开发环境代理配置在 `vite.config.js`：

```javascript
server: {
  proxy: {
    '/api': {
      target: 'http://localhost:8080',
      changeOrigin: true
    }
  }
}
```

## 部署

### 方式 1: 静态部署

```bash
npm run build
# 将 dist 目录部署到 Nginx 或其他 Web 服务器
```

### 方式 2: Docker 部署

```dockerfile
FROM node:18-alpine as builder
WORKDIR /app
COPY package*.json ./
RUN npm ci
COPY . .
RUN npm run build

FROM nginx:alpine
COPY --from=builder /app/dist /usr/share/nginx/html
COPY nginx.conf /etc/nginx/conf.d/default.conf
```

### Nginx 配置示例

```nginx
server {
    listen 80;
    server_name your-domain.com;
    root /usr/share/nginx/html;
    index index.html;

    location / {
        try_files $uri $uri/ /index.html;
    }

    location /api {
        proxy_pass http://localhost:8080;
        proxy_set_header Host $host;
        proxy_set_header X-Real-IP $remote_addr;
    }
}
```

## 常见问题

### Q: 开发环境 API 请求失败？

**A:** 确保后端服务已启动，并检查 `vite.config.js` 中的代理配置。

### Q: 如何修改端口？

**A:** 在 `vite.config.js` 中修改：

```javascript
server: {
  port: 3000  // 修改为其他端口
}
```

### Q: 如何添加新的 UI 组件？

**A:** Element Plus 支持按需导入，已在 `vite.config.js` 配置自动导入。

## 代码规范

- 使用 Vue 3 Composition API
- 组件使用 `<script setup>` 语法
- 样式使用 SCSS
- 遵循 ESLint 规则

## 相关链接

- [Vue 3 文档](https://vuejs.org/)
- [Element Plus 文档](https://element-plus.org/)
- [Vite 文档](https://vitejs.dev/)
- [Pinia 文档](https://pinia.vuejs.org/)

## 许可证

MIT License