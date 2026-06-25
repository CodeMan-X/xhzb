# CLAUDE.md

This file provides guidance to Claude Code (claude.ai/code) when working with code in this repository.

## Project Overview

RuoYi-Vue3 is the frontend for **RuoYi v3.9.2**, a Java rapid-development framework. It connects to a Spring Boot backend ([RuoYi-Vue](https://gitee.com/y_project/RuoYi-Vue)). The app is an enterprise admin management system with user/role/menu/permission management, code generation, job scheduling, monitoring, and more.

**Stack:** Vue 3, Element Plus, Vite, Pinia, Vue Router 4, SCSS.

## Commands

```bash
yarn dev              # Start dev server (port 80, proxies /dev-api to localhost:8080)
yarn build:prod       # Production build
yarn build:stage      # Staging build
yarn preview          # Preview production build
```

## Environment Conventions

Three env files (`.env.development`, `.env.production`, `.env.staging`) control:

| Variable | Purpose |
|---|---|
| `VITE_APP_TITLE` | Page title shown in browser tab |
| `VITE_APP_ENV` | `development` / `production` / `staging` |
| `VITE_APP_BASE_API` | API URL prefix (`/dev-api`, `/prod-api`, `/stage-api`) |
| `VITE_BUILD_COMPRESS` | Set to `gzip` in prod/staging to enable compression |

The Vite dev server proxies `/dev-api` to `http://localhost:8080` (configure in `vite.config.js:50`).

## Architecture

### Auto-imports

`unplugin-auto-import` (`vite/plugins/auto-import.js`) globally auto-imports `vue`, `vue-router`, `pinia` APIs, and `useDict` / `selectDictLabel` from `@/utils`. No need to manually import `ref`, `computed`, `watch`, `defineStore`, `useRouter`, `useRoute`, etc.

### Permission & Routing

The routing system is **backend-driven**:

1. Public routes are defined in `src/router/index.js` (`constantRoutes` — login, register, 404, index, lock, profile).
2. On login, `src/permission.js` (route guard) calls `userStore.getInfo()` to fetch user roles/permissions, then `permissionStore.generateRoutes()`.
3. `generateRoutes()` calls `GET /getRouters` — the backend returns a route tree. Routes map to view files by component name string (e.g. `"system/user/index"` resolves to `src/views/system/user/index.vue` via `import.meta.glob`).
4. Dynamic type routes defined in `dynamicRoutes` array in `router/index.js` are filtered by user permissions, then registered via `router.addRoute()`.
5. Permission checks at the view/component level use `$auth.hasPermi()` / `$auth.hasRole()` (plugin in `src/plugins/auth.js`) or `v-hasPermi` / `v-hasRole` directives.

**Key files:**
- `src/permission.js` — route guard: token check, user info fetch, dynamic route generation, lock screen handling
- `src/store/modules/permission.js` — dynamic route loading, component resolution from backend strings
- `src/router/index.js` — constantRoutes + dynamicRoutes definitions
- `src/plugins/auth.js` — permission/role check utility (mounted as `$auth`)

### State Management (Pinia)

| Store module | Purpose |
|---|---|
| `user` | Token, user info, roles, permissions; login/logout/getInfo actions |
| `permission` | Dynamic routes loaded from backend; sidebar/topbar route arrays |
| `settings` | Theme color, dark mode toggle, layout settings (navbar type, tagsView, fixed header, sidebar logo) |
| `app` | Sidebar state (open/closed), device type (desktop/mobile) |
| `tagsView` | Opened page tabs, caching state |
| `lock` | Screen lock state |
| `dict` | Dictionary data cache |

### API Layer

All API calls go through the shared axios instance at `src/utils/request.js`, which provides:
- **Base URL:** `<VITE_APP_BASE_API>` from env
- **Auth header:** `Authorization: Bearer <token>` (unless `isToken: false` in request config)
- **Repeat-submit prevention:** session-based duplicate detection on POST/PUT (skip with `repeatSubmit: false`)
- **Response handling:** Unified code-based error handling (401 → relogin dialog; 500 → error message; 601 → warning)
- **GET param serialization:** GET params are serialized via `tansParams()` and appended to the URL

API modules are organized by domain in `src/api/`:
- `src/api/login.js` — login, logout, getInfo, captcha
- `src/api/menu.js` — `getRouters()` for dynamic route loading
- `src/api/system/` — user, role, menu, dept, post, dict, notice, config CRUD
- `src/api/monitor/` — server, cache, job, operlog, logininfor, online
- `src/api/tool/gen.js` — code generator
- `src/api/nursing/` — custom nursing business module (being added)

**Pattern for new API modules:**
```js
import request from '@/utils/request'

export function listXxx(query) {
  return request({ url: '/xxx/list', method: 'get', params: query })
}
export function addXxx(data) {
  return request({ url: '/xxx', method: 'post', data })
}
```

### Views & CRUD Pattern

Standard CRUD pages follow a consistent pattern established by RuoYi's code generator:
- **Template:** A search form (`el-form` with `v-show="showSearch"`), action buttons row (`el-row` + `RightToolbar`), and a data table (`el-table`) with `Pagination`
- **Components:** `RightToolbar` (columns toggle + search toggle), `Pagination` (pagination wrapper)
- **Global components** (registered in `main.js`): `Pagination`, `RightToolbar`, `FileUpload`, `ImageUpload`, `ImagePreview`, `Editor`, `DictTag`, `SvgIcon`
- **Global methods** (mounted on `app.config.globalProperties`): `useDict`, `download`, `parseTime`, `resetForm`, `handleTree`, `addDateRange`, `getConfigKey`, `selectDictLabel`, `selectDictLabels`

### Layout

`src/layout/index.vue` composes: `Sidebar`, `Navbar`, `TagsView`, `AppMain`, and `Settings` drawer. Responsive: collapses sidebar at 992px width. `AppMain` uses `<keep-alive>` with `tagsView`'s cached views list.

### Styling

- Global styles in `src/assets/styles/`
- Theme color driven by CSS variable `--current-color` set reactively from settings store
- Dark mode via `@vueuse/core`'s `useDark` + Element Plus `dark/css-vars.css`
- SCSS variables in `src/assets/styles/variables.module.scss`

### TypeScript Note

This is the JavaScript variant. A TypeScript version exists at [RuoYi-Vue3-TypeScript](https://gitcode.com/yangzongzhuan/RuoYi-Vue3/tree/typescript). When adding new modules, follow the existing JS patterns; the project uses `.vue` single-file components with `<script setup>`.

### Adding a New Business Module

1. Create `src/api/<module>/` — API functions using `@/utils/request`
2. Create `src/views/<module>/` — Vue SFC views following the CRUD pattern
3. The backend routes (`/getRouters`) must return the menu entries — no frontend route changes needed unless a special dynamic route is required (add to `dynamicRoutes` in `router/index.js`)
4. Dictionary types used in views need corresponding entries in the backend dictionary management

## Vite Plugins

Configured in `vite/plugins/`:
- `vue()` — SFC compilation
- `auto-import` — global auto-imports for Vue/Router/Pinia APIs
- `setup-extend` — allows component `name` in `<script setup>` via extra attribute
- `svg-icon` — SVG sprite generation from `src/assets/icons/svg/`
- `compression` — gzip/brotli compression on production build
