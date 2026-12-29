-- ============================================================
-- MiniWp 初始化数据
-- 默认账号：admin / admin123（管理员）
--           editor / editor123（编辑）
--           author / author123（作者）
-- ============================================================
USE `mini_wp`;
SET NAMES utf8mb4;

-- ---------- 用户 ----------
INSERT INTO `wp_user` (`id`, `username`, `password`, `nickname`, `email`, `role`, `status`) VALUES
(1, 'admin', '$2a$10$waMq0WychVT9nL0nz/W3G.AvTnluNn/XLBz0Ptb2csKzNuUiiI7B6', '站长', 'admin@example.com', 'ADMIN', 1),
(2, 'editor', '$2a$10$wTu3h.FisnBrR5OORmJ1TegMDoeiI9GQ19Pm6E/XDIO0zF7Z4dFwu', '值班编辑', 'editor@example.com', 'EDITOR', 1),
(3, 'author', '$2a$10$aNuizAlNSdJMt9MaRA0jJu8HkiBPs355OR7ZWkfXmkfTZyhEMFcyi', '签约作者', 'author@example.com', 'AUTHOR', 1);

-- ---------- 分类 ----------
INSERT INTO `wp_category` (`id`, `name`, `slug`, `description`, `parent_id`, `sort`) VALUES
(1, '技术笔记', 'tech', '后端、前端与运维的实践记录', 0, 1),
(2, '数据库', 'database', 'MySQL、索引与存储设计', 0, 2),
(3, '生活随笔', 'life', '工作之外的碎碎念', 0, 3);

-- ---------- 标签 ----------
INSERT INTO `wp_tag` (`id`, `name`, `slug`) VALUES
(1, 'SpringBoot', 'springboot'),
(2, 'MySQL', 'mysql'),
(3, 'Vue3', 'vue3'),
(4, 'MyBatis-Plus', 'mybatis-plus'),
(5, '建站', 'site-building');

-- ---------- 文章 ----------
INSERT INTO `wp_post` (`id`, `title`, `slug`, `summary`, `content`, `cover`, `category_id`, `author_id`, `status`, `is_top`, `view_count`, `comment_count`, `published_at`, `created_at`) VALUES
(1, '用 Spring Boot 2.7 搭一个能吃上 MySQL 的内容接口', 'spring-boot-mysql-content-api',
 '从零开始搭建一个内容型接口服务：MyBatis-Plus 分页、统一返回体、JWT 登录态，以及和 Soybean Admin 的字段约定。',
 '<p>这篇文章记录一套最小的内容接口服务是怎么搭起来的。技术选型刻意保守：<strong>Java 8 + Spring Boot 2.7 + MyBatis-Plus + MySQL</strong>，为的是在任何一台老服务器上都能跑起来。</p><h3>一、统一返回体</h3><p>前端约定成功码为 <code>0000</code>，错误时返回对应的错误码与提示。后端所有 Controller 统一使用 <code>R&lt;T&gt;</code> 包装：</p><pre><code>public class R&lt;T&gt; {\n    private String code;\n    private String msg;\n    private T data;\n}</code></pre><h3>二、登录态</h3><p>登录成功后签发 JWT，刷新令牌单独发放，前端在 Authorization 头里带上 Bearer 前缀。拦截器解析后把用户信息放进 ThreadLocal，业务层直接用。</p><h3>三、分页</h3><p>MyBatis-Plus 的 <code>PaginationInnerInterceptor</code> 接管分页，返回的 <code>IPage</code> 直接序列化成 <code>records/total/page/size</code>，刚好对应前端表格组件的字段。</p><p>下一篇会写 MySQL 里文章表的索引设计，以及为什么把标签拆成独立的关联表。</p>',
 '', 1, 1, 'publish', 1, 128, 1, '2026-12-18 09:30:00', '2026-12-18 09:30:00'),

(2, '内容系统的表结构：三张主表加两张关联表就够', 'content-schema-design',
 '用户、文章、评论撑起骨架，分类和标签用关联表解耦。聊聊字段命名、索引和删除策略上的取舍。',
 '<p>内容系统最容易过度设计。真正必要的表其实只有：<code>wp_user</code>、<code>wp_post</code>、<code>wp_comment</code>，再加上分类和标签。</p><h3>文章表关键字段</h3><ul><li><code>slug</code>：唯一键，决定永久链接，生成后不再变；</li><li><code>status</code>:draft 与 publish 两态，发布时间允许为空；</li><li><code>view_count</code>：自增即可，不必每次加锁精确；</li><li><code>comment_count</code>：冗余字段，审核通过时 +1，避免列表页每行都去 count。</li></ul><h3>索引怎么建</h3><p>列表页最常见的查询是「已发布 + 按时间倒序」，所以建了联合索引 <code>(status, published_at)</code>。分类页在 <code>category_id</code> 上单独建索引，作者后台则用 <code>author_id</code>。</p><h3>要不要逻辑删除</h3><p>这个版本直接物理删除，因为标签关联用 Main 表的主键做级联清理，删文章时一并删掉 <code>wp_post_tag</code> 中的行。若要保留回收站，加 <code>deleted</code> 字段即可，代价是每个查询都要带条件。</p>',
 '', 2, 2, 'publish', 0, 96, 1, '2026-12-20 14:05:00', '2026-12-20 14:05:00'),

