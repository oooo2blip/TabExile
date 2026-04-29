package com.tabexile.entity;

import jakarta.persistence.*;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
@Entity
@Table(name = "user_state")
public class UserState {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;
    
    @Column(nullable = false)
    private Integer burdenScore;
    
    @Column(nullable = false)
    private Integer maxBurdenScore;
    
    @PrePersist
    public void prePersist() {
        if (burdenScore == null) {
            burdenScore = 0;
        }
        if (maxBurdenScore == null) {
            maxBurdenScore = 100;
        }
    }
}
