package org.example.mapper;

import org.apache.ibatis.annotations.*;
import org.example.pojo.Clazz;

import java.util.List;

@Mapper
public interface ClazzMapper {



    @Select("select c.*,e.name as masterName from clazz c left join emp e on c.master_id = e.id")
    List<Clazz> findall();

    @Delete("delete from clazz where id = #{id}")
    void deleteClass(Integer id);

    @Insert("insert into clazz(name, room, begin_date, end_date, master_id, subject, create_time, update_time) " +
            "values (#{name},#{room},#{beginDate},#{endDate},#{masterId},#{subject},#{createTime},#{updateTime})")
    void addClass(Clazz clazz);

    //回显
    @Select("select clazz.* from clazz where id = #{id}")
    Clazz findClazzById(Integer id);
    //修改
    @Update("update clazz set name = #{name}, room = #{room}, master_id = #{masterId}, " +
            "begin_date = #{beginDate}, end_date = #{endDate}, subject = #{subject}, " +
            "update_time = #{updateTime} " +
            "where id = #{id}")
    void updateClass(Clazz clazz);


}
