package org.example.mapper;

import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Select;
import org.example.pojo.Student;
import org.example.pojo.StudentQueryParam;

import java.util.List;
import java.util.Map;

@Mapper
public interface StudentMapper {
    List<Student> list(StudentQueryParam studentQueryParam);

    void insert(Student student);

    void deleteById(List<Integer> ids);

    @Select("select student.* from student where id = #{id}")
    Student getById(Integer id);

    void update(Student student);

    List<Map<String, Object>> countStudentCountData();

    List<Map<String, Object>> countStudentDegreeData();
}
