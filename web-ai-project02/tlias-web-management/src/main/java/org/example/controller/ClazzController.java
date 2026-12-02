package org.example.controller;

import lombok.extern.slf4j.Slf4j;
import org.example.anno.Log;
import org.example.pojo.Clazz;
import org.example.pojo.Result;
import org.example.service.ClazzService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@Slf4j
@RestController
@RequestMapping("/clazzs")
public class ClazzController {

    @Autowired
    private ClazzService clazzService;

    @GetMapping
    public Result findAll(){
        log.info("查询所有班级：");
        List<Clazz> clazz = clazzService.findAll();
        return Result.success(clazz);
    }

    @Log
    @DeleteMapping
    public Result deleteClass(@RequestParam("id") Integer id){
        if(id == null){
            return Result.error("id不能为空");
        }
        log.info("删除对应班级：{}",id);
        clazzService.deleteClass(id);
        return Result.success();
    }

    @Log
    @PostMapping
    public Result addClass(@RequestBody Clazz clazz){
        log.info("新增班级：{}",clazz);
        clazzService.addClass(clazz);
        return Result.success();
    }


    //修改班级数据回显
    @GetMapping("/{id}")
    public Result findClazzById(@PathVariable("id") Integer id){
        log.info("修改班级信息回显通过ID：{}",id);
        Clazz clazz = clazzService.findClazzById(id);
        return Result.success(clazz);
    }

    //修改班级信息
    @Log
    @PutMapping
    public Result updateClass(@RequestBody Clazz clazz){
        log.info("修改班级信息：{}",clazz);
        clazzService.updateClass(clazz);
        return Result.success();
    }
}
