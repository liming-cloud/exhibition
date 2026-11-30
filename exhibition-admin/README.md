# 管理后台（exhibition-admin）

Vue 3 + TypeScript + Vite + Element Plus。底座为 [art-design-pro](https://github.com/Daymychen/art-design-pro)
v3.0.2（MIT，commit `d224dd4504e23cdf230b242a7f78eb089efdbee5`），已删去示例页面和用不到的依赖，只保留中文，
复制进仓库后自行维护，不跟随模板升级。

## 命令（Node 22 + pnpm 9）

```bash
pnpm install
pnpm dev          # http://localhost:3000/admin/ ，/api 代理到 http://127.0.0.1:8080（去掉 /api 前缀，与线上 nginx 一致）
pnpm build        # 正式构建，输出 dist/，部署在 /admin/
pnpm build:mock   # 原型构建：mock 数据、任意密码登录，部署在 GitHub Pages 的 /exhibition/admin/
pnpm icons        # 新增或更换图标后，重新生成离线图标 src/assets/icons/offline.json
```

`pnpm dev --mode mock` 可在本机直接看原型。

## 目录约定

- `src/router/modules/index.ts`：菜单与页面；编辑页 `isHide`，用 `activePath` 高亮所属列表
- `src/views/*`：页面。展会、资讯、补贴、案例用独立编辑页；轮播图、顾问用弹窗；报名用列表 + 详情抽屉
- `src/api/*`、`src/types/model/*`：接口与类型，请求工具 `src/utils/request.ts`（带令牌，401 回登录页）
- `src/components/business/*`：业务组件（编辑页框架、图片上传、国家选择、改密弹窗等）
- `src/mock/index.ts`：原型模式的接口模拟，数据与官网原型共用 `exhibition-webside/mock/data.ts`
