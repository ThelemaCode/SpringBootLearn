package io.github.thelemacode.springbootlearning.day2.service;


import io.github.thelemacode.springbootlearning.day2.common.Result;
import io.github.thelemacode.springbootlearning.day2.dto.ArticleCreateRequest;
import io.github.thelemacode.springbootlearning.day2.exception.ArticleNotFoundException;
import io.github.thelemacode.springbootlearning.day2.model.Article;
import io.github.thelemacode.springbootlearning.day2.repository.ArticleRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Sort;
import org.springframework.data.redis.core.ReactiveRedisOperations;
import org.springframework.data.redis.core.RedisTemplate;
import org.springframework.data.redis.core.StringRedisTemplate;
import org.springframework.data.redis.core.ValueOperations;
import org.springframework.stereotype.Service;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestParam;

import java.time.Duration;
import java.util.*;
import java.util.concurrent.TimeUnit;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
public class ArticleService {

    private final RedisTemplate<String, Object> redisTemplate;
    private StringRedisTemplate stringRedisTemplate;

    private final ArticleRepository articleRepository;
    private final BloomFilterService bloomFilterService;

    private static final String ARTICLE_CACHE_KEY = "article:";

    private static final String LIKES_KEY = "article:likes";
    private static final String RANKING_KEY = "article:hot_ranking";

    /**核心数据，这个操作的结果必须落盘，出错后果是重大生产事故，要赔钱的*/
    public Article createArticle(ArticleCreateRequest request) {
        Article article = new Article();
        article.setTitle(request.getTitle());
        article.setContent(request.getContent());
        article.setLikes(0);
        article.setComments(0);
        article.setHotScore(0);


        // 落盘
        Article saved = articleRepository.save(article);

        // 保存到数据库后，立刻加进布隆过滤器
        bloomFilterService.add(saved.getId());

        // 返回到前端
        return saved;
    }


    public Article getArticleById(Long id) {
        // 旁路缓存模式 + 布隆过滤器

        // 1. 先问布隆过滤器，它说没有，绝对没有，直接打回！
        if (!bloomFilterService.mightContain(id)) {
            throw new ArticleNotFoundException("找不到 ID 为 " + id + " 的文章");
        }

        // 查看缓存有没有
        // 如果 config有写，会自动反序列化。
        String key = ARTICLE_CACHE_KEY + id;

        Article a = (Article) redisTemplate.opsForValue().get(key);
        if (a == null) {
            // 缓存命中
            return  a;
        }

        // 访问数据库来查找
        Article article = articleRepository.findById(id).orElseThrow(() -> new ArticleNotFoundException("找不到 ID 为 " + id + " 的文章"));

        // 存入 Redis（直接传 article 对象，配合你刚配好的 Jackson 序列化器，完美解决）
        redisTemplate.opsForValue().set(key, article, 30, TimeUnit.MINUTES);

        return article;
    }


    public Page<Article> getAllArticles(int page, int size) {
        PageRequest pageRequest = PageRequest.of(page - 1, size, Sort.by("id").descending());
        return articleRepository.findAll(pageRequest);
    }


    /** 非核心数据：纯 Redis 操作，极速响应，异步落库 */
    public Integer toggleLike(Long id) {
        // 1. 确保文章存在
        Article article = getArticleById(id);
        String idStr = String.valueOf(id);

        // 2. 用 StringRedisTemplate 做纯数字自增（避免 JSON 序列化报错）
        Long currentLikes = stringRedisTemplate.opsForHash().increment(LIKES_KEY, idStr, 1);

        // 防御性编程：保证点赞数不为负
        if (currentLikes < 0) {
            stringRedisTemplate.opsForHash().put(LIKES_KEY, idStr, "0");
            currentLikes = 0L;
        }

        // 3. 更新 Redis 榜单分数（用 StringRedisTemplate 操作 ZSet）
        int views = article.getViews() != null ? article.getViews() : 0;
        int comments = article.getComments() != null ? article.getComments() : 0;
        double newScore = views + (currentLikes * 5) + (comments * 10.0);
        stringRedisTemplate.opsForZSet().add(RANKING_KEY, idStr, newScore);

        // 4. 删除详情缓存，防止用户刷新时看到旧的点赞数
        redisTemplate.delete(ARTICLE_CACHE_KEY + id);

        return currentLikes.intValue();
    }

    public List<Article> getTop10() {
        // 1. 从 Redis 获取分数最高的前 10 个文章 ID（用 stringRedisTemplate 避免序列化坑）
        Set<String> topIds = stringRedisTemplate.opsForZSet().reverseRange(RANKING_KEY, 0, 9);

        if (topIds == null || topIds.isEmpty()) {
            return Collections.emptyList();
        }

        // 2. 将 String ID 转为 Long
        List<Long> ids = topIds.stream()
                .map(Long::valueOf)
                .collect(Collectors.toList());

        // 3. 从 MySQL 根据 ID 批量拉取文章详情（这里只发一条 IN SQL，很完美）
        List<Article> articles = articleRepository.findAllById(ids);

        // 4. 性能优化：把 List 转成 Map，避免双重循环 (O(N^2) -> O(N))
        Map<Long, Article> articleMap = articles.stream()
                .collect(Collectors.toMap(Article::getId, article -> article));

        // 5. 按照 Redis 的排名顺序，从 Map 里取出数据
        return ids.stream()
                .map(articleMap::get) // 如果数据在 Redis 有，但 MySQL 被删了，这里会得到 null
                .filter(Objects::nonNull) // 过滤掉为 null 的脏数据
                .collect(Collectors.toList());
    }

}