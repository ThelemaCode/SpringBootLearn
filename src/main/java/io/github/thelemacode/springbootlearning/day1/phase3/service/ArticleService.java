package io.github.thelemacode.springbootlearning.day1.phase3.service;

import io.github.thelemacode.springbootlearning.day1.phase3.dto.ArticleCreateRequest;
import io.github.thelemacode.springbootlearning.day1.phase3.exception.ArticleNotFoundException;
import io.github.thelemacode.springbootlearning.day1.phase3.model.Article;
import io.github.thelemacode.springbootlearning.day1.phase3.repository.ArticleRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
@RequiredArgsConstructor
public class ArticleService {

    private final ArticleRepository articleRepository;

    public Article createArticle(ArticleCreateRequest request) {
        // 1. 自己 new 一个纯正的 Entity
        Article article = new Article();

        // 2. 只取 DTO 里允许的字段
        article.setTitle(request.getTitle());
        article.setContent(request.getContent());

        // 3. 后端强行掌控默认值（前端传啥都没用）
        article.setLikes(0);
        article.setViews(0);
        article.setComments(0);
        article.setHotScore(0);


        // 4. 保存
        return articleRepository.save(article);
    }

    public Article getArticleById(Long id) {
        return articleRepository.findById(id)
                .orElseThrow(() -> new ArticleNotFoundException("找不到 ID 为 " + id + " 的文章"));
    }

    public List<Article> getAllArticles() {
        return articleRepository.findAll();
    }


    /**Transactional 事务
     * <br>
     * 方法开始通知数据库，接下来是高危操作，当事务处理
     * <br>
     * 然后数据库开启事务，所有操作暂存，方法一旦抱错，丢弃操作
     * <br>
     * 方法正常结束，数据写入操作，关闭事务
     * */
    @Transactional
    public Integer toggleLike(Long id) {
        Article article = getArticleById(id); // 查不到会抛 ArticleNotFoundException

        // 真实业务应该根据当前登录用户来判断是赞还是取消。
        // 这里我们简单模拟：如果点赞数大于0，就取消一次；否则点赞一次。
        if (article.getLikes() != null && article.getLikes() > 0) {
            article.setLikes(article.getLikes() - 1);
        } else {
            article.setLikes(1);
        }

        // 更新热度：阅读*1 + 点赞*5 + 评论*10

        // 同步更新字段。
        updateHotScore(article); // 如果是每次查询，再计算新值，高频操作附带大量计算，更新是低频操作，很划算。

        articleRepository.save(article); // 保存到数据库
        return article.getLikes();
    }

    // 获取热榜
    public List<Article> getTop10() {
        return articleRepository.findTop10ByOrderByHotScoreDesc();
    }

    // 抽取出来的热度计算逻辑
    private void updateHotScore(Article article) {
        // 防空指针，如果为 null 就当 0 处理
        int views = article.getViews() == null ? 0 : article.getViews();
        int likes = article.getLikes() == null ? 0 : article.getLikes();
        int comments = article.getComments() == null ? 0 : article.getComments();

        int score = (views * 1) + (likes * 5) + (comments * 10);
        article.setHotScore(score);
    }
}