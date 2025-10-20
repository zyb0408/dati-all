# Vue 3 + Vite

This template should help get you started developing with Vue 3 in Vite. The template uses Vue 3 `<script setup>` SFCs, check out the [script setup docs](https://v3.vuejs.org/api/sfc-script-setup.html#sfc-script-setup) to learn more.

Learn more about IDE Support for Vue in the [Vue Docs Scaling up Guide](https://vuejs.org/guide/scaling-up/tooling.html#ide-support).

## 部署说明

### 开发环境
```bash
npm run dev
```

### 生产环境构建
```bash
npm run build
```

### 环境变量配置
1. 复制 `.env.example` 文件为 `.env` 并根据实际情况修改配置
2. 生产环境将使用 `.env.production` 文件中的配置
3. 默认API地址为 `http://localhost:8082/api`，可通过 `VITE_API_BASE_URL` 变量修改

### 部署步骤
1. 修改后端配置文件，确保允许前端域名访问（CORS配置）
2. 构建前端项目：`npm run build`
3. 将 `dist` 目录中的文件部署到Web服务器（如Nginx）
4. 配置Nginx代理API请求到后端服务

### Nginx配置示例
```nginx
server {
    listen 80;
    server_name your-domain.com;
    
    # 前端静态文件
    location / {
        root /path/to/dist;
        try_files $uri $uri/ /index.html;
    }
    
    # 后端API代理
    location /api/ {
        proxy_pass http://localhost:8082/;
        proxy_set_header Host $host;
        proxy_set_header X-Real-IP $remote_addr;
        proxy_set_header X-Forwarded-For $proxy_add_x_forwarded_for;
    }
}
```