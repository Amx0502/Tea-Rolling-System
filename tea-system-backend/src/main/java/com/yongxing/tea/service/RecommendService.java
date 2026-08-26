package com.yongxing.tea.service;

import com.yongxing.tea.dto.OptimizeRequest;
import com.yongxing.tea.dto.OptimizeResponse;
import com.yongxing.tea.dto.QueryRecommendRequest;
import com.yongxing.tea.dto.RecommendResult;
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

    public static final String FORMULA_VERSION = "ROLLING-OPT-1.0";

    private final ProcessParameterMapper parameterMapper;
    private final ProcessStageMapper stageMapper;
    private final OriginMapper originMapper;

    public List<RecommendResult> queryRecommend(QueryRecommendRequest request) {
        ProcessParameter condition = new ProcessParameter();
        condition.setCategoryId(request.getCategoryId());
        condition.setProcessDate(request.getProcessDate());

        List<ProcessParameter> list = parameterMapper.findRecommendationCandidates(condition);
        for (ProcessParameter p : list) {
            p.setStages(stageMapper.findByParameterId(p.getId()));
        }

        List<RecommendResult> results = new ArrayList<>();
        for (ProcessParameter parameter : list) {
            results.add(buildRecommendResult(parameter, request));
        }
        results.sort(Comparator
                .comparingInt(RecommendResult::getTotalScore).reversed()
                .thenComparing(r -> r.getDateDistanceDays() == null ? Long.MAX_VALUE : r.getDateDistanceDays())
                .thenComparing(r -> r.getParameter().getId(), Comparator.nullsLast(Comparator.reverseOrder())));
        return results;
    }

    private RecommendResult buildRecommendResult(ProcessParameter p, QueryRecommendRequest req) {
        Map<String, Integer> scores = new LinkedHashMap<>();
        List<String> reasons = new ArrayList<>();
        int score = 0;
        score += scoreDimension("茶类", 10, req.getCategoryId(), p.getCategoryId(), scores, reasons);
        score += scoreDimension("品种", 8, req.getVarietyId(), p.getVarietyId(), scores, reasons);
        score += scoreDimension("设备", 6, req.getEquipmentId(), p.getEquipmentId(), scores, reasons);
        score += scoreDimension("产地", 4, req.getOriginId(), p.getOriginId(), scores, reasons);
        score += scoreDimension("叶龄", 4, req.getLeafAge(), p.getLeafAge(), scores, reasons);

        Long daysDiff = null;
        int dateScore = 0;
        if (req.getProcessDate() != null && p.getProcessDate() != null) {
            daysDiff = Math.abs(java.time.temporal.ChronoUnit.DAYS.between(req.getProcessDate(), p.getProcessDate()));
            if (daysDiff == 0) dateScore = 5;
            else if (daysDiff <= 3) dateScore = 3;
            else if (daysDiff <= 7) dateScore = 2;
            else if (daysDiff <= 15) dateScore = 1;
            reasons.add("工艺日期相差" + daysDiff + "天（+" + dateScore + "分）");
        }
        scores.put("工艺日期", dateScore);
        score += dateScore;

        RecommendResult result = new RecommendResult();
        result.setParameter(p);
        result.setTotalScore(score);
        result.setDimensionScores(scores);
        result.setMatchReasons(reasons);
        result.setDateDistanceDays(daysDiff);
        return result;
    }

    private int scoreDimension(String label, int weight, Object expected, Object actual,
                               Map<String, Integer> scores, List<String> reasons) {
        int dimensionScore = expected != null && expected.equals(actual) ? weight : 0;
        scores.put(label, dimensionScore);
        if (expected != null) {
            reasons.add(label + (dimensionScore > 0 ? "匹配（+" + weight + "分）" : "未匹配（+0分）"));
        }
        return dimensionScore;
    }

    public OptimizeResponse optimize(OptimizeRequest request) {
        validateOptimizeRequest(request);

        QueryRecommendRequest recommendRequest = new QueryRecommendRequest();
        recommendRequest.setCategoryId(request.getCategoryId());
        recommendRequest.setVarietyId(request.getVarietyId());
        recommendRequest.setEquipmentId(request.getEquipmentId());
        recommendRequest.setOriginId(request.getOriginId());
        recommendRequest.setLeafAge(request.getLeafAge());
        List<RecommendResult> candidates = queryRecommend(recommendRequest);

        if (candidates.isEmpty()) {
            throw new RuntimeException("未找到匹配的标准工艺参数");
        }

        RecommendResult selected = candidates.get(0);
        ProcessParameter base = selected.getParameter();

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
        optimized.setId(null);
        optimized.setProcessDate(LocalDate.now());
        optimized.setTeaWeight(request.getTeaWeight());
        optimized.setMoistureContent(request.getMoistureContent());

        // 海拔每相对基准升高100米：转速和时长增加1%，压力按倒数方向调整。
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
            int speedMin = (int) Math.round(valueOrZero(stage.getSpeedMin()) * altitudeFactor);
            int speedMax = (int) Math.round(valueOrZero(stage.getSpeedMax()) * altitudeFactor);
            adjusted.setSpeedMin(speedMin);
            adjusted.setSpeedMax(speedMax);

            // 时长调整
            int duration = (int) Math.round(valueOrZero(stage.getDuration()) * altitudeFactor * moistureFactor);
            adjusted.setDuration(Math.max(1, duration));
            totalDuration += adjusted.getDuration();

            // 压力调整
            int pressure = (int) Math.round(valueOrZero(stage.getPressure()) * moistureFactor / altitudeFactor);
            adjusted.setPressure(Math.max(0, pressure));

            adjustedStages.add(adjusted);
        }

        optimized.setStages(adjustedStages);
        optimized.setStageCount(adjustedStages.size());
        optimized.setTotalDuration(totalDuration);
        optimized.setRemark("基于标准工艺#" + base.getId() + "自动优化生成（公式版本：" + FORMULA_VERSION
                + "，海拔系数：" + round(altitudeFactor) + "，含水率系数：" + round(moistureFactor) + "）");

        OptimizeResponse response = new OptimizeResponse();
        response.setBaseParameterId(base.getId());
        response.setRecommendationScore(selected.getTotalScore());
        response.setOriginal(original);
        response.setOptimized(optimized);
        response.setAltitudeFactor(altitudeFactor);
        response.setMoistureFactor(moistureFactor);
        response.setBaseAltitude(baseAltitude);
        response.setInputAltitude(inputAltitude);
        response.setBaseMoistureContent(base.getMoistureContent());
        response.setInputMoistureContent(request.getMoistureContent());
        response.setFormulaVersion(FORMULA_VERSION);
        response.setAdjustmentNotes(List.of(
                "基准工艺来源：标准工艺#" + base.getId() + "，推荐得分" + selected.getTotalScore(),
                "转速 = 基准转速 × 海拔系数",
                "时长 = 基准时长 × 海拔系数 × 含水率系数，最小1分钟",
                "压力 = 基准压力 × 含水率系数 ÷ 海拔系数，最小0N"
        ));
        return response;
    }

    private void validateOptimizeRequest(OptimizeRequest request) {
        if (request.getCategoryId() == null) throw new IllegalArgumentException("请选择茶类");
        if (request.getVarietyId() == null) throw new IllegalArgumentException("请选择品种");
        if (request.getLeafAge() == null || request.getLeafAge().isBlank()) throw new IllegalArgumentException("请选择叶龄");
        if (request.getTeaWeight() == null || request.getTeaWeight() <= 0) throw new IllegalArgumentException("投茶量必须大于0kg");
        if (request.getMoistureContent() == null
                || request.getMoistureContent().compareTo(BigDecimal.ZERO) < 0
                || request.getMoistureContent().compareTo(new BigDecimal("100")) > 0) {
            throw new IllegalArgumentException("含水率必须在0%到100%之间");
        }
        if (request.getAltitude() != null && (request.getAltitude() < 0 || request.getAltitude() > 5000)) {
            throw new IllegalArgumentException("海拔必须在0m到5000m之间");
        }
    }

    private ProcessParameter copyParameter(ProcessParameter source) {
        ProcessParameter target = new ProcessParameter();
        target.setId(source.getId());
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

    private int valueOrZero(Integer value) {
        return value == null ? 0 : value;
    }
}
