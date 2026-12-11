#!/usr/bin/env python3
# -*- coding: utf-8 -*-
import json
import sys
import urllib.request

if hasattr(sys.stdout, "reconfigure"):
    sys.stdout.reconfigure(encoding="utf-8")

# 你要发的内容在这里改
# GET POST PUT PATCH DELETE
METHOD = "GET"
URL    = "http://127.0.0.1:8080/api/articles/rankings/top10"
BODY   = None

# 1. 构造请求
data = json.dumps(BODY, ensure_ascii=False).encode()
req = urllib.request.Request(URL, data=data, method=METHOD)
req.add_header("Content-Type", "application/json")

# 2. 发送并打印
try:
    with urllib.request.urlopen(req) as res:
        print(res.read().decode())
except urllib.error.HTTPError as e:
    # 拦截 4xx/5xx 的响应，把后端的真实返回打印出来
    print(e.read().decode())