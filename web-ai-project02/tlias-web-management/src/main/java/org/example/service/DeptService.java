package org.example.service;

import org.example.pojo.Dept;

import java.util.List;

public interface DeptService {
    

    /*
    * 调用mapper接口方法
    * 查询所有部门
    * */
    List<Dept> findAll();

    void deleteById(Integer id);

    void add(Dept dept);

    /*
     *根据Id查询部门数据
     */

    Dept getById(Integer id);

    void update(Dept dept);

}
