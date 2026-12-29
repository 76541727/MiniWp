# MiniWp —— Spring Boot + MySQL + Soybean Admin + HTML5 内容系统

一个「够用的 WordPress 最小闭环」：**管理端用 Soybean Admin（Vue3）写文章、审评论、管媒体；后端用 Java 8 + Spring Boot 2.7 + MyBatis-Plus + MySQL 提供接口；前台是纯静态 HTML5 页面，直接 fetch 接口渲染**。

![内容管理](docs/screenshots/admin-posts.png)

| 部分 | 技术栈 | 目录 |
| --- | --- | --- |
| 管理端 | Soybean Admin v2.3.0（Vue3 + Vite + Naive UI + UnoCSS + Pinia） | `admin/` |
| 后端 | Java 8 + Spring Boot 2.7.18 + MyBatis-Plus 3.5.3.1 + MySQL 5.7/8.0 + JWT | `backend/` |
| 前台 | 原生 HTML5 + CSS + JavaScript（无框架、无构建） | `web/` |
| 数据库 | 9 张表 + 初始化数据 | `sql/` |

---

## 一、快速开始

### 1. 初始化数据库（MySQL 5.7+）

```bash
mysql -uroot -p --default-character-set=utf8mb4 < sql/01_schema.sql
mysql -uroot -p --default-character-set=utf8mb4 < sql/02_seed.sql
```

默认连的是 `localhost:3306`、库名 `mini_wp`、账号 `root / root`，如不一致改 `backend/src/main/resources/application.yml`。

### 2. 启动后端（8088）

```bash
cd backend
mvn -DskipTests package
java -Dfile.encoding=UTF-8 -jar target/miniwp-server-1.0.0.jar
```

看到 `Started MiniWpApplication` 后，打开 <http://localhost:8088/api/public/settings> 应返回 `{"code":"0000",...}`。

### 3. 启动前台（任意静态服务器即可）

```bash
cd web
python -m http.server 5500     # 打开 http://127.0.0.1:5500/index.html
```

也可以直接双击 `web/index.html`。前端在 `localhost / 127.0.0.1` 下默认请求 `http://localhost:8088`，线上默认走同域相对路径（由 Nginx 反代 `/api`、`/uploads`）。

### 4. 启动管理端

```bash
cd admin
pnpm install
pnpm dev                 # 开发模式 http://localhost:9527
# 或者
pnpm build && pnpm preview   # 构建 + 预览 http://localhost:9725
```

`admin/.env.test` 已把接口地址指向 `http://localhost:8088`，开发模式由 Vite 代理 `/proxy-default` 转发，无需额外配置。

### 默认账号

| 账号 | 密码 | 角色 | 能做什么 |
| --- | --- | --- | --- |
| `admin` | `admin123` | ADMIN | 全部功能（含用户、站点设置、导航） |
| `editor` | `editor123` | EDITOR | 文章 / 分类 / 标签 / 评论 / 媒体，不能动用户与设置 |
| `author` | `author123` | AUTHOR | 只能写、改、删自己的文章 |

---

## 二、已实现功能

**前台（HTML5）**
- 首页：站点信息 + 导航 + 分类筛选 + 标签筛选 + 关键词搜索 + 分页，筛选条件全部写在 URL 查询参数里（可分享、可被收录）
- 文章详情：正文 HTML 渲染、作者/分类/阅读数/评论数、标签跳转
- 评论：树形展示（支持回复层级）、提交后提示「审核通过后展示」
- 页脚文案与备案号由后台「站点设置」驱动

**管理端（Soybean Admin，新增「内容管理」菜单组）**
- 工作台：8 项统计卡片 + 最近文章 + 最新评论
- 文章管理：列表筛选/分页、新建/编辑弹窗（标题、别名、分类、多标签、摘要、封面、HTML 正文、草稿/发布、置顶）、一键发布/转草稿、删除
- 分类管理、标签管理：增删改 + 已发布文章数统计（有文章占用时禁止删除）
- 评论审核：按状态筛选、通过 / 拒绝 / 删除，审核通过自动维护文章的 `comment_count`
- 媒体库：上传图片（≤5MB、白名单格式）、网格预览、复制链接、删除（同时删磁盘文件）
- 用户管理：增删改、角色、启用/禁用、重置密码；至少保留一个可用管理员、不能删自己
- 站点设置：站点标题/副标题/描述/关键词/页脚/备案号、评论先审后发开关、每页文章数；导航菜单增删改

---

## 三、接口清单

统一返回体：`{ "code": "0000", "msg": "success", "data": ... }`；`0000` 成功，`8888` 未登录/登录过期（管理端会自动退出），`A0001` 业务错误，`403` 无权限。除登录、刷新令牌、`/api/public/**`、`/uploads/**` 外都要求请求头 `Authorization: Bearer <token>`。

**认证（对齐 Soybean Admin 默认约定）**

| 方法 | 路径 | 说明 |
| --- | --- | --- |
| POST | `/auth/login` | `{userName,password}` → `{token,refreshToken}` |
| GET | `/auth/getUserInfo` | → `{userId,userName,roles,buttons}`，ADMIN 返回 `["R_SUPER"]` |
| POST | `/auth/refreshToken` | `{refreshToken}` → 新的令牌对 |

