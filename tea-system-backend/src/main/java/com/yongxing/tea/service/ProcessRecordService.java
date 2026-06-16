package com.yongxing.tea.service;

import com.fasterxml.jackson.core.type.TypeReference;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.yongxing.tea.entity.ProcessRecord;
import com.yongxing.tea.entity.ProcessStage;
import com.yongxing.tea.mapper.ProcessRecordMapper;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
@RequiredArgsConstructor
public class ProcessRecordService {

    private final ProcessRecordMapper recordMapper;
    private final ObjectMapper objectMapper = new ObjectMapper();

    public List<ProcessRecord> findAll() {
        return recordMapper.findAll();
    }

    public List<ProcessRecord> findByCondition(ProcessRecord condition) {
        return recordMapper.findByCondition(condition);
    }

    public ProcessRecord getById(Integer id) {
        ProcessRecord record = recordMapper.findById(id);
        if (record != null && record.getActualStages() != null && !record.getActualStages().isEmpty()) {
            try {
                List<ProcessStage> stages = objectMapper.readValue(record.getActualStages(), new TypeReference<List<ProcessStage>>() {});
                record.setStages(stages);
            } catch (Exception e) {
                // ignore parse error
            }
        }
        return record;
    }

    public void save(ProcessRecord record) {
        recordMapper.insert(record);
    }

    public void delete(Integer id) {
        recordMapper.deleteById(id);
    }
}
