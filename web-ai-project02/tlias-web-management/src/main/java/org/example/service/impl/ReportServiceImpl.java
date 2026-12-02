package org.example.service.impl;

import org.example.mapper.EmpMapper;
import org.example.mapper.StudentMapper;
import org.example.pojo.EmpGender;
import org.example.pojo.JobOption;
import org.example.pojo.StudentCount;
import org.example.pojo.StudentDegree;
import org.example.service.ReportService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.Map;

@Service
public class ReportServiceImpl implements ReportService {

    @Autowired
    private EmpMapper empMapper;
    @Autowired
    private StudentMapper studentMapper;

    @Override
    public JobOption getEmpJobData() {
        //调用mapper接口，获取统计数
        List<Map<String, Object>> list = empMapper.countEmpJobData();
        //组装结果，并返回
        List<Object> jobList = list.stream().map(dataMap -> dataMap.get("pos")).toList();
        List<Object> dataList = list.stream().map(dataMap -> dataMap.get("num")).toList();

        return new JobOption(jobList,dataList);
    }

    @Override
    public EmpGender getEmpGenderData() {
        //调用mapper接口，获取统计数
        List<Map<String,Object>> genderList = empMapper.countEmpGenderData();
        //组装结果，并返回
        List<Object> nameList = genderList.stream().map(dataMap -> dataMap.get("性别")).toList();
        List<Object> valueList = genderList.stream().map(dataMap -> dataMap.get("人数")).toList();
        return new EmpGender(nameList,valueList);
    }

    @Override
    public StudentCount getStudentCountData() {
        //调用mapper接口，获取统计数
        List<Map<String,Object>> studentCountList = studentMapper.countStudentCountData();
        //组装，返回
        List<Object> clazzList = studentCountList.stream().map(dataMap -> dataMap.get("name")).toList();
        List<Object> dataList = studentCountList.stream().map(dataMap -> dataMap.get("value")).toList();
        return new StudentCount(clazzList,dataList);
    }

    @Override
    public StudentDegree getStudentDegreeData() {
        //调用mapper接口，获取统计数
        List<Map<String,Object>> studentdegreeList = studentMapper.countStudentDegreeData();
        //组装，返回
        List<Object> clazzList = studentdegreeList.stream().map(dataMap -> dataMap.get("name")).toList();
        List<Object> dataList = studentdegreeList.stream().map(dataMap -> dataMap.get("value")).toList();
        return new StudentDegree(clazzList,dataList);
    }
}
