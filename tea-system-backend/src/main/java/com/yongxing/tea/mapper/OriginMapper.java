package com.yongxing.tea.mapper;

import com.yongxing.tea.entity.Origin;
import org.apache.ibatis.annotations.*;

import java.util.List;

@Mapper
public interface OriginMapper {

    @Select("SELECT * FROM origin")
    List<Origin> findAll();

    @Select("SELECT * FROM origin WHERE id = #{id}")
    Origin findById(Integer id);

    @Insert("INSERT INTO origin (origin_id, name, region, altitude, description) " +
            "VALUES (#{originId}, #{name}, #{region}, #{altitude}, #{description})")
    @Options(useGeneratedKeys = true, keyProperty = "id")
    int insert(Origin origin);

    @Update("UPDATE origin SET origin_id=#{originId}, name=#{name}, region=#{region}, altitude=#{altitude}, description=#{description} WHERE id=#{id}")
    int update(Origin origin);

    @Delete("DELETE FROM origin WHERE id = #{id}")
    int deleteById(Integer id);
}
