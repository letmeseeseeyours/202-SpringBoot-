package com.example.studyroom.mapper;

import com.example.spring_seatreservation.Bean.StudyRoom;
import org.apache.ibatis.annotations.*;

import java.util.List;

/**
 * 自习室位置配置 Mapper（用于签到位置验证）
 * 【新增】限时单次签到码+位置验证 双重签到功能
 */
@Mapper
public interface StudyRoomMapper {

    @Select("SELECT id, name, latitude, longitude, create_time, update_time FROM study_room ORDER BY id")
    List<StudyRoom> selectAll();

    @Select("SELECT id, name, latitude, longitude, create_time, update_time FROM study_room WHERE id = #{id}")
    StudyRoom selectById(@Param("id") Long id);

    @Select("SELECT id, name, latitude, longitude, create_time, update_time FROM study_room WHERE name = #{name} LIMIT 1")
    StudyRoom selectByName(@Param("name") String name);

    @Insert("INSERT INTO study_room (name, latitude, longitude) VALUES (#{name}, #{latitude}, #{longitude})")
    @Options(useGeneratedKeys = true, keyProperty = "id")
    int insert(StudyRoom room);

    @Update("UPDATE study_room SET name = #{name}, latitude = #{latitude}, longitude = #{longitude}, update_time = NOW() WHERE id = #{id}")
    int update(StudyRoom room);

    @Delete("DELETE FROM study_room WHERE id = #{id}")
    int deleteById(@Param("id") Long id);
}
