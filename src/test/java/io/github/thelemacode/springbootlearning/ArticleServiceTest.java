package io.github.thelemacode.springbootlearning;

import io.github.thelemacode.springbootlearning.exception.ArticleNotFoundException;
import io.github.thelemacode.springbootlearning.model.Article;
import io.github.thelemacode.springbootlearning.repository.ArticleRepository;
import io.github.thelemacode.springbootlearning.service.ArticleService;
import io.github.thelemacode.springbootlearning.service.BloomFilterService;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.data.redis.core.RedisTemplate;
import org.springframework.data.redis.core.StringRedisTemplate;
import org.springframework.data.redis.core.ValueOperations;

import java.util.Optional;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class ArticleServiceTest {

    @Mock
    private ArticleRepository articleRepository;

    @Mock
    private StringRedisTemplate stringRedisTemplate;

    @Mock
    private RedisTemplate<String, Object> redisTemplate;

    // 【核心修复】：把 ValueOperations 也显式 Mock 出来
    @Mock
    private ValueOperations<String, Object> valueOperations;

    @Mock
    private BloomFilterService bloomFilterService;

    @InjectMocks
    private ArticleService articleService;

    @BeforeEach
    void setUp() {
        // 【核心修复】：统一打桩，告诉 redisTemplate 返回这个假的 valueOperations
        lenient().when(redisTemplate.opsForValue()).thenReturn(valueOperations);
    }

    @Test
    void testGetArticle_DbQuery() {
        Long id = 1L;
        Article fakeArticle = new Article();
        fakeArticle.setId(id);
        fakeArticle.setTitle("测试文章");

        when(bloomFilterService.mightContain(id)).thenReturn(true);

        // 现在不会再报 NPE 了
        when(valueOperations.get(anyString())).thenReturn(null);

        when(articleRepository.findById(id)).thenReturn(Optional.of(fakeArticle));

        Article result = articleService.getArticleById(id);

        assertEquals("测试文章", result.getTitle());
        verify(articleRepository, times(1)).findById(id);
    }

    @Test
    void testGetArticle_CacheHit() {
        Long id = 2L;
        Article fakeArticle = new Article();
        fakeArticle.setId(id);
        fakeArticle.setTitle("缓存里的文章");

        when(bloomFilterService.mightContain(id)).thenReturn(true);

        // 直接让假的 valueOperations 返回假文章
        when(valueOperations.get(anyString())).thenReturn(fakeArticle);

        Article result = articleService.getArticleById(id);

        assertEquals("缓存里的文章", result.getTitle());
        verify(articleRepository, never()).findById(id);
    }

    @Test
    void testGetArticle_BloomFilterBlock() {
        Long id = 999L;
        when(bloomFilterService.mightContain(id)).thenReturn(false);

        assertThrows(ArticleNotFoundException.class, () -> {
            articleService.getArticleById(id);
        });

        verify(articleRepository, never()).findById(id);
    }
}