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
}
