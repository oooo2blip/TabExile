package com.tabexile.dto;

import com.tabexile.entity.Content;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDateTime;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class ContentResponse {
    private Long id;
    private String text;
    private Content.ContentStatus status;
    private LocalDateTime createdAt;
    private LocalDateTime expireAt;
    private Integer keepCount;
    private Long remainingSeconds;
    private Boolean isFinalKeep;
    private Double valueScore;
}
