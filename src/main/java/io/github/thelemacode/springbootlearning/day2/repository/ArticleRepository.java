package io.github.thelemacode.springbootlearning.day2.repository;

import io.github.thelemacode.springbootlearning.day2.dto.ArticleListDTO;
import io.github.thelemacode.springbootlearning.day2.model.Article;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;

import java.util.List;

// JpaRepository<实体名, 主键类型>
public interface ArticleRepository extends JpaRepository<Article, Long> {
    // @EnableJpaRepositories（JPA 自动配置开的）扫描到继承 JpaRepository 的接口后，
    // 用 JDK 动态代理在内存里生成一个实现类，并注册成 Bean
    // 所以，项目使用的ArticleRepository，实际为一个方法都正常实现的对象。


    // 根据方法名自动生成：ORDER BY hotScore DESC LIMIT 10
    List<Article> findTop10ByOrderByHotScoreDesc();

    // 只查这 4 个字段，不查 content
    @Query("SELECT new io.github.thelemacode.springbootlearning.day2.dto.ArticleListDTO(a.id, a.title, a.likes, a.views) " +
            "FROM Article a")
    Page<ArticleListDTO> findAllList(Pageable pageable);
}