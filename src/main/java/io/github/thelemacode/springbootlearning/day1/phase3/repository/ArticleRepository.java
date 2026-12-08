package io.github.thelemacode.springbootlearning.day1.phase3.repository;

import io.github.thelemacode.springbootlearning.day1.phase3.model.Article;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

// JpaRepository<实体名, 主键类型>
public interface ArticleRepository extends JpaRepository<Article, Long> {
    // @EnableJpaRepositories（JPA 自动配置开的）扫描到继承 JpaRepository 的接口后，
    // 用 JDK 动态代理在内存里生成一个实现类，并注册成 Bean
    // 所以，项目使用的ArticleRepository，实际为一个方法都正常实现的对象。


    // 根据方法名自动生成：ORDER BY hotScore DESC LIMIT 10
    List<Article> findTop10ByOrderByHotScoreDesc();
}