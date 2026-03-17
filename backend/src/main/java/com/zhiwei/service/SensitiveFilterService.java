package com.zhiwei.service;

import com.zhiwei.mapper.SensitiveWordMapper;
import org.springframework.stereotype.Service;

import jakarta.annotation.PostConstruct;
import java.util.List;
import java.util.regex.Pattern;
import java.util.stream.Collectors;

@Service
public class SensitiveFilterService {

    private final SensitiveWordMapper sensitiveWordMapper;
    private List<Pattern> patterns;

    public SensitiveFilterService(SensitiveWordMapper sensitiveWordMapper) {
        this.sensitiveWordMapper = sensitiveWordMapper;
    }

    @PostConstruct
    public void init() {
        try {
            List<String> words = sensitiveWordMapper.selectAllWords();
            if (words != null && !words.isEmpty()) {
                patterns = words.stream()
                        .map(w -> Pattern.compile(Pattern.quote(w), Pattern.CASE_INSENSITIVE))
                        .collect(Collectors.toList());
            } else {
                patterns = List.of();
            }
        } catch (Exception e) {
            patterns = List.of();
        }
    }

    public String filter(String text) {
        if (text == null) return null;
        String result = text;
        for (Pattern p : patterns) {
            result = p.matcher(result).replaceAll("***");
        }
        return result;
    }
}
