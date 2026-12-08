import concurrent.futures
import urllib.request
import random
import time

# 你的接口
URL = "http://127.0.0.1:8080/api/articles/{}"

def attack(thread_id):
    # 随机生成不存在的 ID（比如 100万 到 200万 之间）
    fake_id = random.randint(1000000, 2000000)
    req = urllib.request.Request(URL.format(fake_id), method="GET")

    try:
        with urllib.request.urlopen(req) as res:
            return res.status
    except urllib.error.HTTPError as e:
        return e.code
    except Exception as e:
        return "ERR"

def start_attack():
    print("开始模拟缓存穿透攻击（1000次随机ID请求）...")
    start = time.time()

    # 开 50 个线程，发 1000 个请求
    with concurrent.futures.ThreadPoolExecutor(max_workers=50) as executor:
        results = list(executor.map(attack, range(1000)))

    end = time.time()
    print(f"攻击结束！总耗时: {end - start:.2f} 秒")
    print(f"QPS: {1000 / (end - start):.2f}")

    # 统计状态码
    from collections import Counter
    print("返回状态码统计:", Counter(results))

if __name__ == "__main__":
    start_attack()