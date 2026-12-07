package io.github.thelemacode.springbootlearning.day1.phase1.service;

import io.github.thelemacode.springbootlearning.day1.phase1.model.Article;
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
        return articleMap.get(id);
    }
}