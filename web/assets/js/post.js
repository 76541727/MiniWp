/* 文章详情 + 评论提交 */
(function () {
  'use strict';

  var api = window.MiniWp;
  var layout = window.MiniWpLayout;
  var currentPost = null;

  function renderArticle(post) {
    var tags = (post.tags || [])
      .map(function (tag) {
        return (
          '<a href="index.html?tag=' + encodeURIComponent(tag.slug) + '">#' + api.escapeHtml(tag.name) + '</a>'
        );
      })
      .join('');
    var cover = post.cover
      ? '<img class="article-cover" src="' + api.escapeHtml(api.resolveUrl(post.cover)) + '" alt="' + api.escapeHtml(post.title) + '">'
      : '';
    var category = post.categoryName
      ? '<a class="badge" href="index.html?category=' + encodeURIComponent(post.categorySlug) + '">' +
        api.escapeHtml(post.categoryName) + '</a>'
      : '';
    var top = post.isTop ? '<span class="badge top">置顶</span>' : '';

    document.getElementById('article-slot').innerHTML =
      '<article class="article">' +
        '<header class="article-head">' +
          '<div class="post-meta">' + top + category +
            (post.authorName ? '<span>作者 ' + api.escapeHtml(post.authorName) + '</span>' : '') +
          '</div>' +
          '<h1>' + api.escapeHtml(post.title) + '</h1>' +
          '<div class="article-meta">' +
            '<span>' + api.formatDateTime(post.publishedAt || post.createdAt) + '</span>' +
            '<span>' + (post.viewCount || 0) + ' 次阅读</span>' +
            '<span>' + (post.commentCount || 0) + ' 条评论</span>' +
          '</div>' +
        '</header>' +
        cover +
        '<div class="article-content">' + (post.content || '<p>（暂无正文）</p>') + '</div>' +
        (tags ? '<div class="article-tags">' + tags + '</div>' : '') +
      '</article>' +
      '<a class="back-link" href="index.html">← 返回文章列表</a>';
  }

  function commentNode(item) {
    var initial = (item.author || '?').trim().charAt(0).toUpperCase();
    var children = (item.children || []).map(commentNode).join('');
    return (
      '<div class="comment" data-id="' + item.id + '">' +
        '<div class="head">' +
          '<span class="avatar">' + api.escapeHtml(initial) + '</span>' +
          '<span class="who">' + api.escapeHtml(item.author || '匿名') + '</span>' +
          '<span class="when">' + api.formatDateTime(item.createdAt) + '</span>' +
        '</div>' +
        '<p class="text">' + api.escapeHtml(item.content || '') + '</p>' +
        (children ? '<div class="children">' + children + '</div>' : '') +
      '</div>'
    );
  }

  function countComments(list) {
    var total = 0;
    (list || []).forEach(function (item) {
      total += 1 + countComments(item.children || []);
    });
    return total;
  }

  function loadComments() {
    if (!currentPost) return;
    api
      .get('/api/public/comments', { postId: currentPost.id })
      .then(function (list) {
        var total = countComments(list);
        document.getElementById('comments-title').textContent = '评论（' + total + '）';
        document.getElementById('comment-list').innerHTML = total
          ? list.map(commentNode).join('')
          : '<div class="empty"><strong>还没有评论</strong>来抢个沙发吧。</div>';
        document.getElementById('comments').hidden = false;
      })
      .catch(function (err) {
        document.getElementById('comments').hidden = false;
        document.getElementById('comment-list').innerHTML =
          '<div class="empty"><strong>评论加载失败</strong>' + api.escapeHtml(err.message) + '</div>';
      });
  }

  function bindCommentForm() {
    var form = document.getElementById('comment-form');
    var msg = document.getElementById('comment-msg');
    var submit = document.getElementById('comment-submit');

    form.addEventListener('submit', function (event) {
      event.preventDefault();
      if (!currentPost) return;
      var author = document.getElementById('c-author').value.trim();
      var email = document.getElementById('c-email').value.trim();
      var content = document.getElementById('c-content').value.trim();

      if (!author) {
        showMsg('err', '请填写昵称');
        return;
      }
      if (!content) {
        showMsg('err', '评论内容不能为空');
        return;
      }

      submit.disabled = true;
      submit.textContent = '提交中…';
      api
        .post('/api/public/comments', {
          postId: currentPost.id,
          author: author,
          email: email,
          content: content
        })
        .then(function (data) {
          if (data.needAudit) {
            showMsg('ok', '评论已提交，审核通过后会显示在这里。');
          } else {
            showMsg('ok', '评论发表成功。');
            loadComments();
          }
          document.getElementById('c-content').value = '';
        })
        .catch(function (err) {
          showMsg('err', err.message || '提交失败，请稍后再试');
        })
        .then(function () {
          submit.disabled = false;
          submit.textContent = '提交评论';
        });
    });
  }

  function showMsg(type, text) {
    var msg = document.getElementById('comment-msg');
    msg.className = 'form-msg ' + type;
    msg.textContent = text;
  }

  function boot() {
    var slug = api.query('slug');
    if (!slug) {
      document.getElementById('article-slot').innerHTML =
        '<div class="empty"><strong>缺少文章参数</strong>请从首页进入文章。</div>';
      return;
    }

    layout.loadCommon().then(function (common) {
      layout.renderHeader(common.settings, common.menus);
      layout.renderFooter(common.settings);

      api
        .get('/api/public/posts/' + encodeURIComponent(slug))
        .then(function (post) {
          currentPost = post;
          document.title = post.title + ' - ' + (common.settings.site_title || 'MiniWp');
          renderArticle(post);
          loadComments();
          bindCommentForm();
        })
        .catch(function (err) {
          document.getElementById('article-slot').innerHTML =
            '<div class="empty"><strong>文章打开失败</strong>' + api.escapeHtml(err.message) +
            '<p><a class="back-link" href="index.html">← 返回首页</a></p></div>';
        });
    });
  }

  document.addEventListener('DOMContentLoaded', boot);
})();
