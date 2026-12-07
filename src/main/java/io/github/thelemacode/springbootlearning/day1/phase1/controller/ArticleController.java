package io.github.thelemacode.springbootlearning.day1.phase1.controller;

import io.github.thelemacode.springbootlearning.day1.phase1.model.Article;
import io.github.thelemacode.springbootlearning.day1.phase1.service.ArticleService;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/articles")
@RequiredArgsConstructor
public class ArticleController {

    private final ArticleService articleService;

    @PostMapping
    public Article createArticle(@RequestBody Article article) {
        return articleService.createArticle(article);
    }

    @GetMapping("/{id}")
    public Article getArticle(@PathVariable Long id) {
        return articleService.getArticleById(id);
    }
}