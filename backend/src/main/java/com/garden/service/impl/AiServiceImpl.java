package com.garden.service.impl;

import com.garden.ai.AiClient;
import com.garden.config.GardenProperties;
import com.garden.entity.relational.Note;
import com.garden.exception.BusinessException;
import com.garden.repository.relational.NoteRepository;
import com.garden.security.SecurityUtil;
import com.garden.service.AiService;
import com.garden.service.VectorUtils;
import lombok.RequiredArgsConstructor;
import org.springframework.data.redis.core.StringRedisTemplate;
import org.springframework.stereotype.Service;

import java.time.LocalDate;
import java.util.List;
import java.util.Map;
import java.util.UUID;
import java.util.concurrent.TimeUnit;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
public class AiServiceImpl implements AiService {

    private final AiClient aiClient;
    private final NoteRepository noteRepository;
    private final StringRedisTemplate redisTemplate;
    private final GardenProperties properties;

    @Override
    public List<String> extractTags(String content) {
        checkDailyLimit();
        String response = aiClient.chat(
                "你是标签提取助手，只返回标签，每行一个，不要解释。",
                content.substring(0, Math.min(content.length(), 2000)));
        return response.lines().map(String::trim).filter(s -> !s.isEmpty()).limit(5).collect(Collectors.toList());
    }

    @Override
    public String generateSummary(String content) {
        checkDailyLimit();
        return aiClient.chat("用 2-3 句话总结笔记核心内容。", content.substring(0, Math.min(content.length(), 3000)));
    }

    @Override
    public List<Map<String, Object>> suggestRelatedNotes(UUID noteId) {
        checkDailyLimit();
        Note current = noteRepository.findById(noteId).orElseThrow(() -> new BusinessException("笔记不存在"));
        if (!current.getAuthorId().equals(SecurityUtil.getCurrentUserId())) {
            throw new BusinessException(403, "无权操作");
        }
        List<Float> vector = aiClient.embed(current.getContentPlain());
        if (vector.isEmpty()) {
            return List.of();
        }
        return noteRepository.findSimilarNotes(current.getAuthorId(), VectorUtils.toPgVector(vector), 6).stream()
                .filter(m -> !noteId.equals(m.get("id")))
                .limit(5)
                .collect(Collectors.toList());
    }

    @Override
    public List<Float> embedding(String text) {
        return aiClient.embed(text != null ? text : "");
    }

    @Override
    public List<String> generateReviewQuestions(UUID noteId) {
        checkDailyLimit();
        Note note = noteRepository.findById(noteId).orElseThrow(() -> new BusinessException("笔记不存在"));
        String response = aiClient.chat(
                "生成 2 个复习问题，每行一个，只输出问题。",
                "标题：" + note.getTitle() + "\n内容：" + note.getContentPlain());
        return response.lines().filter(s -> !s.isBlank()).limit(3).collect(Collectors.toList());
    }

    private void checkDailyLimit() {
        UUID userId = SecurityUtil.getCurrentUserId();
        String key = "dg:ai:limit:" + userId + ":" + LocalDate.now();
        Long count = redisTemplate.opsForValue().increment(key);
        if (count != null && count == 1L) {
            redisTemplate.expire(key, 24, TimeUnit.HOURS);
        }
        if (count != null && count > properties.getAi().getDailyLimit()) {
            throw new BusinessException(429, "今日 AI 调用额度已用完");
        }
    }
}
