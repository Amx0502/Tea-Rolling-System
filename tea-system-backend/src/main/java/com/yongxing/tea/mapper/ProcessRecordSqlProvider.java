package com.yongxing.tea.mapper;

import com.yongxing.tea.entity.ProcessRecord;
import org.apache.ibatis.jdbc.SQL;

public class ProcessRecordSqlProvider {

    public String findByCondition(ProcessRecord record) {
        return new SQL() {{
            SELECT("r.*, c.name as category_name, v.name as variety_name, e.model as equipment_model, o.name as origin_name");
            FROM("process_record r");
            LEFT_OUTER_JOIN("tea_category c ON r.category_id = c.id");
            LEFT_OUTER_JOIN("tea_variety v ON r.variety_id = v.id");
            LEFT_OUTER_JOIN("equipment e ON r.equipment_id = e.id");
            LEFT_OUTER_JOIN("origin o ON r.origin_id = o.id");
            if (record.getCategoryId() != null) {
                WHERE("r.category_id = #{categoryId}");
            }
            if (record.getVarietyId() != null) {
                WHERE("r.variety_id = #{varietyId}");
            }
            if (record.getEquipmentId() != null) {
                WHERE("r.equipment_id = #{equipmentId}");
            }
            if (record.getOriginId() != null) {
                WHERE("r.origin_id = #{originId}");
            }
            if (record.getLeafAge() != null && !record.getLeafAge().isEmpty()) {
                WHERE("r.leaf_age = #{leafAge}");
            }
            if (record.getProcessDate() != null) {
                WHERE("r.process_date = #{processDate}");
            }
            ORDER_BY("r.id DESC");
        }}.toString();
    }
}
