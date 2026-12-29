"""端到端流程：管理端登录 → 新建并发布文章 → 前台展示 → 前台评论 → 后台审核 → 前台可见 → 清理数据。"""
import json
import sys
import urllib.parse
import urllib.request
from playwright.sync_api import sync_playwright

ADMIN = "http://localhost:9725"
WEB = "http://127.0.0.1:5500"
API = "http://localhost:8088"
OUT = sys.argv[1] if len(sys.argv) > 1 else "."

TITLE = "端到端测试文章：从后台到前台"
SLUG = "e2e-demo-post"
COMMENT = "这是一条 E2E 评论，用来验证审核后在前台可见。"

errors = []


def shot(page, name):
    page.wait_for_timeout(800)
    page.screenshot(path=f"{OUT}/{name}.png")
    print("shot:", name)


def api(method, path, token=None, body=None):
    req = urllib.request.Request(API + path, method=method)
    req.add_header("Content-Type", "application/json")
    if token:
        req.add_header("Authorization", "Bearer " + token)
    data = json.dumps(body).encode("utf-8") if body is not None else None
    with urllib.request.urlopen(req, data) as resp:
        return json.loads(resp.read().decode("utf-8"))


def select_in_modal(page, label, option, keep_open=False):
    item = page.locator(".n-modal .n-form-item").filter(has_text=label).first
    item.locator(".n-select").click()
    page.wait_for_timeout(400)
    page.locator(".n-base-select-option").filter(has_text=option).first.click()
    page.wait_for_timeout(300)
    if not keep_open:
        # 点表单标签收起下拉，避免 Escape 把整个弹窗关掉
        page.locator(".n-modal .n-form-item-label").first.click()
        page.wait_for_timeout(200)


# 先清理上一次可能残留的测试数据
token0 = api("POST", "/auth/login", body={"userName": "admin", "password": "admin123"})["data"]["token"]
for old in api("GET", "/admin/posts?page=1&size=100&keyword=" + urllib.parse.quote("端到端"), token=token0)["data"]["records"]:
    api("DELETE", f"/admin/posts/{old['id']}", token=token0)
    print("pre-cleanup post:", old["id"], old["slug"])

with sync_playwright() as p:
    browser = p.chromium.launch(channel="chrome", headless=True)
    ctx = browser.new_context(viewport={"width": 1440, "height": 900}, locale="zh-CN")
    page = ctx.new_page()
    page.on("console", lambda m: errors.append(f"[console.{m.type}] {m.text}") if m.type == "error" else None)
    page.on("pageerror", lambda e: errors.append(f"[pageerror] {e}"))

    # 1. 登录后台
    page.goto(ADMIN + "/", wait_until="networkidle")
    page.fill('input[placeholder="请输入用户名"]', "admin")
    page.fill('input[placeholder="请输入密码"]', "admin123")
    page.click("button:has-text('确认')")
    page.wait_for_url("**/home", timeout=20000)
    page.wait_for_timeout(1500)
    print("step1 login ok, url =", page.url)

    # 2. 新建文章
    page.goto(ADMIN + "/cms/post", wait_until="networkidle")
    page.wait_for_timeout(1200)
    page.click("button:has-text('新建文章')")
    page.wait_for_selector(".n-modal", timeout=8000)
    page.fill('.n-modal input[placeholder="文章标题"]', TITLE)
    page.fill('.n-modal input[placeholder^="URL 别名"]', SLUG)
    select_in_modal(page, "分类", "技术笔记")
    select_in_modal(page, "标签", "SpringBoot", keep_open=True)
    page.locator(".n-modal .n-form-item-label").first.click()
    page.wait_for_timeout(300)
    page.fill('.n-modal textarea[placeholder="留空会自动截取正文前 120 字"]', "通过管理端创建，用于验证发布链路。")
    page.fill(
        '.n-modal textarea[placeholder^="支持 HTML 片段"]',
        "<p>这是通过管理端创建的文章。</p><h3>验证点</h3><p>后台保存后，前台应能立即看到。</p>",
    )
    page.locator(".n-modal .n-radio-button").filter(has_text="发布").click()
    shot(page, "e1-post-form")
    page.locator(".n-modal button").filter(has_text="保存").click()
    page.wait_for_selector(".n-message", timeout=8000)
    print("step2 create post message:", page.locator(".n-message").first.inner_text())
    page.wait_for_timeout(1500)
    assert page.locator(".n-data-table-td").filter(has_text=TITLE).count() > 0, "新建的文章没有出现在列表里"
    shot(page, "e2-post-list")

    # 3. 前台展示
    page.goto(WEB + "/index.html", wait_until="networkidle")
    page.wait_for_selector(".post-card", timeout=15000)
    page.wait_for_timeout(800)
    titles = page.locator(".post-card h2").all_inner_texts()
    print("step3 front cards:", titles)
    assert any(TITLE in t for t in titles), "新发布的文章没有出现在前台列表"
    page.goto(WEB + "/post.html?slug=" + SLUG, wait_until="networkidle")
    page.wait_for_selector(".article", timeout=15000)
    assert TITLE in page.locator(".article-head h1").inner_text()
    print("step3 front detail ok")
    shot(page, "e3-front-post")

    # 4. 前台提交评论
    page.fill("#c-author", "E2E 评论员")
    page.fill("#c-email", "e2e@example.com")
    page.fill("#c-content", COMMENT)
    page.click("#comment-submit")
    page.wait_for_timeout(2000)
    print("step4 comment submit:", page.locator("#comment-msg").inner_text())
    assert "审核" in page.locator("#comment-msg").inner_text()

    # 5. 后台审核通过
    page.goto(ADMIN + "/cms/comment", wait_until="networkidle")
    page.wait_for_timeout(1800)
    row = page.locator(".n-data-table-tr").filter(has_text="E2E 评论员").first
    row.wait_for(timeout=8000)
    shot(page, "e4-comment-list")
    row.locator("button").filter(has_text="通过").click()
    page.wait_for_selector(".n-message", timeout=8000)
    print("step5 audit message:", page.locator(".n-message").first.inner_text())
    page.wait_for_timeout(1200)

    # 6. 前台评论可见
    page.goto(WEB + "/post.html?slug=" + SLUG, wait_until="networkidle")
    page.wait_for_selector(".comment", timeout=15000)
    page.wait_for_timeout(800)
    assert COMMENT in page.locator(".comment-list").inner_text(), "审核通过的评论没有出现在前台"
    print("step6 comment visible on front, count =", page.locator(".comment").count())
    shot(page, "e5-front-comment")

    browser.close()

# 7. 清理测试数据（直接调接口）
token = api("POST", "/auth/login", body={"userName": "admin", "password": "admin123"})["data"]["token"]
posts = api("GET", "/admin/posts?page=1&size=100&keyword=" + urllib.parse.quote("端到端"), token=token)["data"]["records"]
for post in posts:
    api("DELETE", f"/admin/posts/{post['id']}", token=token)
    print("cleanup post:", post["id"], post["title"])

print("---- ERRORS ----")
for e in errors:
    print(e)
print("total console errors:", len(errors))
