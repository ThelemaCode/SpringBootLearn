package io.github.thelemacode.springbootlearning.day1.phase2.model;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class Article {
    private Long id;

    // 约束字段
    @NotBlank(message = "标题不能为空")
    @Size(max = 50, message = "标题长度不能超过50个字符")
    private String title;

    // 约束字段
    @NotBlank(message = "内容不能为空")
    private String content;

    private Integer likes;
    private Integer views;
    private Integer comments;
}