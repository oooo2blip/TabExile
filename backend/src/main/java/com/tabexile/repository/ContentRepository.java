package com.tabexile.repository;

import com.tabexile.entity.Content;
import com.tabexile.entity.Content.ContentStatus;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.time.LocalDateTime;
import java.util.List;

@Repository
public interface ContentRepository extends JpaRepository<Content, Long> {
    
    List<Content> findByStatusOrderByCreatedAtDesc(ContentStatus status);
    
    List<Content> findByStatusAndExpireAtBeforeOrderByExpireAtAsc(ContentStatus status, LocalDateTime expireAt);
    
    List<Content> findByStatusOrderByExpireAtAsc(ContentStatus status);
    
    long countByStatus(ContentStatus status);
    
    long countByStatusAndIsFinalKeepTrue(ContentStatus status);
    
    List<Content> findByStatusAndIsFinalKeepFalseOrderByExpireAtAsc(ContentStatus status);
}
