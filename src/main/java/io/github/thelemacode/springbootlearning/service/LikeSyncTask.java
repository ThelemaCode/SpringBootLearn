package io.github.thelemacode.springbootlearning.service;

import io.github.thelemacode.springbootlearning.repository.ArticleRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.data.redis.core.StringRedisTemplate;
import org.springframework.data.redis.core.ValueOperations;
import org.springframework.scheduling.annotation.EnableScheduling;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;

import java.util.Map;
import java.util.UUID;
import java.util.concurrent.TimeUnit;

@Component
@EnableScheduling // 开启定时任务
@RequiredArgsConstructor
public class LikeSyncTask {

    private final StringRedisTemplate stringRedisTemplate;
    private final ArticleRepository articleRepository;

    private static final String LIKES_KEY = "article:likes";

    // 每 10 秒执行一次，把 Redis 里的点赞数刷入 MySQL
    @Scheduled(fixedRate = 10000)
    public void syncLikesToDb() {
        String lockKey = "lock:like_sync";
        String lockValue = UUID.randomUUID().toString();

        // 1. 原子抢锁，带 15 秒过期防死锁
        Boolean isLocked = stringRedisTemplate.opsForValue()
                .setIfAbsent(lockKey, lockValue, 15, TimeUnit.SECONDS);
        if (Boolean.FALSE.equals(isLocked)) {
            return; // 没抢到，说明别的机器在跑
        }

        try {
            Map<Object, Object> likesMap = stringRedisTemplate.opsForHash().entries(LIKES_KEY);
            if (likesMap.isEmpty()) return;

            for (Map.Entry<Object, Object> entry : likesMap.entrySet()) {
                Long articleId = Long.valueOf(entry.getKey().toString());
                Integer likes = Integer.valueOf(entry.getValue().toString());

                articleRepository.findById(articleId).ifPresent(article -> {
                    if (!likes.equals(article.getLikes())) {
                        article.setLikes(likes);
                        articleRepository.save(article);
                    }
                });
            }
        } finally {
            // 2. 判断是不是自己的锁，是才删
            if (lockValue.equals(stringRedisTemplate.opsForValue().get(lockKey))) {
                stringRedisTemplate.delete(lockKey);
            }
        }
    }
}