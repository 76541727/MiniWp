"""后端接口冒烟：分类/标签/用户/设置/评论审核 及权限校验。"""
import json
import urllib.error
import urllib.parse
import urllib.request

API = "http://localhost:8088"
fails = []


def call(method, path, token=None, body=None):
    data = json.dumps(body).encode("utf-8") if body is not None else None
    req = urllib.request.Request(API + path, data=data, method=method)
    req.add_header("Content-Type", "application/json")
    if token:
        req.add_header("Authorization", "Bearer " + token)
    try:
        with urllib.request.urlopen(req) as resp:
            return json.loads(resp.read().decode("utf-8"))
    except urllib.error.HTTPError as e:
        return {"code": str(e.code), "msg": e.read().decode("utf-8", "ignore"), "data": None}


def check(name, cond, extra=""):
    print(("PASS " if cond else "FAIL ") + name + (f" -> {extra}" if extra and not cond else ""))
    if not cond:
        fails.append(name)


admin = call("POST", "/auth/login", body={"userName": "admin", "password": "admin123"})["data"]["token"]
editor = call("POST", "/auth/login", body={"userName": "editor", "password": "editor123"})["data"]["token"]
author = call("POST", "/auth/login", body={"userName": "author", "password": "author123"})["data"]["token"]

# 登录失败
check("错误密码被拒绝", call("POST", "/auth/login", body={"userName": "admin", "password": "bad"})["code"] != "0000")

# 权限
check("编辑不能访问用户管理", call("GET", "/admin/users", editor)["code"] == "403")
check("作者不能访问站点设置保存", call("PUT", "/admin/settings", author, {"icp": "x"})["code"] == "403")
r = call("PUT", "/admin/posts/1", author, {"title": "越权修改"})
check("作者不能改他人文章", r["code"] != "0000", r)
check("无 token 被拦截", call("GET", "/admin/posts")["code"] == "8888")

# 分类
cid = call("POST", "/admin/categories", admin, {"name": "冒烟分类", "slug": "smoke-cat", "description": "临时", "sort": 9})["data"]
check("新建分类", isinstance(cid, int) and cid > 0, cid)
check("分类别名重复被拒", call("POST", "/admin/categories", admin, {"name": "重复", "slug": "smoke-cat"})["code"] != "0000")
check("更新分类", call("PUT", f"/admin/categories/{cid}", admin, {"name": "冒烟分类2", "slug": "smoke-cat", "sort": 8})["code"] == "0000")
check("删除分类", call("DELETE", f"/admin/categories/{cid}", admin)["code"] == "0000")
check("删除有文章的分类被拒", call("DELETE", "/admin/categories/1", admin)["code"] != "0000")

# 标签
tid = call("POST", "/admin/tags", admin, {"name": "冒烟标签", "slug": "smoke-tag"})["data"]
check("新建标签", isinstance(tid, int) and tid > 0, tid)
check("删除标签", call("DELETE", f"/admin/tags/{tid}", admin)["code"] == "0000")
check("删除使用中的标签被拒", call("DELETE", "/admin/tags/1", admin)["code"] != "0000")

# 用户
uid = call("POST", "/admin/users", admin, {"username": "smoke_user", "password": "smoke123", "nickname": "冒烟", "role": "EDITOR", "email": "smoke@example.com"})["data"]
check("新建用户", isinstance(uid, int) and uid > 0, uid)
check("新建的用户可登录", call("POST", "/auth/login", body={"userName": "smoke_user", "password": "smoke123"})["code"] == "0000")
check("更新用户（不改密码）", call("PUT", f"/admin/users/{uid}", admin, {"username": "smoke_user", "nickname": "冒烟2", "role": "AUTHOR", "status": 1})["code"] == "0000")
check("禁用用户后不能登录", (call("PUT", f"/admin/users/{uid}", admin, {"username": "smoke_user", "nickname": "冒烟2", "role": "AUTHOR", "status": 0})["code"] == "0000") and call("POST", "/auth/login", body={"userName": "smoke_user", "password": "smoke123"})["code"] != "0000")
check("删除用户", call("DELETE", f"/admin/users/{uid}", admin)["code"] == "0000")
check("不能删除自己", call("DELETE", "/admin/users/1", admin)["code"] != "0000")

# 设置
check("保存设置", call("PUT", "/admin/settings", admin, {"icp": "鄂ICP备00000000号"})["data"].get("icp") == "鄂ICP备00000000号")
check("公开设置能读到", call("GET", "/api/public/settings")["data"].get("icp") == "鄂ICP备00000000号")
call("PUT", "/admin/settings", admin, {"icp": ""})
check("设置已还原", call("GET", "/api/public/settings")["data"].get("icp") == "")

# 评论：提交 → 拒绝 → 删除
sub = call("POST", "/api/public/comments", body={"postId": 3, "author": "冒烟评论员", "email": "smoke@example.com", "content": "冒烟测试评论"})
check("提交评论", sub["code"] == "0000" and sub["data"]["needAudit"] is True, sub)
c_id = sub["data"]["id"]
check("待审评论前台不可见", "冒烟测试评论" not in json.dumps(call("GET", "/api/public/comments?postId=3"), ensure_ascii=False))
check("后台审核通过", call("PUT", f"/admin/comments/{c_id}/status", admin, {"status": "approved"})["code"] == "0000")
check("通过后前台可见", "冒烟测试评论" in json.dumps(call("GET", "/api/public/comments?postId=3"), ensure_ascii=False))
check("拒绝评论", call("PUT", f"/admin/comments/{c_id}/status", admin, {"status": "rejected"})["code"] == "0000")
check("拒绝后前台不可见", "冒烟测试评论" not in json.dumps(call("GET", "/api/public/comments?postId=3"), ensure_ascii=False))
check("删除评论", call("DELETE", f"/admin/comments/{c_id}", admin)["code"] == "0000")
check("评论数未被误改", call("GET", "/admin/posts/3", admin)["data"]["commentCount"] == 0)

# 公开查询
q = call("GET", "/api/public/posts?page=1&size=10&category=tech")["data"]
check("分类筛选", q["total"] == 2 and all(x["categorySlug"] == "tech" for x in q["records"]), q["total"])
q = call("GET", "/api/public/posts?page=1&size=10&tag=" + urllib.parse.quote("mysql"))["data"]
check("标签筛选", q["total"] == 2, q["total"])
q = call("GET", "/api/public/posts?page=1&size=10&keyword=" + urllib.parse.quote("索引"))["data"]
check("关键词筛选", q["total"] >= 1, q["total"])
check("详情不存在时报错", call("GET", "/api/public/posts/not-exists")["code"] != "0000")
check("草稿不对外公开", call("GET", "/api/public/posts/soybean-admin-integration-notes")["code"] != "0000")
check("刷新令牌可用", call("POST", "/auth/refreshToken", body={"refreshToken": call("POST", "/auth/login", body={"userName": "admin", "password": "admin123"})["data"]["refreshToken"]})["code"] == "0000")

print("FAILED:", fails if fails else "none")
