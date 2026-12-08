package io.github.thelemacode.springbootlearning.day2.service;

import io.github.thelemacode.springbootlearning.day2.repository.ArticleRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.data.redis.core.StringRedisTemplate;
import org.springframework.scheduling.annotation.EnableScheduling;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;

import java.util.Map;

@Component
@EnableScheduling // 开启定时任务
@RequiredArgsConstructor
public class LikeSyncTask {

    private final StringRedisTemplate redisTemplate;
    private final ArticleRepository articleRepository;

    private static final String LIKES_KEY = "article:likes";

    // 每 10 秒执行一次，把 Redis 里的点赞数刷入 MySQL
    @Scheduled(fixedRate = 10000)
    public void syncLikesToDb() {
        // 1. 获取 Redis 里所有的点赞数据
        Map<Object, Object> likesMap = redisTemplate.opsForHash().entries(LIKES_KEY);
        if (likesMap.isEmpty()) {
            return;
        }

        System.out.println("开始将 Redis 点赞数同步至 MySQL...");

        // 2. 遍历并更新到数据库
        for (Map.Entry<Object, Object> entry : likesMap.entrySet()) {
            Long articleId = Long.valueOf(entry.getKey().toString());
            Integer likes = Integer.valueOf(entry.getValue().toString());

            articleRepository.findById(articleId).ifPresent(article -> {
                // 只有数据发生变化才更新，节省性能
                if (!likes.equals(article.getLikes())) {
                    article.setLikes(likes);
                    articleRepository.save(article);
                }
            });
        }
    }
}