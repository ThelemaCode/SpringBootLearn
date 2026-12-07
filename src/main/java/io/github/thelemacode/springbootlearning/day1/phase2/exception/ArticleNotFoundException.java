package io.github.thelemacode.springbootlearning.day1.phase2.exception;

// 异常能够在栈下面，收集栈上面的异常，能够避免层层复杂返回值的灾难。
public class ArticleNotFoundException extends RuntimeException {
    public ArticleNotFoundException(String message) {
        super(message);
    }
}