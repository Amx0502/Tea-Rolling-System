package com.yongxing.tea.mapper;

import com.yongxing.tea.entity.ProcessStage;
import org.apache.ibatis.annotations.*;

import java.util.List;

@Mapper
public interface ProcessStageMapper {

    @Select("SELECT * FROM process_stage WHERE parameter_id = #{parameterId} ORDER BY stage_no")
    List<ProcessStage> findByParameterId(Integer parameterId);

    @Insert("INSERT INTO process_stage (parameter_id, stage_no, stage_name, speed_min, speed_max, duration, pressure) " +
            "VALUES (#{parameterId}, #{stageNo}, #{stageName}, #{speedMin}, #{speedMax}, #{duration}, #{pressure})")
    @Options(useGeneratedKeys = true, keyProperty = "id")
    int insert(ProcessStage stage);

    @Delete("DELETE FROM process_stage WHERE parameter_id = #{parameterId}")
    int deleteByParameterId(Integer parameterId);
}
