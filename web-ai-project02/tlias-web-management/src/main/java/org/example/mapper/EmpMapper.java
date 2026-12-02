package org.example.mapper;

import org.apache.ibatis.annotations.Insert;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Options;
import org.apache.ibatis.annotations.Select;
import org.example.pojo.Emp;
import org.example.pojo.EmpQueryParam;

import java.time.LocalDate;
import java.util.List;
import java.util.Map;

/*
* 员工表
* */
@Mapper
public interface EmpMapper {

    //--------------------------原始分页查询实现---------------------------------
    /*@Select("select count(*) from emp left join dept on dept.id = emp.dept_id")
    public Long count();*/

    /*@Select("select emp.*,dept.name deptName from emp left join dept on dept.id = emp.dept_id " +
            "order by emp.update_time desc limit #{start},#{pageSize}")
    public List<Emp> list(Integer start,Integer pageSize);*/

    /*@Select("select emp.*,dept.name deptName from emp left join dept on dept.id = emp.dept_id" +
            " where emp.name like concat('%',#{name},'%') and emp.gender = #{gender} and emp.entry_date between #{begin} and #{end}" +
            "                                order by emp.update_time desc")
    public List<Emp> list(String name, Integer gender, LocalDate begin, LocalDate end);*/

    /*
    * 条件查询员工信息
    * */
    List<Emp> list(EmpQueryParam empQueryParam);

    @Options(useGeneratedKeys = true,keyProperty = "id") //获取到生成的主键 -- 主键返回
    @Insert("insert into emp(username, name, gender, phone, job, salary, image, entry_date, dept_id, create_time, update_time) " +
            "values (#{username},#{name},#{gender},#{phone},#{job},#{salary},#{image},#{entryDate},#{deptId},#{createTime},#{updateTime})")
    void insert(Emp emp);

    void deleteByIds(List<Integer> ids);

    Emp getById(Integer id);

    void update(Emp emp);

    /*
     * 统计员工职位人数
     * */
    List<Map<String,Object>> countEmpJobData();

    List<Map<String,Object>> countEmpGenderData();

    @Select("select id, username, name from emp where username = #{username} and password = #{password}")
    Emp selectByUsernameAndPassword(Emp emp);
}
