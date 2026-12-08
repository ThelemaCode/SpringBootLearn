
# Day2：高并发与防御实战 - 核心指导思想

## 一、核心数据与非核心数据的判断方式
*   **核心数据**：出错会导致重大生产事故、赔钱或担责（如订单、资金、文章正文）。
*   **非核心数据**：出错只会降低用户体验，不影响业务大局（如点赞数、阅读量、榜单）。
*   **设计原则**：核心数据保安全（强一致），非核心数据保性能（用 Redis 异步妥协）。

## 二、流量控制（前后端与安全的核心之一）
*   **根本目的**：让海量请求不会压垮相对脆弱的底层服务（把洪峰变为细流）。
*   **操作成本排序**：`数据库操作` >> `Redis / 消息队列` > `常规代码逻辑`。
*   **核心准则**：让“贵”的操作尽可能少执行，把压力挡在廉价的内存和代码层。

---

## 三、实例 1：核心数据的流量控制（以“发布文章”为例）
**思路**：核心数据必须落库。但在高并发下，不能把海量 `INSERT` 直接砸给 MySQL。必须在入口处进行拦截或排队。

**代码落地（路由层限流 + 服务层直接入库）**：
```java
// 路由层：利用基础代码逻辑做第一波廉价拦截
@RestController
@RequestMapping("/api/articles")
public class ArticleController {
    
    @PostMapping
    public Result<Article> createArticle(@Valid @RequestBody ArticleCreateRequest request) {
        // 【流量控制】：核心写操作，采用简单的令牌桶/计数器限流（这里伪代码示意）
        if (!rateLimiter.tryAcquire()) {
            return Result.error(429, "发帖太频繁，请稍后再试"); 
        }
        // 通过限流后，才进入服务层落库
        return Result.success(articleService.createArticle(request));
    }
}

// 服务层：核心数据必须强一致落库，不用 Redis 兜底
@Service
public class ArticleService {
    @Transactional
    public Article createArticle(ArticleCreateRequest request) {
        Article article = new Article();
        // ... 赋值 ...
        // 【昂贵操作】：必须同步写库，保证核心数据绝不丢失
        // 如果昂贵操作，数据量也大，可以考虑使用消息队列
        return articleRepository.save(article);
    }
}
```

---

## 四、实例 2：非核心数据的流量控制（以“点赞与热榜”为例）
**思路**：点赞是高频非核心数据。如果每次点赞都操作数据库，行锁竞争会打死 MySQL。必须在服务层用 Redis 挡住所有流量，异步慢慢落库。

**代码落地（服务层纯内存操作 + 异步批量落库）**：
```java
// 服务层：纯 Redis 操作，极速响应，绝不碰 DB
@Service
public class ArticleService {
    public Integer toggleLike(Long id) {
        // 【廉价操作】：扛住所有并发的写压力
        Long currentLikes = stringRedisTemplate.opsForHash().increment("article:likes", id.toString(), 1);
        // 更新 ZSet 榜单
        stringRedisTemplate.opsForZSet().add("article:ranking", id.toString(), currentLikes * 5);
        return currentLikes.intValue();
    }
}

// 异步落库：用定时任务合并写操作，保护 DB
@Component
public class LikeSyncTask {
    @Scheduled(fixedRate = 10000) // 每 10 秒执行一次
    public void syncLikesToDb() {
        // 【昂贵操作被大幅降频】：把 10 秒内成千上万次点赞，合并成几十次 Update
        Map<Object, Object> likesMap = stringRedisTemplate.opsForHash().entries("article:likes");
        for (Map.Entry<Object, Object> entry : likesMap.entrySet()) {
            // 批量更新到 MySQL...
        }
    }
}
```

---

## 五、路由层（Controller）最佳实践
*   **定位**：第一层的初步过滤，但**倾向不在此处写复杂的业务过滤**。
*   **核心职责**：收包、参数基础校验（如分页边界拦截）、把服务层返回的数据包装为统一的标准化格式（`Result<T>`）。
*   **原则**：保持路由层轻薄。

**代码落地**：
```java
@GetMapping
public Result<Page<Article>> getAllArticles(
        @RequestParam(defaultValue = "1") int page,
        @RequestParam(defaultValue = "10") int size) {
    // 【廉价过滤】：边界拦截，防止 OOM 打穿下层
    if (page <= 0) page = 1;
    if (size > 50 || size <= 0) size = 50;
    
    // 【标准包装】：统一响应格式
    return Result.success(articleService.getAllArticles(page, size));
}
```

## 六、服务层（Service）最佳实践
*   **定位**：核心的过滤与业务逻辑处理层。
*   **核心职责**：
    *   **安全防御**：布隆过滤器拦截无效请求、空值缓存防穿透。
    *   **性能优化**：旁路缓存（读写 Redis）、高频写操作纯内存化。
    *   **一致性保障**：必要时使用事务。

**代码落地**：
```java
public Article getArticleById(Long id) {
    // 【安全过滤】：布隆过滤器快速拦截绝对不存在的 ID，保护 DB
    if (!bloomFilterService.mightContain(id)) {
        throw new ArticleNotFoundException("找不到文章");
    }
    
    // 【性能优化】：旁路缓存模式
    String cacheKey = "article:detail:" + id;
    Article cached = (Article) redisTemplate.opsForValue().get(cacheKey);
    if (cached != null) return cached;

    // 只有缓存没命中，才查库
    Article article = articleRepository.findById(id).orElse(null);
    if (article != null) {
        redisTemplate.opsForValue().set(cacheKey, article, 30, TimeUnit.MINUTES);
    }
    return article;
}
```
