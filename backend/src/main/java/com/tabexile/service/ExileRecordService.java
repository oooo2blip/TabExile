package com.tabexile.service;

import com.tabexile.dto.ExileRecordResponse;
import com.tabexile.entity.ExileRecord;
import com.tabexile.repository.ExileRecordRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
public class ExileRecordService {
    
    private final ExileRecordRepository exileRecordRepository;
    
    public ExileRecord save(ExileRecord record) {
        return exileRecordRepository.save(record);
    }
    
    public List<ExileRecordResponse> getAllRecords() {
        List<ExileRecord> records = exileRecordRepository.findAllByOrderByExiledAtDesc();
        return records.stream()
                .map(this::toResponse)
                .collect(Collectors.toList());
    }
    
    private ExileRecordResponse toResponse(ExileRecord record) {
        return ExileRecordResponse.builder()
                .id(record.getId())
                .contentSummary(record.getContentSummary())
                .exiledAt(record.getExiledAt())
                .exileType(record.getExileType())
                .build();
    }
}
