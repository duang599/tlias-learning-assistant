package org.example.controller;

import lombok.extern.slf4j.Slf4j;
import org.example.anno.Log;
import org.example.mapper.StudentMapper;
import org.example.pojo.PageResult;
import org.example.pojo.Result;
import org.example.pojo.Student;
import org.example.pojo.StudentQueryParam;
import org.example.service.StudentService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@Slf4j
@RestController
@RequestMapping("/students")
public class StudentController {

    @Autowired
    private StudentService studentService;

    @GetMapping
    public Result page(StudentQueryParam studentQueryParam){
        log.info("分页查询：{}",studentQueryParam);
        PageResult<Student>  pageResult = studentService.page(studentQueryParam);
        return Result.success(pageResult);
    }

    @Log
    @PostMapping
    public Result save(@RequestBody Student student){
        log.info("新增学员：{}",student);
        studentService.save(student);
        return Result.success();
    }

    @Log
    @DeleteMapping
    public Result delete(@RequestParam("ids") List<Integer> ids){
        log.info("删除学员信息：{}",ids);
        studentService.delete(ids);
        return Result.success();
    }

    //修改学员信息-数据回显
    @GetMapping("/{id}")
    public Result getById(@PathVariable("id") Integer id){
        log.info("修改学员数据回显:{}",id);
        Student student = studentService.getById(id);
        return Result.success(student);
    }
    //修改学员信息-数据编辑
    @Log
    @PutMapping
    public Result update(@RequestBody Student student){
        log.info("修改学员数据：{}",student);
        studentService.updateInfo(student);
        return Result.success();
    }
}
