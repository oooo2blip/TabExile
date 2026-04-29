package com.tabexile.service;

import com.tabexile.config.AppProperties;
import com.tabexile.dto.ContentResponse;
import com.tabexile.entity.Content;
import com.tabexile.entity.Content.ContentStatus;
import com.tabexile.entity.ExileRecord;
import com.tabexile.repository.ContentRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.Duration;
import java.time.LocalDateTime;
import java.util.List;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
public class ContentService {
    
    private final ContentRepository contentRepository;
    private final AppProperties appProperties;
    private final UserStateService userStateService;
    
    @Transactional
    public Content createContent(String text) {
        if (text == null || text.trim().isEmpty()) {
            throw new IllegalArgumentException("内容不能为空");
        }
        
        if (!userStateService.canCreateContent()) {
            throw new IllegalStateException("无法创建新内容：负担值已达上限或内容数量过多");
        }
        
        LocalDateTime now = LocalDateTime.now();
        LocalDateTime expireAt = now.plusHours(appProperties.getDefaultExpireHours());
        
        Content content = Content.builder()
                .text(text.trim())
                .status(ContentStatus.ACTIVE)
                .createdAt(now)
                .expireAt(expireAt)
                .keepCount(0)
                .isFinalKeep(false)
                .valueScore(100.0)
                .build();
        
        return contentRepository.save(content);
    }
    
    public List<ContentResponse> getActiveContents() {
        List<Content> contents = contentRepository.findByStatusOrderByExpireAtAsc(ContentStatus.ACTIVE);
        LocalDateTime now = LocalDateTime.now();
        
        return contents.stream()
                .map(content -> {
                    updateValueScore(content, now);
                    return toResponse(content, now);
                })
                .collect(Collectors.toList());
    }
    
    @Transactional
    public Content keepContent(Long contentId) {
        if (!userStateService.canPerformAction()) {
            throw new IllegalStateException("负担值已达上限，无法执行保留操作");
        }
        
        Content content = contentRepository.findById(contentId)
                .orElseThrow(() -> new IllegalArgumentException("内容不存在"));
        
        if (content.getStatus() != ContentStatus.ACTIVE) {
            throw new IllegalStateException("该内容已被流放");
        }
        
        if (content.getIsFinalKeep()) {
            throw new IllegalStateException("最终保留内容无法执行普通保留操作");
        }
        
        content.setExpireAt(content.getExpireAt().plusHours(appProperties.getKeepExtendHours()));
        content.setKeepCount(content.getKeepCount() + 1);
        content.setValueScore(Math.min(100.0, content.getValueScore() + 10.0));
        
        userStateService.addBurdenScore(appProperties.getBurdenPerKeep());
        
        return contentRepository.save(content);
    }
    
    @Transactional
    public Content setFinalKeep(Long contentId) {
        if (!userStateService.canSetFinalKeep()) {
            throw new IllegalStateException("已达到最终保留数量上限（" + appProperties.getMaxFinalKeepCount() + "条）");
        }
        
        if (contentRepository.countByStatus(Content.ContentStatus.ACTIVE) > 0) {
            int newBurden = appProperties.getBurdenPerFinalKeep();
            userStateService.addBurdenScore(newBurden);
        }
        
        Content content = contentRepository.findById(contentId)
                .orElseThrow(() -> new IllegalArgumentException("内容不存在"));
        
        if (content.getStatus() != ContentStatus.ACTIVE) {
            throw new IllegalStateException("该内容已被流放");
        }
        
        if (content.getIsFinalKeep()) {
            throw new IllegalStateException("该内容已标记为最终保留");
        }
        
        content.setIsFinalKeep(true);
        content.setValueScore(100.0);
        
        return contentRepository.save(content);
    }
    
    @Transactional
    public ExileRecord exileContent(Long contentId, boolean isAutoExpired) {
        Content content = contentRepository.findById(contentId)
                .orElseThrow(() -> new IllegalArgumentException("内容不存在"));
        
        if (content.getStatus() == ContentStatus.EXILED) {
            throw new IllegalStateException("该内容已被流放");
        }
        
        if (content.getIsFinalKeep() && !isAutoExpired) {
            throw new IllegalStateException("最终保留内容无法被流放");
        }
        
        content.setStatus(ContentStatus.EXILED);
        contentRepository.save(content);
        
        String summary = content.getText().length() > 20 
                ? content.getText().substring(0, 20) + "..." 
                : content.getText();
        
        ExileRecord.ExileType type = isAutoExpired 
                ? ExileRecord.ExileType.AUTO_EXPIRED 
                : ExileRecord.ExileType.MANUAL;
        
        ExileRecord record = ExileRecord.builder()
                .contentSummary(summary)
                .exiledAt(LocalDateTime.now())
                .exileType(type)
                .build();
        
        userStateService.reduceBurdenScore(appProperties.getBurdenPerKeep() / 2);
        
        return record;
    }
    
    @Transactional
    public List<ExileRecord> exileMultipleContents(List<Long> contentIds, boolean isAutoExpired) {
        return contentIds.stream()
                .map(id -> exileContent(id, isAutoExpired))
                .collect(Collectors.toList());
    }
    
    private void updateValueScore(Content content, LocalDateTime now) {
        if (content.getIsFinalKeep()) {
            return;
        }
        
        Duration age = Duration.between(content.getCreatedAt(), now);
        double hoursPassed = age.toHours();
        
        double decay = hoursPassed * appProperties.getValueScoreDecayPerHour();
        double newValueScore = Math.max(0.0, 100.0 - decay);
        
        if (Math.abs(content.getValueScore() - newValueScore) > 0.1) {
            content.setValueScore(newValueScore);
            contentRepository.save(content);
        }
    }
    
    private ContentResponse toResponse(Content content, LocalDateTime now) {
        long remainingSeconds = Duration.between(now, content.getExpireAt()).getSeconds();
        if (remainingSeconds < 0) {
            remainingSeconds = 0;
        }
        
        return ContentResponse.builder()
                .id(content.getId())
                .text(content.getText())
                .status(content.getStatus())
                .createdAt(content.getCreatedAt())
                .expireAt(content.getExpireAt())
                .keepCount(content.getKeepCount())
                .remainingSeconds(remainingSeconds)
                .isFinalKeep(content.getIsFinalKeep())
                .valueScore(content.getValueScore())
                .build();
    }
    
    public ContentResponse toResponse(Content content) {
        return toResponse(content, LocalDateTime.now());
    }
}
