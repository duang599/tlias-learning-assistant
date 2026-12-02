package org.example.controller;

import lombok.extern.slf4j.Slf4j;
import org.example.anno.Log;
import org.example.pojo.Emp;
import org.example.pojo.EmpQueryParam;
import org.example.pojo.PageResult;
import org.example.pojo.Result;
import org.example.service.EmpService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.web.bind.annotation.*;

import java.time.LocalDate;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;

/*
* 员工管理Controller
* */
@Slf4j
@RequestMapping("/emps")
@RestController
public class EmpController {

    @Autowired
    private EmpService empService;

    @GetMapping
    public Result page(EmpQueryParam empQueryParam) {
        log.info("分页查询：{}",empQueryParam);
        PageResult<Emp> pageResult = empService.page(empQueryParam);
        return Result.success(pageResult);
    }

    @Log
    @PostMapping
    public Result save(@RequestBody Emp emp){
        log.info("新增员工：{}",emp);
        empService.save(emp);
        return Result.success();
    }

    @Log
    @DeleteMapping
    public Result delete(@RequestParam("ids") List<Integer> ids ){
        log.info("根据ids删除员工信息：{}", ids);
        empService.delete(ids);
        return Result.success();

    }

    //修改员工信息-数据回显
    @GetMapping("/{id}")
    public Result getById(@PathVariable("id") Integer id){
        log.info("修改员工数据回显：{}",id);
        Emp emp = empService.getById(id);
        return Result.success(emp);
    }

    //修改员工信息-修改并保存数据
    @Log
    @PutMapping
    public Result UpdateInfo(@RequestBody Emp emp){
        log.info("修改员工数据保存：{}",emp);
        empService.updateInfo(emp);
        return Result.success();
    }
}
