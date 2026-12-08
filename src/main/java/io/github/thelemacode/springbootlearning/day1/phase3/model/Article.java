package io.github.thelemacode.springbootlearning.day1.phase3.model;

import jakarta.persistence.*;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@NoArgsConstructor
@AllArgsConstructor
@Entity  // Jpa，声明这个类是实体
@Table(name = "article")
public class Article {

    // Id，自增
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    // 不需要 Web 层的校验注解了，纯粹对应数据库字段
    @Column(nullable = false, length = 50)
    private String title;

    // 列，不可为空，列元素类型 TEXT
    @Column(nullable = false, columnDefinition = "TEXT")
    private String content;

    // 新增热度字段
    @Column(nullable = false)
    private Integer hotScore;

    private Integer likes;
    private Integer views;
    private Integer comments;
}