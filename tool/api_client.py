#!/usr/bin/env python3
# -*- coding: utf-8 -*-
import json
import sys
import urllib.request

if hasattr(sys.stdout, "reconfigure"):
    sys.stdout.reconfigure(encoding="utf-8")

# 你要发的内容在这里改
METHOD = "POST"
URL    = "http://127.0.0.1:8080/api/articles"
BODY   = {"title": "Java并发编程", "content": "线程池原理"}

# 1. 构造请求
data = json.dumps(BODY, ensure_ascii=False).encode()
req = urllib.request.Request(URL, data=data, method=METHOD)
req.add_header("Content-Type", "application/json")

# 2. 发送并打印
print(f"{METHOD} {URL}")
with urllib.request.urlopen(req) as res:
    print(json.dumps(json.loads(res.read().decode()), ensure_ascii=False, indent=2))