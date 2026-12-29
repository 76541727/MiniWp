"""用 Playwright 验证 HTML5 前台：列表 → 筛选 → 详情 → 提交评论。"""
import sys
from playwright.sync_api import sync_playwright

BASE = "http://127.0.0.1:5500"
OUT = sys.argv[1] if len(sys.argv) > 1 else "."

errors = []


def shot(page, name):
    page.wait_for_timeout(1000)
    page.screenshot(path=f"{OUT}/{name}.png", full_page=True)
    print("shot:", name, "->", page.url)


with sync_playwright() as p:
    browser = p.chromium.launch(channel="chrome", headless=True)
    ctx = browser.new_context(viewport={"width": 1280, "height": 900}, locale="zh-CN")
    page = ctx.new_page()
    page.on("console", lambda m: errors.append(f"[console.{m.type}] {m.text}") if m.type == "error" else None)
    page.on("pageerror", lambda e: errors.append(f"[pageerror] {e}"))

    page.goto(BASE + "/index.html", wait_until="networkidle")
    page.wait_for_selector(".post-card", timeout=15000)
    print("cards:", page.locator(".post-card").count())
    shot(page, "w1-home")

    # 分类筛选
    page.click("#category-chips a.chip:has-text('数据库')")
    page.wait_for_load_state("networkidle")
    page.wait_for_timeout(1500)
    print("after category filter url:", page.url, "cards:", page.locator(".post-card").count())
    shot(page, "w2-category")

    # 回到全部，进第一篇文章
    page.goto(BASE + "/index.html", wait_until="networkidle")
    page.wait_for_selector(".post-card")
    page.click(".post-card h2 a")
    page.wait_for_load_state("networkidle")
    page.wait_for_selector(".article", timeout=15000)
    print("detail title:", page.locator(".article-head h1").inner_text())
    print("comments:", page.locator(".comment").count())
    shot(page, "w3-post")

    # 提交一条评论
    page.fill("#c-author", "自动化测试员")
    page.fill("#c-email", "tester@example.com")
    page.fill("#c-content", "这是一条来自端到端测试的评论，用于验证提交与审核流程。")
    page.click("#comment-submit")
    page.wait_for_timeout(2000)
    print("comment msg:", page.locator("#comment-msg").inner_text())
    shot(page, "w4-comment")

    browser.close()

print("---- ERRORS ----")
for e in errors:
    print(e)
print("total errors:", len(errors))
