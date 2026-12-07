package io.github.thelemacode.springbootlearning.day1.phase2.service;

import io.github.thelemacode.springbootlearning.day1.phase2.exception.ArticleNotFoundException;
import io.github.thelemacode.springbootlearning.day1.phase2.model.Article;
import org.springframework.stereotype.Service;

import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.atomic.AtomicLong;

@Service
public class ArticleService {
    private final Map<Long, Article> articleMap = new ConcurrentHashMap<>();
    private final AtomicLong idGenerator = new AtomicLong(1);

    public Article createArticle(Article article) {
        article.setId(idGenerator.getAndIncrement());
        article.setLikes(0);
        article.setViews(0);
        article.setComments(0);
        articleMap.put(article.getId(), article);
        return article;
    }

    public Article getArticleById(Long id) {
        Article article = articleMap.get(id);
        if (article == null) {
            // 查不到直接抛异常，交给全局处理器去管
            throw new ArticleNotFoundException("找不到 ID 为 " + id + " 的文章");
        }
        return article;
    }
}