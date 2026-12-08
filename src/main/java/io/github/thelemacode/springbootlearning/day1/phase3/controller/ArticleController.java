package io.github.thelemacode.springbootlearning.day1.phase3.controller;

import io.github.thelemacode.springbootlearning.day1.phase3.common.Result;
import io.github.thelemacode.springbootlearning.day1.phase3.dto.ArticleCreateRequest;
import io.github.thelemacode.springbootlearning.day1.phase3.model.Article;
import io.github.thelemacode.springbootlearning.day1.phase3.service.ArticleService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/articles")
@RequiredArgsConstructor
public class ArticleController {

    private final ArticleService articleService;

    // 返回值必须统一！直接返回实体，会导致返回的数据格式混乱！！

    @PostMapping
    public Result<Article> createArticle(@Valid @RequestBody ArticleCreateRequest request) {
        // 把 request 传给 Service
        return Result.success(articleService.createArticle(request));
    }

    @GetMapping("/{id}")
    public Result<Article> getArticle(@PathVariable Long id) {
        return Result.success(articleService.getArticleById(id));
    }

    @GetMapping
    public Result<List<Article>> getAllArticles() {
        return Result.success(articleService.getAllArticles());
    }

    // 新增：点赞接口 (POST /api/articles/{id}/like)
    @PostMapping("/{id}/like")
    public Result<Integer> toggleLike(@PathVariable Long id) {
        return Result.success(articleService.toggleLike(id));
    }

    // 新增：热榜接口 (GET /api/articles/rankings/top10)
    @GetMapping("/rankings/top10")
    public Result<List<Article>> getRankings() {
        return Result.success(articleService.getTop10());
    }



}