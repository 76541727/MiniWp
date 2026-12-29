/**
 * MiniWp 前台接口封装。
 * 部署时如果前台和接口同域，可把 API_BASE 置空字符串，请求就会走相对路径。
 */
(function (window) {
  'use strict';

  /*
   * 接口基地址优先级：
   * 1. 页面里提前写的 window.MINIWP_API_BASE（可强制指定，例如网关地址）；
   * 2. 本机调试（localhost / 127.0.0.1）默认连 http://localhost:8088；
   * 3. 线上默认空字符串走同域相对路径，由 Nginx 把 /api、/uploads 反代到后端。
   */
  var isLocal = location.hostname === 'localhost' || location.hostname === '127.0.0.1';
  var API_BASE =
    window.MINIWP_API_BASE !== undefined
      ? window.MINIWP_API_BASE
      : location.port === '8088'
        ? ''
        : isLocal
          ? 'http://localhost:8088'
          : '';

  function buildQuery(params) {
    var parts = [];
    Object.keys(params || {}).forEach(function (key) {
      var value = params[key];
      if (value === undefined || value === null || value === '') return;
      parts.push(encodeURIComponent(key) + '=' + encodeURIComponent(value));
    });
    return parts.length ? '?' + parts.join('&') : '';
  }

  /**
   * 发起 GET 请求。后端统一返回 { code, msg, data }，成功码为 0000。
   */
  function get(path, params) {
    var url = API_BASE.replace(/\/$/, '') + path + buildQuery(params);
    return fetch(url, { headers: { Accept: 'application/json' } })
      .then(function (res) {
        if (!res.ok) throw new Error('接口返回 HTTP ' + res.status);
        return res.json();
      })
      .then(function (body) {
        if (String(body.code) !== '0000') throw new Error(body.msg || '请求失败');
        return body.data;
      });
  }

  /**
   * 发起 POST JSON 请求。
   */
  function post(path, data) {
    var url = API_BASE.replace(/\/$/, '') + path;
    return fetch(url, {
      method: 'POST',
      headers: { 'Content-Type': 'application/json', Accept: 'application/json' },
      body: JSON.stringify(data || {})
    })
      .then(function (res) {
        if (!res.ok) throw new Error('接口返回 HTTP ' + res.status);
        return res.json();
      })
      .then(function (body) {
        if (String(body.code) !== '0000') throw new Error(body.msg || '请求失败');
        return body.data;
      });
  }

  /**
   * 把后端返回的相对资源地址（如 /uploads/202612/xx.png）补成可访问的完整地址
   */
  function resolveUrl(url) {
    if (!url) return '';
    if (/^(https?:)?\/\//.test(url) || url.startsWith('data:')) return url;
    var base = API_BASE.replace(/\/$/, '');
    return base + (url.startsWith('/') ? url : '/' + url);
  }

  function escapeHtml(text) {
    return String(text == null ? '' : text)
      .replace(/&/g, '&amp;')
      .replace(/</g, '&lt;')
      .replace(/>/g, '&gt;')
      .replace(/"/g, '&quot;')
      .replace(/'/g, '&#39;');
  }

  /** 2026-12-18 09:30:00 -> 2026-12-18 */
  function formatDate(value) {
    if (!value) return '';
    return String(value).slice(0, 10);
  }

  function formatDateTime(value) {
    if (!value) return '';
    return String(value).slice(0, 16);
  }

  function query(name) {
    var search = new URLSearchParams(location.search);
    return search.get(name) || '';
  }

  /** 以当前查询参数为基础，合并变化项后跳转 */
  function buildUrl(page, overrides) {
    var params = {
      category: query('category'),
      tag: query('tag'),
      keyword: query('keyword'),
      page: page
    };
    Object.keys(overrides || {}).forEach(function (key) {
      params[key] = overrides[key];
    });
    var search = new URLSearchParams();
    Object.keys(params).forEach(function (key) {
      if (params[key] !== '' && params[key] !== undefined && params[key] !== null) {
        search.set(key, params[key]);
      }
    });
    var qs = search.toString();
    return location.pathname + (qs ? '?' + qs : '');
  }

  window.MiniWp = {
    API_BASE: API_BASE,
    get: get,
    post: post,
    resolveUrl: resolveUrl,
    escapeHtml: escapeHtml,
    formatDate: formatDate,
    formatDateTime: formatDateTime,
    query: query,
    buildUrl: buildUrl
  };
})(window);
