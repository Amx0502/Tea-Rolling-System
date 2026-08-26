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
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.when;

class RecommendServiceTest {

    private ProcessParameterMapper parameterMapper;
    private ProcessStageMapper stageMapper;
    private OriginMapper originMapper;
    private RecommendService service;

    @BeforeEach
    void setUp() {
        parameterMapper = mock(ProcessParameterMapper.class);
        stageMapper = mock(ProcessStageMapper.class);
        originMapper = mock(OriginMapper.class);
        service = new RecommendService(parameterMapper, stageMapper, originMapper);
    }

    @Test
    void recommendationRanksCandidatesAndReturnsScoreExplanation() {
        ProcessParameter exact = parameter(1, 4, 1, 2, 2, "嫩叶", LocalDate.of(2024, 6, 1));
        ProcessParameter partial = parameter(2, 4, 2, 1, 2, "老叶", LocalDate.of(2024, 6, 5));
        when(parameterMapper.findRecommendationCandidates(any(ProcessParameter.class)))
                .thenReturn(List.of(partial, exact));
        when(stageMapper.findByParameterId(any())).thenReturn(List.of(stage(1, 40, 10, 100)));

        QueryRecommendRequest request = new QueryRecommendRequest();
        request.setCategoryId(4);
        request.setVarietyId(1);
        request.setEquipmentId(2);
        request.setOriginId(2);
        request.setLeafAge("嫩叶");
        request.setProcessDate(LocalDate.of(2024, 6, 1));

        List<RecommendResult> results = service.queryRecommend(request);

        assertEquals(2, results.size());
        assertEquals(1, results.get(0).getParameter().getId());
        assertEquals(37, results.get(0).getTotalScore());
        assertEquals(16, results.get(1).getTotalScore());
        assertTrue(results.get(0).getMatchReasons().contains("设备匹配（+6分）"));
        assertEquals(0L, results.get(0).getDateDistanceDays());
    }

    @Test
    void optimizationUsesTopRecommendationAndReturnsTraceableFactors() {
        ProcessParameter base = parameter(7, 4, 1, 2, 2, "嫩叶", LocalDate.of(2024, 6, 1));
        base.setMoistureContent(new BigDecimal("72.00"));
        when(parameterMapper.findRecommendationCandidates(any(ProcessParameter.class)))
                .thenReturn(List.of(base));
        when(stageMapper.findByParameterId(7)).thenReturn(List.of(stage(1, 40, 10, 100)));
        Origin origin = new Origin();
        origin.setAltitude(600);
        when(originMapper.findById(2)).thenReturn(origin);

        OptimizeRequest request = new OptimizeRequest();
        request.setCategoryId(4);
        request.setVarietyId(1);
        request.setEquipmentId(2);
        request.setOriginId(2);
        request.setLeafAge("嫩叶");
        request.setTeaWeight(12);
        request.setMoistureContent(new BigDecimal("76.00"));
        request.setAltitude(800);

        OptimizeResponse response = service.optimize(request);

        assertEquals(7, response.getBaseParameterId());
        assertEquals(32, response.getRecommendationScore());
        assertEquals(1.02, response.getAltitudeFactor(), 0.00001);
        assertEquals(1.08, response.getMoistureFactor(), 0.00001);
        assertEquals(41, response.getOptimized().getStages().get(0).getSpeedMin());
        assertEquals(11, response.getOptimized().getStages().get(0).getDuration());
        assertEquals(106, response.getOptimized().getStages().get(0).getPressure());
        assertEquals(RecommendService.FORMULA_VERSION, response.getFormulaVersion());
    }

    private ProcessParameter parameter(int id, int categoryId, int varietyId, int equipmentId,
                                       int originId, String leafAge, LocalDate processDate) {
        ProcessParameter parameter = new ProcessParameter();
        parameter.setId(id);
        parameter.setCategoryId(categoryId);
        parameter.setVarietyId(varietyId);
        parameter.setEquipmentId(equipmentId);
        parameter.setOriginId(originId);
        parameter.setLeafAge(leafAge);
        parameter.setProcessDate(processDate);
        parameter.setTeaWeight(10);
        parameter.setMoistureContent(new BigDecimal("72.00"));
        parameter.setCategoryName("乌龙茶");
        parameter.setVarietyName("水仙");
        parameter.setEquipmentModel("YX-6CRT-35B");
        parameter.setOriginName("福建武夷山");
        return parameter;
    }

    private ProcessStage stage(int stageNo, int speed, int duration, int pressure) {
        ProcessStage stage = new ProcessStage();
        stage.setStageNo(stageNo);
        stage.setStageName("中压过渡");
        stage.setSpeedMin(speed);
        stage.setSpeedMax(speed);
        stage.setDuration(duration);
        stage.setPressure(pressure);
        return stage;
    }
}
