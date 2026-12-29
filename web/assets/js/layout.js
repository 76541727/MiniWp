/* 公共：站点头部 / 页脚渲染，由首页与详情页共同引用 */
(function (window, document) {
  'use strict';

  var api = window.MiniWp;

  function renderHeader(settings, menus, activeNav) {
    var title = settings.site_title || 'MiniWp';
    var mark = title.trim().charAt(0) || 'M';
    var header = document.getElementById('site-header');
    if (!header) return;

    var navHtml = (menus || [])
      .map(function (menu) {
        var active = activeNav && menu.url === activeNav ? ' class="active"' : '';
        return (
          '<a href="' + api.escapeHtml(menu.url) + '" target="' +
          api.escapeHtml(menu.target || '_self') + '"' + active + '>' +
          api.escapeHtml(menu.title) + '</a>'
        );
      })
      .join('');

    header.className = 'site-header';
    header.innerHTML =
      '<div class="container inner">' +
        '<a class="brand" href="index.html">' +
          '<span class="brand-mark">' + api.escapeHtml(mark) + '</span>' +
          '<span>' + api.escapeHtml(title) + '</span>' +
        '</a>' +
        '<nav class="nav">' + navHtml + '</nav>' +
      '</div>';
  }

  function renderFooter(settings) {
    var footer = document.getElementById('site-footer');
    if (!footer) return;
    var icp = settings.icp
      ? '<a href="https://beian.miit.gov.cn/" target="_blank" rel="noopener">' + api.escapeHtml(settings.icp) + '</a>'
      : '';
    footer.className = 'site-footer';
    footer.innerHTML =
      '<div class="container inner">' +
        '<span>' + api.escapeHtml(settings.site_footer || '') + '</span>' +
        icp +
      '</div>';
  }

  /** 并行拉取站点设置、菜单、分类、标签，返回 Promise */
  function loadCommon() {
    return Promise.all([
      api.get('/api/public/settings').catch(function () { return {}; }),
      api.get('/api/public/menus').catch(function () { return []; }),
      api.get('/api/public/categories').catch(function () { return []; }),
      api.get('/api/public/tags').catch(function () { return []; })
    ]).then(function (arr) {
      return { settings: arr[0], menus: arr[1], categories: arr[2], tags: arr[3] };
    });
  }

  window.MiniWpLayout = {
    renderHeader: renderHeader,
    renderFooter: renderFooter,
    loadCommon: loadCommon
  };
})(window, document);
