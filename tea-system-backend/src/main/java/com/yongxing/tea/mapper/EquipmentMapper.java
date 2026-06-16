package com.yongxing.tea.mapper;

import com.yongxing.tea.entity.Equipment;
import org.apache.ibatis.annotations.*;

import java.util.List;

@Mapper
public interface EquipmentMapper {

    @Select("SELECT * FROM equipment")
    List<Equipment> findAll();

    @Select("SELECT * FROM equipment WHERE id = #{id}")
    Equipment findById(Integer id);

    @Insert("INSERT INTO equipment (equipment_id, model, name, specification, status, purchase_date) " +
            "VALUES (#{equipmentId}, #{model}, #{name}, #{specification}, #{status}, #{purchaseDate})")
    @Options(useGeneratedKeys = true, keyProperty = "id")
    int insert(Equipment equipment);

    @Update("UPDATE equipment SET equipment_id=#{equipmentId}, model=#{model}, name=#{name}, " +
            "specification=#{specification}, status=#{status}, purchase_date=#{purchaseDate} WHERE id=#{id}")
    int update(Equipment equipment);

    @Delete("DELETE FROM equipment WHERE id = #{id}")
    int deleteById(Integer id);
}
