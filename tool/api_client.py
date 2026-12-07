#!/usr/bin/env python3
# -*- coding: utf-8 -*-
import json
import sys
import urllib.error
import urllib.request

if hasattr(sys.stdout, "reconfigure"):
    sys.stdout.reconfigure(encoding="utf-8")

BASE = "http://127.0.0.1:8080"
PATH = "/api/articles"

# (method, path, body, expected_status)
CASES = [
    ("POST", "", {"title": "我的标题", "content": "我的内容"}, 200),
]


def send(method, url, body):
    data = json.dumps(body, ensure_ascii=False).encode() if body is not None else None
    req = urllib.request.Request(url, data=data, method=method.upper())
    if data:
        req.add_header("Content-Type", "application/json")
    try:
        with urllib.request.urlopen(req, timeout=5) as r:
            return r.status, r.read().decode()
    except urllib.error.HTTPError as e:
        return e.code, e.read().decode()
    except Exception as e:
        return None, str(e)


def main():
    passed = 0
    for i, (method, path, body, exp) in enumerate(CASES, 1):
        url = BASE + PATH + path
        status, text = send(method, url, body)

        allowed = exp if isinstance(exp, (list, tuple, set)) else [exp]
        ok = (exp is None) or (status in allowed)
        if ok:
            passed += 1

        # 格式化输出
        p = path if path else "/"
        tag = "PASS" if ok else "FAIL"

        # 压缩 JSON 为单行
        try:
            resp_text = json.dumps(json.loads(text), ensure_ascii=False)
        except Exception:
            resp_text = text

        # 对齐控制: 01 POST /          PASS  200
        print(f"{i:02d} {method:<6} {p:<12} {tag:<5} {str(status):<4} {resp_text}")

    print(f"\n{passed}/{len(CASES)} 通过")


if __name__ == "__main__":
    main()