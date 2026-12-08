package io.github.thelemacode.springbootlearning.day2.service;

import lombok.RequiredArgsConstructor;
import org.springframework.data.redis.core.StringRedisTemplate;
import org.springframework.stereotype.Service;

@Service
@RequiredArgsConstructor
public class BloomFilterService {

    private final StringRedisTemplate stringRedisTemplate;
    
    private static final String BLOOM_KEY = "article:bloom";
    // 假设 100 万篇文章，误判率 1% 左右，需要大概 1000 万个 bit (约 1.2MB)
    private static final long BIT_SIZE = 10_000_000L; 
    // 哈希函数个数（k = 0.7 * m/n），这里取 7 个
    private static final int[] SEEDS = {3, 5, 7, 11, 13, 17, 19};

    // 1. 添加元素（文章创建时调用）
    public void add(Long id) {
        for (int seed : SEEDS) {
            long index = hash(id, seed);
            stringRedisTemplate.opsForValue().setBit(BLOOM_KEY, index, true);
        }
    }

    // 2. 判断元素是否存在
    public boolean mightContain(Long id) {
        for (int seed : SEEDS) {
            long index = hash(id, seed);
            Boolean bit = stringRedisTemplate.opsForValue().getBit(BLOOM_KEY, index);
            // 只要有一个位置是 0，说明绝对不存在
            if (bit == null || !bit) {
                return false;
            }
        }
        // 全为 1，可能存在（极小概率误判）
        return true;
    }

    // 3. 核心：哈希算法（利用种子生成不同的散列值）
    private long hash(Long id, int seed) {
        // 这里用简单的字符串哈希，结合种子
        String val = id + ":" + seed;
        long hashVal = 0;
        for (char c : val.toCharArray()) {
            hashVal = hashVal * 31 + c;
        }
        // 保证结果落在 0 ~ BIT_SIZE-1 之间
        return Math.abs(hashVal) % BIT_SIZE;
    }
}