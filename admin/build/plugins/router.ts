import type { RouteMeta } from 'vue-router';
import type { RouteKey } from '@elegant-router/types';
import ElegantVueRouter from '@elegant-router/vue/vite';

export function setupElegantRouter() {
  return ElegantVueRouter({
    layouts: {
      base: 'src/layouts/base-layout/index.vue',
      blank: 'src/layouts/blank-layout/index.vue'
    },
    routePathTransformer(routeName, routePath) {
      const key = routeName as RouteKey;

      if (key === 'login') {
        const modules: UnionKey.LoginModule[] = ['pwd-login', 'code-login', 'register', 'reset-pwd', 'bind-wechat'];

        const moduleReg = modules.join('|');

        return `/login/:module(${moduleReg})?`;
      }

      return routePath;
    },
    onRouteMetaGen(routeName) {
      const key = routeName as RouteKey;

      const constantRoutes: RouteKey[] = ['login', '403', '404', '500'];

      const meta: Partial<RouteMeta> = {
        title: key,
        i18nKey: `route.${key}` as App.I18n.I18nKey
      };

      if (constantRoutes.includes(key)) {
        meta.constant = true;
      }

      // MiniWp 内容管理相关菜单的图标与排序（elegant-router 自动生成路由时使用）
      const extraMeta: Record<string, Partial<RouteMeta>> = {
        home: { icon: 'mdi:monitor-dashboard', order: 1 },
        cms: { icon: 'mdi:book-open-page-variant-outline', order: 2 },
        cms_post: { icon: 'mdi:file-document-edit-outline', order: 2 },
        cms_category: { icon: 'mdi:folder-outline', order: 3 },
        cms_tag: { icon: 'mdi:tag-multiple-outline', order: 4 },
        cms_comment: { icon: 'mdi:comment-text-outline', order: 5 },
        cms_media: { icon: 'mdi:image-multiple-outline', order: 6 },
        cms_user: { icon: 'mdi:account-group-outline', order: 7 },
        cms_setting: { icon: 'mdi:cog-outline', order: 8 }
      };

      Object.assign(meta, extraMeta[key] || {});

      return meta;
    }
  });
}
