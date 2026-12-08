package io.github.thelemacode.springbootlearning.day2.service;

import io.github.thelemacode.springbootlearning.day2.repository.ArticleRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.boot.CommandLineRunner;
import org.springframework.stereotype.Component;

@Component
@RequiredArgsConstructor
public class BloomFilterWarmUp implements CommandLineRunner {
    private final ArticleRepository repository;
    private final BloomFilterService bloomFilter;

    @Override
    public void run(String... args) {
        repository.findAll().forEach(a -> bloomFilter.add(a.getId()));
        System.out.println("布隆过滤器预热完成！");
    }
}