**管理端（`/admin/**`）**

| 模块 | 接口 |
| --- | --- |
| 概览 | `GET /admin/dashboard/stats` |
| 文章 | `GET /admin/posts`（page/size/keyword/status/categoryId）、`GET /admin/posts/{id}`、`POST /admin/posts`、`PUT /admin/posts/{id}`、`PUT /admin/posts/{id}/status`、`DELETE /admin/posts/{id}` |
| 分类 | `GET/POST /admin/categories`、`PUT/DELETE /admin/categories/{id}` |
| 标签 | `GET/POST /admin/tags`、`PUT/DELETE /admin/tags/{id}` |
| 评论 | `GET /admin/comments`（page/size/status/keyword）、`PUT /admin/comments/{id}/status`、`DELETE /admin/comments/{id}` |
| 媒体 | `GET /admin/media`、`POST /admin/media/upload`（multipart 字段名 `file`）、`DELETE /admin/media/{id}` |
| 用户 | `GET/POST /admin/users`、`PUT/DELETE /admin/users/{id}` |
| 设置 | `GET/PUT /admin/settings`（整包键值对） |
| 菜单 | `GET/POST /admin/menus`、`PUT/DELETE /admin/menus/{id}` |

**前台公开接口（`/api/public/**`，无需登录）**

| 方法 | 路径 | 说明 |
| --- | --- | --- |
| GET | `/api/public/posts` | page/size/category/tag/keyword，只返回已发布，列表不返回正文 |
| GET | `/api/public/posts/{slug}` | 详情，浏览量 +1 |
| GET | `/api/public/categories`、`/api/public/tags` | 含已发布文章数 |
| GET | `/api/public/comments?postId=` | 已通过审核的评论树 |
| POST | `/api/public/comments` | `{postId,author,email,content,parentId?}`，返回 `needAudit` |
| GET | `/api/public/settings`、`/api/public/menus` | 站点设置与导航 |

---

## 四、数据库

| 表 | 作用 | 要点 |
| --- | --- | --- |
| `wp_user` | 后台用户 | `username` 唯一，密码 BCrypt，`role` 为 ADMIN/EDITOR/AUTHOR |
| `wp_category` | 分类 | `slug` 唯一，`sort` 排序，`parent_id` 预留子分类 |
| `wp_tag` | 标签 | `slug` 唯一 |
| `wp_post` | 文章 | `slug` 唯一，`status` 为 draft/publish，`is_top` 置顶；索引 `(status,published_at)`、`category_id`、`author_id` |
| `wp_post_tag` | 文章-标签关联 | 联合主键 `(post_id,tag_id)` |
| `wp_comment` | 评论 | `parent_id` 实现回复层级，`status` 为 pending/approved/rejected |
| `wp_media` | 媒体库 | 记录落盘路径、访问地址、尺寸、大小、上传人 |
| `wp_setting` | 站点设置 | 键值对，新增配置项不需要改表 |
| `wp_menu` | 导航菜单 | `title/url/target/sort/status` |

所有表 `utf8mb4` / InnoDB。种子数据含 3 个账号、3 个分类、5 个标签、4 篇文章（3 发布 + 1 草稿）、4 条评论（3 通过 + 1 待审）、8 项设置、4 个菜单。

---

## 五、几个关键设计

1. **统一返回体与前端约定对齐**：Soybean Admin 默认成功码 `0000`、登出码 `8888`，本后端直接沿用，所以 `src/service/request/index.ts` 一行不用改；登录/用户信息接口的字段名也按它的类型声明来。
2. **登录态**：JWT 双令牌（access 24 小时、refresh 7 天），`AuthInterceptor` 解析后写入 `ThreadLocal`（`UserContext`），业务层直接取当前用户；未带 token 或过期返回 HTTP 200 + `code=8888`，管理端收到后自动清空并跳登录页。
3. **角色边界**：AUTHOR 的列表和修改都被限制在 `author_id = 自己`；用户、设置、菜单三个模块显式 `UserContext.requireAdmin()`；分类/标签/设置等写操作全部有后端校验，不依赖前端隐藏菜单。
4. **评论数与审核联动**：`wp_post.comment_count` 是冗余字段，审核通过 +1、从通过改为其它状态 -1（SQL 里 `GREATEST(...,0)` 防负数），删评论/删文章时同步维护，前台列表页因此不用逐行 count。
5. **永久链接**：`slug` 手填需满足 `[a-zA-Z0-9_-]` 且全局唯一；留空自动生成 `post-<时间戳>`，冲突自动加后缀，手填冲突直接报错提示。
6. **封面相对地址**：媒体表存 `/uploads/202612/xxx.png` 这种相对路径，换域名不失效；后台预览和前台渲染时各自按「接口基地址 + 相对路径」补全。
7. **上传安全**：扩展名白名单（jpg/jpeg/png/gif/webp/bmp）+ 单张 5MB + 随机文件名 + 禁止路径穿越，静态目录 `file:` 映射只暴露上传目录。

