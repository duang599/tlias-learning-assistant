# tlias 智能学习辅助系统 Vue 前端

这是原生 HTML/JS 前端迁移到 Vue 3 后的版本，后端保持使用 `web-ai-project02`。

## 技术栈

- Vue 3
- Vue Router
- Pinia
- Vite
- 原生 Fetch，无额外 UI 或图表依赖

## 本地运行

后端先在 `http://localhost:8080` 启动，然后运行：

```sh
npm install
npm run dev
```

打开 `http://127.0.0.1:5173`。

Vite 会将 `/api/**` 代理到 `http://localhost:8080/**`，因此不需要修改后端 CORS。生产部署时也需要在 Nginx 或其它网关中配置同样的反向代理。

如需直连其它后端地址，可设置：

```sh
VITE_API_BASE_URL=http://localhost:8080
```

直连模式要求后端开启 CORS，一般建议继续使用 `/api` 代理。

## 构建与检查

```sh
npm run lint
npm run build
npm run preview
```

## 页面

- 登录、退出登录、JWT 自动携带
- 首页数据概览
- 部门管理
- 员工管理（分页、筛选、头像上传、工作经历、批量删除）
- 班级管理
- 学员管理（分页、筛选、违纪登记、批量删除）
- 员工信息统计
- 学员信息统计
- 修改密码页面

## 后端约定

- 除登录外，所有接口都通过 `Authorization: Bearer <token>` 携带 JWT。
- 后端统一返回 `{ code, msg, data }`，前端会在请求层自动拆包。
- 学员违纪登记需要后端学员更新 SQL 支持 `violation_count` 和 `violation_score`。当前 `web-ai-project02` 的更新 SQL 尚未包含这两个字段。
- 原系统修改密码页只做了前端校验，后端没有修改密码接口；Vue 版保留了原来的页面行为。
