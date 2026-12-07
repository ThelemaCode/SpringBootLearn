package io.github.thelemacode.springbootlearning.day1.phase2.controller;

import io.github.thelemacode.springbootlearning.day1.phase2.model.Article;
import io.github.thelemacode.springbootlearning.day1.phase2.service.ArticleService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;

@RestController
// "/api/phase2/articles" 本意是不与其他phase冲突，但是现在使用了@SpringBootApplication(scanBasePackages = "io.github.thelemacode.springbootlearning.day1.phase2")
// 约束了扫描范围，所以这个其实没用
@RequestMapping("/api/phase2/articles")
@RequiredArgsConstructor
public class ArticleController {

    private final ArticleService articleService;

    // Article 给字段声明了约束，那么@Valid 就能根据约束自动判断。
    // 比如 private String title; 加上 @NotBlank(message = "标题不能为空")
    // 如果 createArticle 的传入的Article参数的 title 是空或null，
    // 会抛出 MethodArgumentNotValidException 错误，然后return articleService.createArticle(article);也不执行了，
    // 相当于 执行了一个 void createArticle(Article article){ return; }
    @PostMapping
    public Article createArticle(@Valid @RequestBody Article article) {
        return articleService.createArticle(article);
    }

    @GetMapping("/{id}")
    public Article getArticle(@PathVariable Long id) {
        return articleService.getArticleById(id);
    }
}