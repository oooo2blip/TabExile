package com.tabexile.dto;

import com.tabexile.entity.ExileRecord;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDateTime;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class ExileRecordResponse {
    private Long id;
    private String contentSummary;
    private LocalDateTime exiledAt;
    private ExileRecord.ExileType exileType;
}
