/* 首页：分类 / 标签 / 搜索 / 分页 全部由 URL 查询参数驱动 */
(function () {
  'use strict';

  var api = window.MiniWp;
  var layout = window.MiniWpLayout;

  var state = {
    page: Math.max(parseInt(api.query('page'), 10) || 1, 1),
    category: api.query('category'),
    tag: api.query('tag'),
    keyword: api.query('keyword'),
    settings: {},
    categories: [],
    tags: [],
    pageSize: 6
  };

  function go(url) {
    location.href = url;
  }

  function renderChips() {
    var categoryBox = document.getElementById('category-chips');
    var tagBox = document.getElementById('tag-chips');

    var catHtml = '<span class="filter-label">分类</span>';
    catHtml +=
      '<a class="chip' + (!state.category ? ' active' : '') + '" href="' +
      api.escapeHtml(api.buildUrl(1, { category: '', tag: state.tag, keyword: state.keyword })) +
      '">全部</a>';
    state.categories.forEach(function (item) {
      var active = state.category === item.slug ? ' active' : '';
      catHtml +=
        '<a class="chip' + active + '" href="' +
        api.escapeHtml(api.buildUrl(1, { category: item.slug, tag: state.tag, keyword: state.keyword })) +
        '">' + api.escapeHtml(item.name) +
        '<span class="count">' + (item.postCount || 0) + '</span></a>';
    });
    categoryBox.innerHTML = catHtml;

    var tagHtml = '<span class="filter-label">标签</span>';
    tagHtml +=
      '<a class="chip' + (!state.tag ? ' active' : '') + '" href="' +
      api.escapeHtml(api.buildUrl(1, { category: state.category, tag: '', keyword: state.keyword })) +
      '">不限</a>';
    state.tags.forEach(function (item) {
      var active = state.tag === item.slug ? ' active' : '';
      tagHtml +=
        '<a class="chip' + active + '" href="' +
        api.escapeHtml(api.buildUrl(1, { category: state.category, tag: item.slug, keyword: state.keyword })) +
        '">#' + api.escapeHtml(item.name) + '</a>';
    });
    tagBox.innerHTML = tagHtml;
  }

  function renderHint(total) {
    var box = document.getElementById('result-hint');
    var parts = [];
    if (state.category) {
      var cat = state.categories.filter(function (c) { return c.slug === state.category; })[0];
      parts.push('分类「' + (cat ? cat.name : state.category) + '」');
    }
    if (state.tag) {
      var tag = state.tags.filter(function (t) { return t.slug === state.tag; })[0];
      parts.push('标签 #' + (tag ? tag.name : state.tag));
    }
    if (state.keyword) {
      parts.push('关键词「' + state.keyword + '」');
    }
    if (parts.length) {
      box.textContent = parts.join(' · ') + '，共 ' + total + ' 篇';
    } else {
      box.textContent = '共 ' + total + ' 篇文章';
    }
  }

  function renderCard(post) {
    var cover = post.cover
      ? '<img src="' + api.escapeHtml(api.resolveUrl(post.cover)) + '" alt="' + api.escapeHtml(post.title) + '" loading="lazy">'
      : '<span>' + api.escapeHtml((post.title || 'M').charAt(0)) + '</span>';
    var tags = (post.tags || [])
      .map(function (tag) {
        return (
          '<a href="' + api.escapeHtml(api.buildUrl(1, { tag: tag.slug, category: state.category, keyword: state.keyword })) +
          '">#' + api.escapeHtml(tag.name) + '</a>'
        );
      })
      .join(' ');
    var top = post.isTop ? '<span class="badge top">置顶</span>' : '';
    var category = post.categoryName
      ? '<span class="badge">' + api.escapeHtml(post.categoryName) + '</span>'
      : '';
    return (
      '<article class="post-card">' +
        '<a class="post-cover" href="post.html?slug=' + encodeURIComponent(post.slug) + '">' + cover + '</a>' +
        '<div class="post-body">' +
          '<div class="post-meta">' + top + category +
            '<span>' + api.formatDate(post.publishedAt || post.createdAt) + '</span>' +
          '</div>' +
          '<h2><a href="post.html?slug=' + encodeURIComponent(post.slug) + '">' + api.escapeHtml(post.title) + '</a></h2>' +
          '<p class="post-summary">' + api.escapeHtml(post.summary || '') + '</p>' +
          '<div class="post-foot">' +
            '<div class="tags">' + tags + '</div>' +
            '<span>' + (post.viewCount || 0) + ' 阅读 · ' + (post.commentCount || 0) + ' 评论</span>' +
          '</div>' +
        '</div>' +
      '</article>'
    );
  }

  function renderPagination(page) {
    var box = document.getElementById('pagination');
    var pages = Math.max(page.pages || 1, 1);
    if (pages <= 1) {
      box.innerHTML = '';
      return;
    }
    var html = '';
    html +=
      '<button type="button" data-page="' + (state.page - 1) + '"' + (state.page <= 1 ? ' disabled' : '') + '>上一页</button>';

    var start = Math.max(1, state.page - 2);
    var end = Math.min(pages, start + 4);
    start = Math.max(1, end - 4);
    for (var i = start; i <= end; i++) {
      html +=
        '<button type="button" data-page="' + i + '"' + (i === state.page ? ' class="active"' : '') + '>' + i + '</button>';
    }
    html += '<span class="info">第 ' + state.page + ' / ' + pages + ' 页</span>';
    html +=
      '<button type="button" data-page="' + (state.page + 1) + '"' + (state.page >= pages ? ' disabled' : '') + '>下一页</button>';
    box.innerHTML = html;

    box.querySelectorAll('button[data-page]').forEach(function (btn) {
      btn.addEventListener('click', function () {
        var target = parseInt(btn.getAttribute('data-page'), 10);
        if (!target || target < 1 || target > pages) return;
        go(api.buildUrl(target, { category: state.category, tag: state.tag, keyword: state.keyword }));
      });
    });
  }

  function loadPosts() {
    var grid = document.getElementById('post-grid');
    grid.innerHTML = '<div class="skeleton">正在加载文章…</div>';

    api
      .get('/api/public/posts', {
        page: state.page,
        size: state.pageSize,
        category: state.category,
        tag: state.tag,
        keyword: state.keyword
      })
      .then(function (page) {
        var records = page.records || [];
        renderHint(page.total || 0);
        if (!records.length) {
          grid.innerHTML =
            '<div class="empty"><strong>没有找到文章</strong>换一个分类、标签或关键词试试。</div>';
          renderPagination({ pages: 1 });
          return;
        }
        grid.innerHTML = records.map(renderCard).join('');
        renderPagination(page);
      })
      .catch(function (err) {
        grid.innerHTML =
          '<div class="empty"><strong>文章加载失败</strong>' + api.escapeHtml(err.message) + '</div>';
        document.getElementById('result-hint').textContent = '';
      });
  }

  function bindSearch() {
    var form = document.getElementById('search-form');
    var input = document.getElementById('search-input');
    input.value = state.keyword;
    form.addEventListener('submit', function (event) {
      event.preventDefault();
      var keyword = input.value.trim();
      go(api.buildUrl(1, { category: state.category, tag: state.tag, keyword: keyword }));
    });
  }

  function boot() {
    bindSearch();
    layout.loadCommon().then(function (common) {
      state.settings = common.settings;
      state.categories = common.categories;
      state.tags = common.tags;
      state.pageSize = parseInt(common.settings.posts_per_page, 10) || 6;

      var activeNav = 'index.html' + (state.category ? '?category=' + state.category : '');
      layout.renderHeader(common.settings, common.menus, activeNav);
      layout.renderFooter(common.settings);

      var title = common.settings.site_title || 'MiniWp';
      document.title = title;
      document.getElementById('site-title').textContent = title;
      document.getElementById('site-subtitle').textContent = common.settings.site_subtitle || '';
      document.getElementById('meta-desc').setAttribute('content', common.settings.site_description || '');

      renderChips();
      loadPosts();
    });
  }

  document.addEventListener('DOMContentLoaded', boot);
})();
