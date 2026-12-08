package io.github.thelemacode.springbootlearning.day2.dto;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@AllArgsConstructor
@NoArgsConstructor
public class ArticleListDTO {
    private Long id;
    private String title;
    private Integer likes;
    private Integer views;
}