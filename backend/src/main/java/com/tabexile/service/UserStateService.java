package com.tabexile.service;

import com.tabexile.config.AppProperties;
import com.tabexile.dto.UserStateResponse;
import com.tabexile.entity.Content;
import com.tabexile.entity.UserState;
import com.tabexile.repository.ContentRepository;
import com.tabexile.repository.UserStateRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@RequiredArgsConstructor
public class UserStateService {
    
    private final UserStateRepository userStateRepository;
    private final ContentRepository contentRepository;
    private final AppProperties appProperties;
    
    @Transactional
    public UserState getOrCreateUserState() {
        return userStateRepository.findFirstByOrderByIdAsc()
                .orElseGet(() -> {
                    UserState userState = UserState.builder()
                            .burdenScore(0)
                            .maxBurdenScore(appProperties.getMaxBurdenScore())
                            .build();
                    return userStateRepository.save(userState);
                });
    }
    
    public UserStateResponse getUserStateResponse() {
        UserState state = getOrCreateUserState();
        long activeContentCount = contentRepository.countByStatus(Content.ContentStatus.ACTIVE);
        long finalKeepCount = contentRepository.countByStatusAndIsFinalKeepTrue(Content.ContentStatus.ACTIVE);
        
        boolean isOverThreshold = state.getBurdenScore() >= state.getMaxBurdenScore();
        double percentage = (double) state.getBurdenScore() / state.getMaxBurdenScore() * 100;
        
        boolean needsForceDecision = isOverThreshold || activeContentCount >= appProperties.getForceDecisionThreshold();
        
        return UserStateResponse.builder()
                .burdenScore(state.getBurdenScore())
                .maxBurdenScore(state.getMaxBurdenScore())
                .isOverThreshold(isOverThreshold)
                .percentage(percentage)
                .needsForceDecision(needsForceDecision)
                .activeContentCount((int) activeContentCount)
                .finalKeepCount((int) finalKeepCount)
                .maxFinalKeepCount(appProperties.getMaxFinalKeepCount())
                .forceDecisionThreshold(appProperties.getForceDecisionThreshold())
                .build();
    }
    
    @Transactional
    public void addBurdenScore(int amount) {
        UserState state = getOrCreateUserState();
        state.setBurdenScore(state.getBurdenScore() + amount);
        userStateRepository.save(state);
    }
    
    @Transactional
    public void reduceBurdenScore(int amount) {
        UserState state = getOrCreateUserState();
        int newScore = Math.max(0, state.getBurdenScore() - amount);
        state.setBurdenScore(newScore);
        userStateRepository.save(state);
    }
    
    public boolean canPerformAction() {
        UserState state = getOrCreateUserState();
        return state.getBurdenScore() < state.getMaxBurdenScore();
    }
    
    public boolean canCreateContent() {
        long activeContentCount = contentRepository.countByStatus(Content.ContentStatus.ACTIVE);
        return canPerformAction() && activeContentCount < appProperties.getMaxContentCount();
    }
    
    public boolean canSetFinalKeep() {
        long finalKeepCount = contentRepository.countByStatusAndIsFinalKeepTrue(Content.ContentStatus.ACTIVE);
        return finalKeepCount < appProperties.getMaxFinalKeepCount();
    }
}
