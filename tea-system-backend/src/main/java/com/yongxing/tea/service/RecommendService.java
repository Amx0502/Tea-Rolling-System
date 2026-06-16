package com.yongxing.tea.service;

import com.yongxing.tea.dto.OptimizeRequest;
import com.yongxing.tea.dto.OptimizeResponse;
import com.yongxing.tea.dto.QueryRecommendRequest;
import com.yongxing.tea.entity.Origin;
import com.yongxing.tea.entity.ProcessParameter;
import com.yongxing.tea.entity.ProcessStage;
import com.yongxing.tea.mapper.OriginMapper;
import com.yongxing.tea.mapper.ProcessParameterMapper;
import com.yongxing.tea.mapper.ProcessStageMapper;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.time.LocalDate;
import java.util.*;

@Service
@RequiredArgsConstructor
public class RecommendService {

    private final ProcessParameterMapper parameterMapper;
    private final ProcessStageMapper stageMapper;
    private final OriginMapper originMapper;

    public List<ProcessParameter> queryRecommend(QueryRecommendRequest request) {
        ProcessParameter condition = new ProcessParameter();
        condition.setCategoryId(request.getCategoryId());
        condition.setVarietyId(request.getVarietyId());
        condition.setEquipmentId(request.getEquipmentId());
        condition.setOriginId(request.getOriginId());
        condition.setLeafAge(request.getLeafAge());
        condition.setProcessDate(request.getProcessDate());

        List<ProcessParameter> list = parameterMapper.findByCondition(condition);
        for (ProcessParameter p : list) {
            p.setStages(stageMapper.findByParameterId(p.getId()));
        }

        // 加权排序：完全匹配 > 部分匹配
        list.sort((a, b) -> {
            int scoreA = calculateMatchScore(a, request);
            int scoreB = calculateMatchScore(b, request);
            return Integer.compare(scoreB, scoreA);
        });

        return list;
    }

    private int calculateMatchScore(ProcessParameter p, QueryRecommendRequest req) {
        int score = 0;
        if (req.getCategoryId() != null && req.getCategoryId().equals(p.getCategoryId())) score += 10;
        if (req.getVarietyId() != null && req.getVarietyId().equals(p.getVarietyId())) score += 8;
        if (req.getEquipmentId() != null && req.getEquipmentId().equals(p.getEquipmentId())) score += 6;
        if (req.getOriginId() != null && req.getOriginId().equals(p.getOriginId())) score += 4;
        if (req.getLeafAge() != null && req.getLeafAge().equals(p.getLeafAge())) score += 4;
        // 日期匹配：越接近目标日期分数越高
        if (req.getProcessDate() != null && p.getProcessDate() != null) {
            long daysDiff = Math.abs(java.time.temporal.ChronoUnit.DAYS.between(req.getProcessDate(), p.getProcessDate()));
            if (daysDiff == 0) score += 5;
            else if (daysDiff <= 3) score += 3;
            else if (daysDiff <= 7) score += 2;
            else if (daysDiff <= 15) score += 1;
        }
        return score;
    }

