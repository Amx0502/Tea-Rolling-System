package com.yongxing.tea.mapper;

import com.yongxing.tea.entity.TeaVariety;
import org.apache.ibatis.annotations.*;

import java.util.List;

@Mapper
public interface TeaVarietyMapper {

    @Select("SELECT * FROM tea_variety WHERE category_id = #{categoryId}")
    List<TeaVariety> findByCategoryId(Integer categoryId);

    @Select("SELECT * FROM tea_variety WHERE id = #{id}")
    TeaVariety findById(Integer id);

    @Select("SELECT * FROM tea_variety")
    List<TeaVariety> findAll();

    @Insert("INSERT INTO tea_variety (category_id, name, leaf_type, description) " +
            "VALUES (#{categoryId}, #{name}, #{leafType}, #{description})")
    @Options(useGeneratedKeys = true, keyProperty = "id")
    int insert(TeaVariety variety);

    @Update("UPDATE tea_variety SET category_id=#{categoryId}, name=#{name}, leaf_type=#{leafType}, description=#{description} WHERE id=#{id}")
    int update(TeaVariety variety);

    @Delete("DELETE FROM tea_variety WHERE id = #{id}")
    int deleteById(Integer id);

    @Delete("DELETE FROM tea_variety WHERE category_id = #{categoryId}")
    int deleteByCategoryId(Integer categoryId);
}
