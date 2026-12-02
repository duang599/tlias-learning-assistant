package org.example.service;

import org.example.pojo.EmpGender;
import org.example.pojo.JobOption;
import org.example.pojo.StudentCount;
import org.example.pojo.StudentDegree;

public interface ReportService {
    JobOption getEmpJobData();

    EmpGender getEmpGenderData();

    StudentCount getStudentCountData();

    StudentDegree getStudentDegreeData();
}
