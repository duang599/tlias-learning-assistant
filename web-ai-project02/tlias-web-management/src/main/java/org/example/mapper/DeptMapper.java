package org.example.mapper;

import org.apache.ibatis.annotations.*;
import org.example.pojo.Dept;

import java.util.List;

@Mapper
public interface DeptMapper {

    /*
    * 查询所有部门数据
    * */

    //方法一：手动命名法
    /*@Results({
            @Result(column = "create_time", property = "createTime"),
            @Result(column = "update_time", property = "updateTime")
    })*/
    //方法二：起别名法 @Select("select id, name, create_time createTime, update_time updateTime from dept order by update_time desc")
    @Select("select id, name, create_time, update_time from dept order by update_time desc")
    List<Dept> findAll();


    /**
     * 根据id删除部门
     * */
    @Delete("delete from dept where id = #{id}")
    void deleteById(Integer id);


    /**
     * 增加部门
     * */
    @Insert("insert into dept(name,update_time,create_time) value(#{name},#{updateTime},#{createTime})")
    void add(Dept dept);

    /**
     * 根据id查询部门数据
     * */
    @Select("select id, name, create_time, update_time from dept where id = #{id}")
    Dept getById(Integer id);


    @Update("update dept set name = #{name},update_time = #{updateTime} where id = #{id}")
    void update(Dept dept);
}
