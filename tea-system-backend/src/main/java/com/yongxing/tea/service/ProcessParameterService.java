package com.yongxing.tea.service;

import com.yongxing.tea.dto.ProcessParamRequest;
import com.yongxing.tea.dto.StageRequest;
import com.yongxing.tea.entity.ProcessParameter;
import com.yongxing.tea.entity.ProcessStage;
import com.yongxing.tea.mapper.ProcessParameterMapper;
import com.yongxing.tea.mapper.ProcessStageMapper;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.HashSet;
import java.util.Set;

@Service
@RequiredArgsConstructor
public class ProcessParameterService {

    private final ProcessParameterMapper parameterMapper;
    private final ProcessStageMapper stageMapper;

    public List<ProcessParameter> findByCondition(ProcessParameter param) {
        List<ProcessParameter> list = parameterMapper.findByCondition(param);
        for (ProcessParameter p : list) {
            p.setStages(stageMapper.findByParameterId(p.getId()));
        }
        return list;
    }

    public ProcessParameter findById(Integer id) {
        ProcessParameter param = parameterMapper.findById(id);
        if (param != null) {
            param.setStages(stageMapper.findByParameterId(id));
        }
        return param;
    }

    @Transactional
    public void save(ProcessParamRequest request) {
        ProcessParameter param = new ProcessParameter();
        param.setId(request.getId());
        param.setCategoryId(request.getCategoryId());
        param.setVarietyId(request.getVarietyId());
        param.setEquipmentId(request.getEquipmentId());
        param.setOriginId(request.getOriginId());
        param.setTeaGrade(request.getTeaGrade());
        param.setLeafAge(request.getLeafAge());
        param.setTeaWeight(request.getTeaWeight());
        param.setMoistureContent(request.getMoistureContent());
        param.setProcessDate(request.getProcessDate());
        param.setRemark(request.getRemark());

        List<StageRequest> stages = request.getStages();
        int totalDuration = 0;
        if (stages != null) {
            Set<Integer> stageNumbers = new HashSet<>();
            for (StageRequest s : stages) {
                if (!stageNumbers.add(s.getStageNo())) {
                    throw new IllegalArgumentException("阶段序号不能重复：" + s.getStageNo());
                }
                if (s.getSpeedMin() > s.getSpeedMax()) {
                    throw new IllegalArgumentException("阶段" + s.getStageNo() + "的最低转速不能大于最高转速");
                }
                totalDuration += s.getDuration();
            }
        }
        param.setStageCount(stages != null ? stages.size() : 0);
        param.setTotalDuration(totalDuration);

        if (param.getId() == null) {
            parameterMapper.insert(param);
        } else {
            parameterMapper.update(param);
            stageMapper.deleteByParameterId(param.getId());
        }

        if (stages != null) {
            for (StageRequest s : stages) {
                ProcessStage stage = new ProcessStage();
                stage.setParameterId(param.getId());
                stage.setStageNo(s.getStageNo());
                stage.setStageName(s.getStageName());
                stage.setSpeedMin(s.getSpeedMin());
                stage.setSpeedMax(s.getSpeedMax());
                stage.setDuration(s.getDuration());
                stage.setPressure(s.getPressure());
                stageMapper.insert(stage);
            }
        }
    }

    @Transactional
    public void delete(Integer id) {
        stageMapper.deleteByParameterId(id);
        parameterMapper.deleteById(id);
    }
}
