package com.yongxing.tea.mapper;

import com.yongxing.tea.entity.TeaCategory;
import org.apache.ibatis.annotations.*;

import java.util.List;

@Mapper
public interface TeaCategoryMapper {

    @Select("SELECT * FROM tea_category")
    List<TeaCategory> findAll();

    @Select("SELECT * FROM tea_category WHERE id = #{id}")
    TeaCategory findById(Integer id);

    @Insert("INSERT INTO tea_category (name, description, features, representatives, liquor_color, taste) " +
            "VALUES (#{name}, #{description}, #{features}, #{representatives}, #{liquorColor}, #{taste})")
    @Options(useGeneratedKeys = true, keyProperty = "id")
    int insert(TeaCategory category);

    @Update("UPDATE tea_category SET name=#{name}, description=#{description}, features=#{features}, " +
            "representatives=#{representatives}, liquor_color=#{liquorColor}, taste=#{taste} WHERE id=#{id}")
    int update(TeaCategory category);

    @Delete("DELETE FROM tea_category WHERE id = #{id}")
    int deleteById(Integer id);
}