    public OptimizeResponse optimize(OptimizeRequest request) {
        // 先查询推荐参数
        List<ProcessParameter> candidates = parameterMapper.findByCondition(new ProcessParameter() {{
            setCategoryId(request.getCategoryId());
            setVarietyId(request.getVarietyId());
            setLeafAge(request.getLeafAge());
        }});

        if (candidates.isEmpty()) {
            throw new RuntimeException("未找到匹配的标准工艺参数");
        }

        // 取第一条作为基础参数
        ProcessParameter base = candidates.get(0);
        base.setStages(stageMapper.findByParameterId(base.getId()));

        // 获取基础参数的产地海拔（作为基准）
        int baseAltitude = 500;
        Origin baseOrigin = null;
        if (base.getOriginId() != null) {
            baseOrigin = originMapper.findById(base.getOriginId());
        }
        if (baseOrigin != null && baseOrigin.getAltitude() != null) {
            baseAltitude = baseOrigin.getAltitude();
        }

        // 用户输入的海拔（优先使用手动输入，否则使用当前选择产地的海拔）
        int inputAltitude = baseAltitude;
        if (request.getAltitude() != null) {
            inputAltitude = request.getAltitude();
        } else if (request.getOriginId() != null) {
            Origin selectedOrigin = originMapper.findById(request.getOriginId());
            if (selectedOrigin != null && selectedOrigin.getAltitude() != null) {
                inputAltitude = selectedOrigin.getAltitude();
            }
        }

        // 复制原始参数（用于对比展示）
        ProcessParameter original = copyParameter(base);
        original.setStages(copyStages(base.getStages()));
        original.setStageCount(original.getStages().size());
        original.setTotalDuration(base.getStages().stream().mapToInt(ProcessStage::getDuration).sum());
        original.setTeaWeight(base.getTeaWeight());
        original.setMoistureContent(base.getMoistureContent());
        original.setProcessDate(base.getProcessDate());

        // 复制并调整参数
        ProcessParameter optimized = copyParameter(base);
        optimized.setProcessDate(LocalDate.now());
        optimized.setTeaWeight(request.getTeaWeight());
        optimized.setMoistureContent(request.getMoistureContent());

        // 海拔调整系数：基于用户输入海拔 vs 基础参数产地海拔的差值
        // 海拔每升高100米（相对基础参数产地），转速增加1%，时长减少1%，压力减少1%
        double altitudeFactor = 1.0 + (inputAltitude - baseAltitude) / 100.0 * 0.01;

        // 含水率调整系数：基于用户输入含水率 vs 基础参数含水率的差值
        // 含水率每增加1%（相对基础参数），时长增加2%，压力增加1%
        double moistureFactor = 1.0;
        if (request.getMoistureContent() != null && base.getMoistureContent() != null) {
            double diff = request.getMoistureContent().doubleValue() - base.getMoistureContent().doubleValue();
            moistureFactor = 1.0 + diff * 0.02;
        }

        List<ProcessStage> adjustedStages = new ArrayList<>();
        int totalDuration = 0;
        for (ProcessStage stage : base.getStages()) {
            ProcessStage adjusted = new ProcessStage();
            adjusted.setStageNo(stage.getStageNo());
            adjusted.setStageName(stage.getStageName());

            // 转速调整
            int speedMin = (int) Math.round(stage.getSpeedMin() * altitudeFactor);
            int speedMax = (int) Math.round(stage.getSpeedMax() * altitudeFactor);
            adjusted.setSpeedMin(speedMin);
            adjusted.setSpeedMax(speedMax);

            // 时长调整
            int duration = (int) Math.round(stage.getDuration() * altitudeFactor * moistureFactor);
            adjusted.setDuration(Math.max(1, duration));
            totalDuration += adjusted.getDuration();

            // 压力调整
            int pressure = (int) Math.round(stage.getPressure() * moistureFactor / altitudeFactor);
            adjusted.setPressure(Math.max(0, pressure));

            adjustedStages.add(adjusted);
        }

        optimized.setStages(adjustedStages);
        optimized.setStageCount(adjustedStages.size());
        optimized.setTotalDuration(totalDuration);
        optimized.setRemark("基于标准工艺自动优化生成（海拔系数：" + round(altitudeFactor) + "，含水率系数：" + round(moistureFactor) + "）");

        OptimizeResponse response = new OptimizeResponse();
        response.setOriginal(original);
        response.setOptimized(optimized);
        response.setAltitudeFactor(altitudeFactor);
        response.setMoistureFactor(moistureFactor);
        return response;
    }

    private ProcessParameter copyParameter(ProcessParameter source) {
        ProcessParameter target = new ProcessParameter();
        target.setCategoryId(source.getCategoryId());
        target.setVarietyId(source.getVarietyId());
        target.setEquipmentId(source.getEquipmentId());
        target.setOriginId(source.getOriginId());
        target.setTeaGrade(source.getTeaGrade());
        target.setLeafAge(source.getLeafAge());
        target.setCategoryName(source.getCategoryName());
        target.setVarietyName(source.getVarietyName());
        target.setEquipmentModel(source.getEquipmentModel());
        target.setOriginName(source.getOriginName());
        return target;
    }

    private List<ProcessStage> copyStages(List<ProcessStage> source) {
        List<ProcessStage> list = new ArrayList<>();
        for (ProcessStage s : source) {
            ProcessStage t = new ProcessStage();
            t.setStageNo(s.getStageNo());
            t.setStageName(s.getStageName());
            t.setSpeedMin(s.getSpeedMin());
            t.setSpeedMax(s.getSpeedMax());
            t.setDuration(s.getDuration());
            t.setPressure(s.getPressure());
            list.add(t);
        }
        return list;
    }

    private double round(double value) {
        return new BigDecimal(value).setScale(3, RoundingMode.HALF_UP).doubleValue();
    }
}
