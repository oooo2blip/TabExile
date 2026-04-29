package com.tabexile.config;

import lombok.Data;
import org.springframework.boot.context.properties.ConfigurationProperties;
import org.springframework.stereotype.Component;

@Data
@Component
@ConfigurationProperties(prefix = "app")
public class AppProperties {
    private int defaultExpireHours = 48;
    private int keepExtendHours = 24;
    private int maxBurdenScore = 100;
    private int burdenPerKeep = 10;
    private int maxFinalKeepCount = 3;
    private int burdenPerFinalKeep = 25;
    private int forceDecisionThreshold = 10;
    private int maxContentCount = 15;
    private double valueScoreDecayPerHour = 0.5;
    private double lowValueThreshold = 30.0;
}
