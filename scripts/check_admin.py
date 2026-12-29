"""用 Playwright 验证管理端：登录 → 工作台 → 各管理页，收集控制台错误并截图。"""
import sys
from playwright.sync_api import sync_playwright

BASE = sys.argv[2] if len(sys.argv) > 2 else "http://localhost:9527"
OUT = sys.argv[1] if len(sys.argv) > 1 else "."

errors = []


def shot(page, name):
    page.wait_for_timeout(1200)
    page.screenshot(path=f"{OUT}/{name}.png", full_page=False)
    print("shot:", name, "->", page.url)


with sync_playwright() as p:
    browser = p.chromium.launch(channel="chrome", headless=True)
    ctx = browser.new_context(viewport={"width": 1440, "height": 900}, locale="zh-CN")
    page = ctx.new_page()
    page.on("console", lambda m: errors.append(f"[console.{m.type}] {m.text}") if m.type == "error" else None)
    page.on("pageerror", lambda e: errors.append(f"[pageerror] {e}"))

    page.goto(BASE + "/", wait_until="networkidle")
    page.wait_for_timeout(1500)
    shot(page, "01-login")

    # 登录页表单
    page.fill('input[placeholder="请输入用户名"]', "admin")
    page.fill('input[placeholder="请输入密码"]', "admin123")
    page.click("button:has-text('确认')")
    page.wait_for_timeout(4000)
    shot(page, "02-home")

    for path, name in [
        ("/cms/post", "03-post"),
        ("/cms/category", "04-category"),
        ("/cms/tag", "05-tag"),
        ("/cms/comment", "06-comment"),
        ("/cms/media", "07-media"),
        ("/cms/user", "08-user"),
        ("/cms/setting", "09-setting"),
    ]:
        page.goto(BASE + path, wait_until="networkidle")
        page.wait_for_timeout(1800)
        shot(page, name)

    # 文章页打开新建弹窗
    page.goto(BASE + "/cms/post", wait_until="networkidle")
    page.wait_for_timeout(1500)
    page.click("button:has-text('新建文章')")
    page.wait_for_timeout(1000)
    shot(page, "10-post-modal")

    browser.close()

print("---- ERRORS ----")
for e in errors:
    print(e)
print("total errors:", len(errors))
