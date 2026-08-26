package com.yongxing.tea.mapper;

import com.yongxing.tea.entity.ProcessParameter;
import org.apache.ibatis.annotations.*;

import java.util.List;

@Mapper
public interface ProcessParameterMapper {

    @Select("<script>" +
            "SELECT p.*, c.name as category_name, v.name as variety_name, e.model as equipment_model, o.name as origin_name " +
            "FROM process_parameter p " +
            "LEFT JOIN tea_category c ON p.category_id = c.id " +
            "LEFT JOIN tea_variety v ON p.variety_id = v.id " +
            "LEFT JOIN equipment e ON p.equipment_id = e.id " +
            "LEFT JOIN origin o ON p.origin_id = o.id " +
            "<where>" +
            "<if test='categoryId != null'> AND p.category_id = #{categoryId}</if>" +
            "<if test='varietyId != null'> AND p.variety_id = #{varietyId}</if>" +
            "<if test='equipmentId != null'> AND p.equipment_id = #{equipmentId}</if>" +
            "<if test='originId != null'> AND p.origin_id = #{originId}</if>" +
            "<if test='leafAge != null'> AND p.leaf_age = #{leafAge}</if>" +
            "<if test='processDate != null'> AND p.process_date BETWEEN DATE_SUB(#{processDate}, INTERVAL 30 DAY) AND DATE_ADD(#{processDate}, INTERVAL 30 DAY)</if>" +
            "</where>" +
            "ORDER BY p.id DESC" +
            "</script>")
    List<ProcessParameter> findByCondition(ProcessParameter param);

    /**
     * 推荐候选集只使用茶类和日期窗口进行约束，其余维度由服务层评分，
     * 避免先完全匹配后再评分导致“部分匹配”失效。
     */
    @Select("<script>" +
            "SELECT p.*, c.name as category_name, v.name as variety_name, e.model as equipment_model, o.name as origin_name " +
            "FROM process_parameter p " +
            "LEFT JOIN tea_category c ON p.category_id = c.id " +
            "LEFT JOIN tea_variety v ON p.variety_id = v.id " +
            "LEFT JOIN equipment e ON p.equipment_id = e.id " +
            "LEFT JOIN origin o ON p.origin_id = o.id " +
            "<where>" +
            "<if test='categoryId != null'> AND p.category_id = #{categoryId}</if>" +
            "<if test='processDate != null'> AND p.process_date BETWEEN DATE_SUB(#{processDate}, INTERVAL 30 DAY) AND DATE_ADD(#{processDate}, INTERVAL 30 DAY)</if>" +
            "</where>" +
            "ORDER BY p.id DESC" +
            "</script>")
    List<ProcessParameter> findRecommendationCandidates(ProcessParameter param);

    @Select("SELECT p.*, c.name as category_name, v.name as variety_name, e.model as equipment_model, o.name as origin_name " +
            "FROM process_parameter p " +
            "LEFT JOIN tea_category c ON p.category_id = c.id " +
            "LEFT JOIN tea_variety v ON p.variety_id = v.id " +
            "LEFT JOIN equipment e ON p.equipment_id = e.id " +
            "LEFT JOIN origin o ON p.origin_id = o.id " +
            "WHERE p.id = #{id}")
    ProcessParameter findById(Integer id);

    @Insert("INSERT INTO process_parameter (category_id, variety_id, equipment_id, origin_id, tea_grade, leaf_age, " +
            "tea_weight, moisture_content, process_date, stage_count, total_duration, remark) " +
            "VALUES (#{categoryId}, #{varietyId}, #{equipmentId}, #{originId}, #{teaGrade}, #{leafAge}, " +
            "#{teaWeight}, #{moistureContent}, #{processDate}, #{stageCount}, #{totalDuration}, #{remark})")
    @Options(useGeneratedKeys = true, keyProperty = "id")
    int insert(ProcessParameter param);

    @Update("UPDATE process_parameter SET category_id=#{categoryId}, variety_id=#{varietyId}, equipment_id=#{equipmentId}, " +
            "origin_id=#{originId}, tea_grade=#{teaGrade}, leaf_age=#{leafAge}, tea_weight=#{teaWeight}, " +
            "moisture_content=#{moistureContent}, process_date=#{processDate}, stage_count=#{stageCount}, " +
            "total_duration=#{totalDuration}, remark=#{remark} WHERE id=#{id}")
    int update(ProcessParameter param);

    @Delete("DELETE FROM process_parameter WHERE id = #{id}")
    int deleteById(Integer id);
}
