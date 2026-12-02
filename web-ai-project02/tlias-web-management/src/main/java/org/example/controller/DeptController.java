package org.example.controller;

import lombok.extern.slf4j.Slf4j;
import org.apache.ibatis.annotations.Insert;
import org.example.anno.Log;
import org.example.pojo.Dept;
import org.example.pojo.Result;
import org.example.service.DeptService;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import java.util.List;


@Slf4j
@RestController
public class DeptController {

    //配置日志方法，格式相对固定,无lombok时使用
    //private static final Logger logger = LoggerFactory.getLogger(DeptController.class);

    //把deptService注入进来
    @Autowired
    private DeptService deptService;

    //@RequestMapping(value = "/depts",method = RequestMethod.GET)  //method: 指定请求方式
    @GetMapping("/depts")
    public Result list(){
//        System.out.println("查询全部部门数据");
        log.info("查询全部的部门数据");
        //调用deptService方法来查询全部
        List<Dept> deptList = deptService.findAll();
        //返回数据给Result
        return Result.success(deptList);
    }

    //用@RequestParam来传递参数
//    @DeleteMapping("/depts")
//    public Result delete(@RequestParam(value = "id",required = false) Integer deptId){
//        System.out.println("根据ID删除部门："+ deptId);
//        return Result.success();
//    }

    //当传递的参数与形参变量名相同可省略注解，直接传递
    @Log
    @DeleteMapping("/depts")
    public Result delete(@RequestParam("id") Integer id){
        //System.out.println("根据ID删除部门："+ id);
        log.info("根据id删除部门{}",id);
        deptService.deleteById(id);
        return Result.success();
    }

    //新增部门
    @Log
    @PostMapping("/depts")
    public Result add(@RequestBody Dept dept){
        //System.out.println("新增部门：" + dept);
        log.info("新增部门{}",dept);
        deptService.add(dept);
        return Result.success();
    }

    @GetMapping("/depts/{id}")
    public Result getInfo(@PathVariable("id") Integer id){
        //System.out.println("根据ID查询部门：" + id);
        log.info("根据ID查询部门{}",id);
        Dept dept = deptService.getById(id);
        return Result.success(dept);
    }

    //修改部门名称
    @Log
    @PutMapping("/depts")
    public Result update(@RequestBody Dept dept){
//        System.out.println("修改部门名称" + dept);
        log.info("修改部门名称{}",dept);
        deptService.update(dept);
        return Result.success();
    }
}
