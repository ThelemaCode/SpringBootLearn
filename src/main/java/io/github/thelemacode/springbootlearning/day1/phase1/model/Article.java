package io.github.thelemacode.springbootlearning.day1.phase1.model;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class Article {
    private Long id;
    private String title;
    private String content;
    private Integer likes;
    private Integer views;
    private Integer comments;
}