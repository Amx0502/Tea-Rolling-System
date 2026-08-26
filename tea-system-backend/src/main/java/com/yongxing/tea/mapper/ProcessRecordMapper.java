package com.yongxing.tea.mapper;

import com.yongxing.tea.entity.ProcessRecord;
import org.apache.ibatis.annotations.*;

import java.util.List;

@Mapper
public interface ProcessRecordMapper {

    @Select("SELECT r.*, c.name as category_name, v.name as variety_name, e.model as equipment_model, o.name as origin_name " +
            "FROM process_record r " +
            "LEFT JOIN tea_category c ON r.category_id = c.id " +
            "LEFT JOIN tea_variety v ON r.variety_id = v.id " +
            "LEFT JOIN equipment e ON r.equipment_id = e.id " +
            "LEFT JOIN origin o ON r.origin_id = o.id " +
            "ORDER BY r.id DESC")
    List<ProcessRecord> findAll();

    @Insert("INSERT INTO process_record (category_id, variety_id, equipment_id, origin_id, tea_grade, leaf_age, " +
            "tea_weight, moisture_content, process_date, operator, actual_stages, base_parameter_id, " +
            "base_altitude, input_altitude, base_moisture_content, input_moisture_content, altitude_factor, " +
            "moisture_factor, formula_version, remark) " +
            "VALUES (#{categoryId}, #{varietyId}, #{equipmentId}, #{originId}, #{teaGrade}, #{leafAge}, " +
            "#{teaWeight}, #{moistureContent}, #{processDate}, #{operator}, #{actualStages}, #{baseParameterId}, " +
            "#{baseAltitude}, #{inputAltitude}, #{baseMoistureContent}, #{inputMoistureContent}, #{altitudeFactor}, " +
            "#{moistureFactor}, #{formulaVersion}, #{remark})")
    @Options(useGeneratedKeys = true, keyProperty = "id")
    int insert(ProcessRecord record);

    @Select("SELECT r.*, c.name as category_name, v.name as variety_name, e.model as equipment_model, o.name as origin_name " +
            "FROM process_record r " +
            "LEFT JOIN tea_category c ON r.category_id = c.id " +
            "LEFT JOIN tea_variety v ON r.variety_id = v.id " +
            "LEFT JOIN equipment e ON r.equipment_id = e.id " +
            "LEFT JOIN origin o ON r.origin_id = o.id " +
            "WHERE r.id = #{id}")
    ProcessRecord findById(Integer id);

    @SelectProvider(type = ProcessRecordSqlProvider.class, method = "findByCondition")
    List<ProcessRecord> findByCondition(ProcessRecord record);

    @Delete("DELETE FROM process_record WHERE id = #{id}")
    int deleteById(Integer id);
}
