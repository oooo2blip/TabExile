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
@Table(name = "exile_records")
public class ExileRecord {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;
    
    @Column(columnDefinition = "TEXT", nullable = false)
    private String contentSummary;
    
    @Column(nullable = false)
    private LocalDateTime exiledAt;
    
    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    private ExileType exileType;
    
    @PrePersist
    public void prePersist() {
        if (exiledAt == null) {
            exiledAt = LocalDateTime.now();
        }
    }
    
    public enum ExileType {
        MANUAL,
        AUTO_EXPIRED
    }
}
