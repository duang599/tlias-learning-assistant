package org.example.controller;

import lombok.extern.slf4j.Slf4j;
import org.example.pojo.*;
import org.example.service.ReportService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@Slf4j
@RequestMapping("/report")
@RestController
public class ReportController {
    @Autowired
    private ReportService reportService;

    @GetMapping("/empJobData")
    public Result getEmpJobData(){
        log.info("统计员工职位人数");
        JobOption jobOption = reportService.getEmpJobData();
        return Result.success(jobOption);
    }


    @GetMapping("/empGenderData")
    public Result getEmpGenderData(){
        log.info("统计不同性别人数");
        EmpGender empGender = reportService.getEmpGenderData();
        return Result.success(empGender);
    }

    @GetMapping("/studentCountData")
    public Result getStudentCountData(){
        log.info("各班级学员人数");
        StudentCount studentCount = reportService.getStudentCountData();
        return Result.success(studentCount);
    }

    @GetMapping("/studentDegreeData")
    public Result getStudentDegreeData(){
        log.info("学员学历统计");
        StudentDegree studentDegree = reportService.getStudentDegreeData();
        return Result.success(studentDegree);
    }
}
