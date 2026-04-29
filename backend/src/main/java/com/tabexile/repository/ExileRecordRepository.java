package com.tabexile.repository;

import com.tabexile.entity.ExileRecord;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface ExileRecordRepository extends JpaRepository<ExileRecord, Long> {
    
    List<ExileRecord> findAllByOrderByExiledAtDesc();
}
