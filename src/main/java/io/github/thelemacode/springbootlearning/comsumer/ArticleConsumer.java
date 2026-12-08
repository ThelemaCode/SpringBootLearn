package io.github.thelemacode.springbootlearning.comsumer;

import io.github.thelemacode.springbootlearning.dto.ArticleCreateRequest;
import io.github.thelemacode.springbootlearning.model.Article;
import io.github.thelemacode.springbootlearning.repository.ArticleRepository;
import io.github.thelemacode.springbootlearning.service.BloomFilterService;
import lombok.RequiredArgsConstructor;
import org.springframework.data.redis.core.StringRedisTemplate;
import org.springframework.kafka.annotation.KafkaListener;
import org.springframework.stereotype.Component;
import tools.jackson.databind.ObjectMapper;

import java.util.concurrent.TimeUnit;

@Component
@RequiredArgsConstructor
public class ArticleConsumer {

    private final ArticleRepository articleRepository;
    private final StringRedisTemplate stringRedisTemplate;
    private final BloomFilterService bloomFilterService;
    private final ObjectMapper objectMapper;

    @KafkaListener(topics = "article_create_topic")
    public void consume(String msgId, String payload) {
        // 1. 幂等防重：向 Redis 询问这个单号处理过没
        Boolean isFirst = stringRedisTemplate.opsForValue()
                .setIfAbsent("article:msg:" + msgId, "1", 24, TimeUnit.HOURS);
        
        // 如果为 false，说明处理过了，直接返回
        if (Boolean.FALSE.equals(isFirst)) {
            return;
        }

        try {
            // 2. 反序列化 JSON 为 DTO
            ArticleCreateRequest req = objectMapper.readValue(payload, ArticleCreateRequest.class);
            
            // 3. 组装真正的实体
            Article article = new Article();
            article.setTitle(req.getTitle());
            article.setContent(req.getContent());
            article.setLikes(0);
            article.setViews(0);
            article.setComments(0);
            article.setHotScore(0);

            // 4. 真正落库（极其昂贵的操作）
            Article saved = articleRepository.save(article);
            
            // 5. 落库成功后，拿到自增 ID，加入布隆过滤器防穿透
            bloomFilterService.add(saved.getId());
            
            System.out.println("成功消费并落库，文章ID：" + saved.getId());
        } catch (Exception e) {
            // 如果发生异常，删除防重标记，允许 Kafka 重试重新消费
            stringRedisTemplate.delete("article:msg:" + msgId);
            System.err.println("消费失败，已取消防重标记，等待重试：" + e.getMessage());
        }
    }
}