(3, '静态 HTML5 前台如何优雅地调接口', 'html5-frontend-with-fetch-api',
 '不引框架，一样能做出干净的列表页与详情页：查询参数驱动筛选、模板字符串渲染、评论表单做前置校验。',
 '<p>管理端用了 Vue 生态，但面向读者的前台页面并不需要那么重的运行时。纯静态的 <code>HTML + CSS + fetch</code> 有三个好处：加载快、易缓存、部署就是把文件丢给 Nginx。</p><h3>筛选交给 URL</h3><p>首页的筛选条件全部放进 <code>location.search</code>：分类用 <code>?category=tech</code>，标签用 <code>?tag=mysql</code>，关键词用 <code>?keyword=索引</code>。这样每个筛选结果都是可分享、可被搜索引擎抓取的地址。</p><h3>API 地址集中配置</h3><p>所有请求走同一个函数，基地址写在配置文件里。本机调试用 <code>http://localhost:8088</code>，上线改成同域下的 <code>/api</code> 即可，不需要改业务代码。</p><h3>评论先审核后展示</h3><p>评论提交后默认是 pending 状态，前台只渲染 approved 的评论。管理端审核通过后，<code>comment_count</code> 同步 +1。</p>',
 '', 1, 1, 'publish', 0, 74, 0, '2026-12-22 10:20:00', '2026-12-22 10:20:00'),

(4, '一份还在写的草稿：Soybean Admin 接入实录', 'soybean-admin-integration-notes',
 '记录如何把模板默认的 mock 地址换成自研后端，包括登录流程的两个接口和后端需要返回的字段。',
 '<p>草稿阶段，先记几个坑：模板默认的 <code>VITE_SERVICE_BASE_URL</code> 指向远端 mock，需要改成自己的后端；开发模式下会自动加 <code>/proxy-default</code> 前缀并重写掉。</p><p>登录接口返回 <code>token</code> 与 <code>refreshToken</code>，随后再调一次用户信息接口拿到角色数组。静态路由模式下，只要角色里包含超级角色，整棵菜单树都可访问。</p>',
 '', 1, 1, 'draft', 0, 0, 0, NULL, '2026-12-26 16:40:00');

INSERT INTO `wp_post_tag` (`post_id`, `tag_id`) VALUES
(1, 1), (1, 2), (1, 4), (1, 5),
(2, 2), (2, 4),
(3, 3), (3, 5),
(4, 3), (4, 5);

-- ---------- 评论 ----------
INSERT INTO `wp_comment` (`id`, `post_id`, `parent_id`, `author`, `email`, `content`, `status`, `ip`, `created_at`) VALUES
(1, 1, 0, '路人甲', 'guest1@example.com', '统一返回体的设计挺清楚的，想知道刷新令牌过期了怎么处理？', 'approved', '127.0.0.1', '2026-12-19 11:02:00'),
(2, 1, 1, '站长', 'admin@example.com', '刷新令牌过期就重新登录，前端会清掉本地存储。', 'approved', '127.0.0.1', '2026-12-19 12:15:00'),
(3, 2, 0, 'DBA 小王', 'dba@example.com', 'comment_count 冗余确实省事，但记得在审核事务里一起更新。', 'approved', '127.0.0.1', '2026-12-21 09:40:00'),
(4, 3, 0, '前端爱好者', 'fe@example.com', '这个前台不用框架也够用了，回头试试把分类做成下拉。', 'pending', '127.0.0.1', '2026-12-23 20:08:00');

-- ---------- 站点设置 ----------
INSERT INTO `wp_setting` (`setting_key`, `setting_value`, `description`) VALUES
('site_title', 'MiniWp 技术手记', '站点标题'),
('site_subtitle', '记录建站、后端与数据库的实践', '副标题'),
('site_description', '一个用 Spring Boot + MySQL 搭建、Soybean Admin 管理、HTML5 展示的轻量内容系统。', 'SEO 描述'),
('site_keywords', 'SpringBoot,MySQL,Vue3,建站', 'SEO 关键词'),
('site_footer', '© 2026 MiniWp · 用代码记录生活', '页脚文案'),
('icp', '', '备案号（留空则不显示）'),
('comment_moderation', '1', '评论是否先审后发：1 是 0 否'),
('posts_per_page', '6', '前台每页文章数');

-- ---------- 导航菜单 ----------
INSERT INTO `wp_menu` (`id`, `title`, `url`, `target`, `sort`, `status`) VALUES
(1, '首页', 'index.html', '_self', 1, 1),
(2, '技术笔记', 'index.html?category=tech', '_self', 2, 1),
(3, '数据库', 'index.html?category=database', '_self', 3, 1),
(4, '生活随笔', 'index.html?category=life', '_self', 4, 1);
