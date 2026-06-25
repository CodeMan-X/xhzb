# CLAUDE.md

This file provides guidance to Claude Code (claude.ai/code) when working with code in this repository.

## Project Overview

**星海智伴管理系统 (Xinghai Zhiban)** — an enterprise management system built on RuoYi v3.9.2, a Spring Boot + Vue rapid-development framework.

## Commands

```bash
# Backend (from project root)
mvn clean package -DskipTests          # Build all modules
mvn spring-boot:run -pl xhzb-admin     # Run the admin application (port 8080)

# Frontend - Vue 2 (xhzb-ui)
cd xhzb-ui
npm install --registry=https://registry.npmmirror.com
npm run dev                            # Dev server on port 80
npm run build:prod                     # Production build

# Frontend - Vue 3 (RuoYi-Vue3)
cd RuoYi-Vue3
yarn --registry=https://registry.npmmirror.com
yarn dev                               # Dev server on port 80, proxies to localhost:8080
yarn build:prod                        # Production build
```

## Module Architecture

```
xhzb-admin              ← Spring Boot entry point, controllers
  ├─ xhzb-framework     ← Security (JWT + Spring Security), AOP aspects, dynamic DS, interceptors
  │    └─ xhzb-system   ← System management: User/Role/Menu/Dept/Post/Dict/Notice/Config services + mappers
  │         └─ xhzb-common ← Shared: entities, annotations, enums, exceptions, utils, BaseController, AjaxResult
  ├─ xhzb-quartz        ← Job scheduling (depends on xhzb-common)
  ├─ xhzb-generator     ← Code generation with Velocity templates (depends on xhzb-common)
  └─ xhzb-nursing-platform ← Business module: nursing project/plan (depends on xhzb-framework)
```

**Dependency chain:** Admin contains everything. Framework → System → Common. Business modules (nursing-platform) depend on Framework. Quartz and Generator depend on Common only.

## Key Architectural Patterns

### Response types
- **`AjaxResult`** (extends `HashMap`) — standard API response with `code`/`msg`/`data`. Factory methods: `AjaxResult.success()`, `.error()`, `.warn()`.
- **`TableDataInfo`** — paginated list response: `total`, `rows`, `code`, `msg`. Used with `BaseController.getDataTable()`.

### Controller CRUD pattern
Controllers extend `BaseController` and follow this pattern:
```java
@RestController
@RequestMapping("/nursing/project")
public class NursingProjectController extends BaseController {
    @PreAuthorize("@ss.hasPermi('nursing:project:list')")
    @GetMapping("/list")
    public TableDataInfo list(NursingProject entity) {
        startPage();                              // triggers PageHelper
        List<NursingProject> list = service.selectList(entity);
        return getDataTable(list);                // wraps with PageInfo total
    }

    @PreAuthorize("@ss.hasPermi('nursing:project:query')")
    @GetMapping("/{id}")
    public AjaxResult getInfo(@PathVariable Long id) { return success(service.getById(id)); }

    @PreAuthorize("@ss.hasPermi('nursing:project:add')")
    @Log(title = "护理项目", businessType = BusinessType.INSERT)
    @PostMapping
    public AjaxResult add(@RequestBody NursingProject entity) { return toAjax(service.insert(entity)); }
    // edit → @PutMapping, remove → @DeleteMapping("/{ids}")
}
```

### Permission system
- **Method-level:** `@PreAuthorize("@ss.hasPermi('module:entity:action')")` checks permission strings.
- **Data-level:** `@DataScope` annotation on mapper methods — the `DataScopeAspect` injects a SQL WHERE clause into `params.dataScope` of `BaseEntity` arguments, filtering by user's role data scope (all/dept/dept+children/custom/self). Uses `@DataScope(deptAlias="d", userAlias="u")`.
- **Role-based menus:** Backend returns dynamic route tree via `GET /getRouters`; frontend resolves component names to view files.

### Security flow
- Stateless JWT auth. `JwtAuthenticationTokenFilter` reads `Authorization: Bearer <token>`.
- `LoginUser` implements `UserDetails`, wraps `SysUser` + permissions set. Stored in Redis via `TokenService`.
- Anonymous URLs defined via `@Anonymous` annotation or `PermitAllUrlProperties`.
- `SecurityUtils.getLoginUser()` provides current user in any thread context.

### Multi-datasource
- `@DataSource(DataSourceType.SLAVE)` on service/mapper switches to slave DB for read operations. The `DataSourceAspect` sets context before method execution and clears it after.
- Configured in `application-druid.yml` with master/slave Druid pools.

### MyBatis conventions
- Mapper XMLs in `src/main/resources/mapper/<module>/<Entity>Mapper.xml`.
- `mybatis.typeAliasesPackage: com.xhzb.**.domain` — auto-aliases all domain classes.
- `mybatis.configLocation: classpath:mybatis/mybatis-config.xml` in xhzb-admin.
- PageHelper configured: MySQL dialect, `supportMethodsArguments: true`.

### Annotation-driven cross-cutting
| Annotation | Purpose |
|---|---|
| `@Log` | Records operation log (business type, title, operator) |
| `@DataScope` | Injects data-permission SQL into queries |
| `@DataSource` | Switches datasource (MASTER/SLAVE) |
| `@RateLimiter` | Rate limits endpoints |
| `@RepeatSubmit` | Prevents duplicate form submissions |
| `@Anonymous` | Marks endpoints as publicly accessible |
| `@Sensitive` | Data desensitization (phone, ID card, etc.) |

### BaseEntity
All domain entities extend `BaseEntity`, which provides:
- `searchValue`, `createBy`, `createTime`, `updateBy`, `updateTime`, `remark`
- `params` (`Map<String, Object>`) — used to pass data between layers (e.g., `@DataScope` injects SQL into `params.dataScope`)

## Frontend

Two frontend projects exist:
- **`xhzb-ui`** — Vue 2 + Element UI + Vue CLI + Vuex. The original UI.
- **`RuoYi-Vue3`** — Vue 3 + Element Plus + Vite + Pinia. Newer version. See `RuoYi-Vue3/CLAUDE.md` for its detailed architecture.

### Business module frontend API
API modules in `src/api/nursing/` follow this pattern:
```js
import request from '@/utils/request'
export function listProject(query) { return request({ url: '/nursing/project/list', method: 'get', params: query }) }
export function addProject(data) { return request({ url: '/nursing/project', method: 'post', data }) }
```

## Configuration
- Main config: `xhzb-admin/src/main/resources/application.yml` — server port, Redis, token, MyBatis, Springdoc, XSS/referer filters
- Datasource: `application-druid.yml` — master/slave MySQL with Druid connection pool, Druid console at `/druid/*`
- `spring.profiles.active: druid`
- BCrypt for password encoding

## Adding a New Business Module

1. Create domain entities extending `BaseEntity` in the module's `domain` package
2. Create `mapper/<Entity>Mapper.java` interface + matching XML
3. Create `service/I<Entity>Service.java` interface + `service/impl/<Entity>ServiceImpl.java`
4. Create `controller/<Entity>Controller.java` extending `BaseController` and following the standard CRUD pattern
5. Use `@PreAuthorize("@ss.hasPermi('...')")` for permissions, `@Log` for operation auditing
6. Add frontend API functions and Vue views following the same CRUD layout pattern
7. Menu entries are managed through the backend menu management UI, not hardcoded
