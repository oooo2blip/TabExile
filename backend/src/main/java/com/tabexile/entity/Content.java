package com.tabexile.entity;

import jakarta.persistence.*;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDateTime;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
@Entity
@Table(name = "contents")
public class Content {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;
    
    @Column(columnDefinition = "TEXT", nullable = false)
    private String text;
    
    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    private ContentStatus status;
    
    @Column(nullable = false)
    private LocalDateTime createdAt;
    
    @Column(nullable = false)
    private LocalDateTime expireAt;
    
    @Column(nullable = false)
    private Integer keepCount;
    
    @Column(nullable = false)
    @Builder.Default
    private Boolean isFinalKeep = false;
    
    @Column(nullable = false)
    @Builder.Default
    private Double valueScore = 100.0;
    
    @PrePersist
    public void prePersist() {
        if (status == null) {
            status = ContentStatus.ACTIVE;
        }
        if (createdAt == null) {
            createdAt = LocalDateTime.now();
        }
        if (keepCount == null) {
            keepCount = 0;
        }
        if (isFinalKeep == null) {
            isFinalKeep = false;
        }
        if (valueScore == null) {
            valueScore = 100.0;
        }
    }
    
    public enum ContentStatus {
        ACTIVE,
        EXILED
    }
}
