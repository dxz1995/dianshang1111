package com.merchant.api.util;

import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;

import javax.annotation.PostConstruct;
import java.util.Arrays;
import java.util.List;
import java.util.stream.Collectors;

/**
 * 敏感词校验工具
 * <p>
 * 商家店铺名不允许包含配置的敏感词（如"官方"、"旗舰"等），
 * 敏感词列表从 application.yml 的 biz.sensitive-words 读取。
 * 简单实现：contains 匹配，可替换为 DFA/Aho-Corasick 算法升级。
 */
@Slf4j
@Component
public class SensitiveWordValidator {

    @Value("${biz.sensitive-words:}")
    private String sensitiveWordsConfig;

    private List<String> sensitiveWords;

    @PostConstruct
    public void init() {
        if (sensitiveWordsConfig == null || sensitiveWordsConfig.isBlank()) {
            this.sensitiveWords = List.of();
        } else {
            this.sensitiveWords = Arrays.stream(sensitiveWordsConfig.split(","))
                    .map(String::trim)
                    .filter(s -> !s.isEmpty())
                    .collect(Collectors.toList());
        }
        log.info("已加载 {} 个敏感词", sensitiveWords.size());
    }

    /**
     * 校验文本是否包含敏感词
     * @return true = 合规，false = 包含敏感词
     */
    public boolean isValid(String text) {
        if (text == null) return true;
        String lower = text.toLowerCase();
        for (String word : sensitiveWords) {
            if (lower.contains(word.toLowerCase())) {
                log.warn("文本包含敏感词: [{}] -> {}", word, text);
                return false;
            }
        }
        return true;
    }

    /**
     * 获取匹配到的敏感词（用于返回提示）
     */
    public String findFirstSensitive(String text) {
        if (text == null) return null;
        String lower = text.toLowerCase();
        for (String word : sensitiveWords) {
            if (lower.contains(word.toLowerCase())) {
                return word;
            }
        }
        return null;
    }
}
