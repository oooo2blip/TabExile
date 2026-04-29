package com.tabexile.service;

import com.tabexile.entity.Content;
import com.tabexile.entity.Content.ContentStatus;
import com.tabexile.entity.ExileRecord;
import com.tabexile.repository.ContentRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.List;

@Slf4j
@Service
@RequiredArgsConstructor
public class ExpirySchedulerService {
    
    private final ContentRepository contentRepository;
    private final ContentService contentService;
    
    @Scheduled(fixedRate = 60000)
    @Transactional
    public void checkAndExpireContents() {
        LocalDateTime now = LocalDateTime.now();
        List<Content> expiredContents = contentRepository.findByStatusAndExpireAtBeforeOrderByExpireAtAsc(
                ContentStatus.ACTIVE, now);
        
        for (Content content : expiredContents) {
            try {
                ExileRecord record = contentService.exileContent(content.getId(), true);
                log.info("自动过期内容: id={}, summary={}", content.getId(), record.getContentSummary());
            } catch (Exception e) {
                log.error("自动过期内容失败: id={}, error={}", content.getId(), e.getMessage());
            }
        }
    }
}
