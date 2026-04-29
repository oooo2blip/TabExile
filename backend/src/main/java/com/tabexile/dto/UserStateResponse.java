package com.tabexile.dto;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class UserStateResponse {
    private Integer burdenScore;
    private Integer maxBurdenScore;
    private boolean isOverThreshold;
    private double percentage;
    private boolean needsForceDecision;
    private Integer activeContentCount;
    private Integer finalKeepCount;
    private Integer maxFinalKeepCount;
    private Integer forceDecisionThreshold;
}
