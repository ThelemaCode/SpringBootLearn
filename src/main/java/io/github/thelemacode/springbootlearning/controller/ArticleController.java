package io.github.thelemacode.springbootlearning.controller;

import io.github.thelemacode.springbootlearning.Result;
import io.github.thelemacode.springbootlearning.dto.ArticleCreateRequest;
import io.github.thelemacode.springbootlearning.model.Article;
import io.github.thelemacode.springbootlearning.service.ArticleService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@Tag(name = "文章管理", description = "文章的发布、查询、点赞与热榜")
@RestController
@RequestMapping("/api/articles")
@RequiredArgsConstructor
public class ArticleController {

    private final ArticleService articleService;

    // 返回值必须统一！直接返回实体，会导致返回的数据格式混乱！！

    @Operation(summary = "发布文章", description = "核心数据，通过 Kafka 异步落库")
    @PostMapping
    public Result<Article> createArticle(@Valid @RequestBody ArticleCreateRequest request) throws Exception {
        // 把 request 传给 Service
        return Result.success(articleService.createArticle(request));
    }

    @GetMapping("/{id}")
    public Result<Article> getArticle(@PathVariable Long id) {
        return Result.success(articleService.getArticleById(id));
    }

    // 限制分页，
    @GetMapping
    public Result<Page<Article>> getAllArticles(
            @RequestParam(defaultValue = "1") int page,
            @RequestParam(defaultValue = "10") int size
    ) {
        // 防御性编程 1：防止前端传负数或 0，强制从第 1 页开始
        if (page <= 0) {
            page = 1;
        }
        // 防御性编程 2：限制单页最大数量，防止恶意拉取
        if (size > 50 || size <= 0) {
            size = 50;
        }
        return Result.success(articleService.getAllArticles(page, size));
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