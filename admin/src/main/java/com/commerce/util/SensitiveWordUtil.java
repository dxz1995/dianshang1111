package com.commerce.util;

import org.springframework.core.io.ClassPathResource;
import org.springframework.stereotype.Component;
import jakarta.annotation.PostConstruct;
import java.io.BufferedReader;
import java.io.IOException;
import java.io.InputStream;
import java.io.InputStreamReader;
import java.util.HashSet;
import java.util.Set;

@Component
public class SensitiveWordUtil {
    private Set<String> wordSet = new HashSet<>();

    @PostConstruct
    public void loadWord() {
        try {
            ClassPathResource resource = new ClassPathResource("sensitive.txt");
            InputStream inputStream = resource.getInputStream();
            BufferedReader reader = new BufferedReader(new InputStreamReader(inputStream));
            String line;
            while ((line = reader.readLine()) != null) {
                line = line.trim();
                if (!line.isEmpty()) {
                    wordSet.add(line);
                }
            }
            reader.close();
            inputStream.close();
        } catch (IOException e) {
            System.out.println("【警告】敏感词文件sensitive.txt不存在，跳过加载");
        }
    }

    public boolean hasSensitive(String content) {
        if (content == null || content.isEmpty() || wordSet.isEmpty()) {
            return false;
        }
        for (String word : wordSet) {
            if (content.contains(word)) {
                return true;
            }
        }
        return false;
    }
}