---

## 六、配置说明

**后端 `backend/src/main/resources/application.yml`**

| 配置 | 默认值 | 说明 |
| --- | --- | --- |
| `server.port` | `8088` | 接口端口 |
| `spring.datasource.url/username/password` | `mini_wp` / root / root | 改成你的库 |
| `app.jwt.secret` | 示例密钥 | **上线必须改**，建议 48 位以上随机串 |
| `app.jwt.expire-hours` | `24` | access 令牌有效小时数 |
| `app.upload.dir` | `./uploads` | 上传目录（相对启动目录），生产建议写绝对路径并纳入备份 |
| `app.upload.url-prefix` | `/uploads` | 访问前缀，与 Nginx 的 location 对应 |

**管理端**

| 文件 | 变量 | 说明 |
| --- | --- | --- |
| `admin/.env.test` | `VITE_SERVICE_BASE_URL=http://localhost:8088` | 开发模式地址（Vite 代理转发） |
| `admin/.env.prod` | `VITE_SERVICE_BASE_URL=http://localhost:8088` | **上线前改成接口域名**，例如 `https://api.example.com` |
| `admin/.env` | `VITE_AUTH_ROUTE_MODE=static` | 静态路由模式，菜单直接由 `views/` 目录生成 |

**前台**：`web/assets/js/api.js` 顶部的 `API_BASE` 逻辑——页面里可在加载前写 `window.MINIWP_API_BASE = 'https://api.example.com'` 强制指定；否则本机默认 `http://localhost:8088`，线上默认同域相对路径。

---

## 七、部署（Nginx 示例，详见 `docs/nginx.conf.example`）

- 前台：`web/` 整个目录放到站点根目录，Nginx 把 `/api/` 与 `/uploads/` 反代到后端 8088（同域，无跨域麻烦）
- 管理端：`pnpm build` 得到 `admin/dist`，作为独立站点根目录；`.env.prod` 的接口地址指向后端或同域代理路径
- 后端：`java -jar` 配合外部 `application.yml`，用 systemd / supervisor 守护；`uploads/` 记得备份

---

## 八、已验证内容

| 验证 | 方式 | 结果 |
| --- | --- | --- |
| 后端编译打包 | `mvn -DskipTests package`（62 个源文件） | BUILD SUCCESS |
| 接口冒烟 36 项 | `scripts/api_smoke.py`：登录/刷新、权限越权、分类/标签/用户/设置的增删改、评论提交→通过→拒绝→删除与计数、筛选与草稿隐藏 | 36/36 通过 |
| 全链路 | `scripts/e2e_flow.py`（Playwright）：后台登录 → 弹窗新建并发布文章 → 前台列表/详情可见 → 前台提交评论 → 后台审核通过 → 前台评论出现 → 清理 | 通过，控制台 0 报错 |
| 媒体上传 | `POST /admin/media/upload` 上传 PNG，再 GET `/uploads/...` | 200 / `image/png`，非图片被拒绝 |
| 前台页面 | `scripts/check_web.py`：首页筛选、详情、评论提交、封面相对地址解析 | 通过，控制台 0 报错 |
| 管理端各页 | `scripts/check_admin.py`：登录 + 8 个页面 + 弹窗 | 通过，控制台 0 报错 |
| 管理端类型检查 / 构建 | `pnpm typecheck`、`pnpm build` | 通过 |

截图见 `docs/screenshots/`（前台首页、前台详情、管理端工作台、文章管理、站点设置）。`scripts/` 下的脚本是可重复执行的回归脚本，依赖 Python 的 playwright 与本机 Chrome，仅用于验证，不属于运行依赖。

---

## 九、需要注意 / 可继续做的

- **dev 模式的环境问题**：在 WorkBuddy 的沙箱里跑 `pnpm dev` 时，Vite 预构建依赖会批量删除 `node_modules/.vite/deps_temp_*`（66 个文件），被沙箱的批量删除保护拦下导致进程退出。本项目的验证改用 `pnpm build && pnpm preview` 完成。在系统自带终端（cmd / PowerShell）里 `pnpm dev` 不会有这个问题；如果遇到，执行 `rm -rf admin/node_modules/.vite` 后重试即可。
- `admin/.env.prod` 目前指向 `http://localhost:8088`，只适合本机验收，**上线一定要改**。
- 后端 CORS 目前是 `allowedOriginPatterns("*")`，方便开发期分离部署；正式上线建议收窄为前台域名（或直接同域反代，不跨域）。
- 正文按 HTML 原样存储与渲染，没有做 XSS 清洗（与真实 WordPress 的「可信作者」前提一致）。如果以后要让不可信作者投稿，请接入 OWASP Java HTML Sanitizer 之类的富文本过滤。
- Java 8 + Spring Boot 2.7 已过官方维护期，这里按你选定的技术栈保留；新项目可以平滑升级到 Spring Boot 3 + JDK 17（MyBatis-Plus 3.5.5+）。
- 可按需继续加：评论回复的二级表单、文章草稿自动保存、RSS/sitemap、主题模板切换（`web/` 换 CSS/HTML 即可换皮）、图片缩略图。
